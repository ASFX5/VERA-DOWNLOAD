import json
import pathlib
import tempfile
import unittest
from unittest.mock import Mock, MagicMock, patch

from classify_public_client_key import PUBLIC_URL, MAX_BYTES, NoRedirect, SOURCE_FILE, EXPECTED_SOURCE_LINE, classify, investigate, fetch_public_config, main, evaluate_gate

KEY = "AIza" + "A" * 35  # Synthetic fixture; never a real provider credential.
OTHER = "AIza" + "B" * 35
SOURCE = 'class YouTubeParser {\n    val fixture = "' + KEY + '"\n}\n'
DOCUMENT = '{"INNERTUBE_API_KEY":"' + KEY + '"}'


class ClassificationTests(unittest.TestCase):
    def allowed(self):
        finding = {"RuleID": "gcp-api-key", "File": SOURCE_FILE, "StartLine": EXPECTED_SOURCE_LINE}
        item = {"rule": "gcp-api-key", "file": SOURCE_FILE, "line": EXPECTED_SOURCE_LINE,
                "status": "public_provider_client_match", "reason": "exact_official_config_match",
                "scope": "youtube_parser", "candidate_count": 1, "official_config_unique_count": 1}
        return finding, {"schema_version": 1, "public_source": PUBLIC_URL, "findings": [item]}

    def test_gate_requires_exact_reviewed_context_and_live_public_match(self):
        finding, report = self.allowed()
        self.assertEqual(0, evaluate_gate(1, [finding], report))
        self.assertEqual(0, evaluate_gate(0, [], {}))
        self.assertEqual(1, evaluate_gate(0, [finding], report))
        for status in (2, 127, 137):
            self.assertEqual(1, evaluate_gate(status, [finding], report))
        self.assertEqual(1, evaluate_gate(1, [], report))
        self.assertEqual(1, evaluate_gate(1, [finding, finding], report))

    def test_other_secrets_locations_and_inconclusive_reports_stay_blocked(self):
        finding, report = self.allowed()
        for key, value in (("RuleID", "other"), ("File", "other.kt"), ("StartLine", 394)):
            changed = dict(finding, **{key: value})
            self.assertEqual(1, evaluate_gate(1, [changed], report))
        self.assertEqual(1, evaluate_gate(1, [finding], dict(report, public_source="https://example.invalid")))
        self.assertEqual(1, evaluate_gate(1, [finding], dict(report, findings=[])))
        for key, value in (("status", "inconclusive"), ("scope", "other"),
                           ("candidate_count", 2), ("official_config_unique_count", 0)):
            changed = dict(report["findings"][0], **{key: value})
            self.assertEqual(1, evaluate_gate(1, [finding], dict(report, findings=[changed])))

    def test_gate_rejects_malformed_schema_and_boolean_integer_substitutes(self):
        finding, report = self.allowed()
        for code in (False, True, "1", None):
            self.assertEqual(1, evaluate_gate(code, [finding], report))
        self.assertEqual(1, evaluate_gate(1, None, report))
        self.assertEqual(1, evaluate_gate(1, ["not a finding"], report))
        self.assertEqual(1, evaluate_gate(1, [dict(finding, StartLine="393")], report))
        for invalid in (None, {}, dict(report, schema_version=True), dict(report, schema_version=2),
                        dict(report, findings=None), dict(report, findings=["not an item"])):
            self.assertEqual(1, evaluate_gate(1, [finding], invalid))
        for name in ("line", "candidate_count", "official_config_unique_count"):
            changed = dict(report["findings"][0], **{name: True})
            self.assertEqual(1, evaluate_gate(1, [finding], dict(report, findings=[changed])))
    def test_exact_public_match_and_no_candidate_sent_to_fetcher(self):
        fetch = Mock(return_value=DOCUMENT)
        result = classify(SOURCE, 2, fetch)
        self.assertEqual("public_provider_client_match", result["status"])
        fetch.assert_called_once_with()
        self.assertNotIn(KEY, json.dumps(result))

    def test_mismatch_stays_blocked(self):
        result = classify(SOURCE, 2, lambda: DOCUMENT.replace(KEY, OTHER))
        self.assertEqual("inconclusive", result["status"])
        self.assertEqual("public_config_mismatch", result["reason"])

    def test_wrong_scope_invalid_lines_or_multiple_values_do_not_fetch(self):
        cases = [(SOURCE, 0), (SOURCE, 20), (SOURCE, "2"),
                 (SOURCE.replace("YouTubeParser", "OtherParser"), 2),
                 (SOURCE.replace(KEY, KEY + " " + OTHER), 2)]
        for source, line in cases:
            with self.subTest(line=line):
                fetch = Mock(side_effect=AssertionError("must not fetch"))
                self.assertEqual("inconclusive", classify(source, line, fetch)["status"])
                fetch.assert_not_called()

    def test_ambiguous_missing_or_unavailable_public_config_stays_blocked(self):
        for document in ("no public config", DOCUMENT + DOCUMENT.replace(KEY, OTHER)):
            result = classify(SOURCE, 2, lambda: document)
            self.assertEqual("public_config_ambiguous", result["reason"])
        fetch = Mock(side_effect=RuntimeError("synthetic confidential error " + KEY))
        result = classify(SOURCE, 2, fetch)
        self.assertEqual("public_config_unavailable", result["reason"])
        self.assertNotIn(KEY, json.dumps(result))

    def test_only_exact_report_path_is_read(self):
        with tempfile.TemporaryDirectory() as directory:
            path = pathlib.Path(directory) / SOURCE_FILE
            path.parent.mkdir(parents=True)
            path.write_text(SOURCE, encoding="utf-8")
            findings = [{"RuleID": "gcp-api-key", "File": SOURCE_FILE, "StartLine": 2},
                        {"RuleID": "other", "File": "../not-allowed", "StartLine": 1}]
            result = investigate(findings, directory, lambda: DOCUMENT)
            self.assertEqual("public_provider_client_match", result["findings"][0]["status"])
            self.assertEqual("unsupported_finding", result["findings"][1]["reason"])
            self.assertNotIn(KEY, json.dumps(result))

    def test_missing_source_stays_inconclusive(self):
        with tempfile.TemporaryDirectory() as directory:
            result = investigate([{"RuleID": "gcp-api-key", "File": SOURCE_FILE, "StartLine": 2}], directory)
            self.assertEqual("source_unavailable", result["findings"][0]["reason"])

    def test_malformed_line_is_not_copied_to_report(self):
        with tempfile.TemporaryDirectory() as directory:
            path = pathlib.Path(directory) / SOURCE_FILE
            path.parent.mkdir(parents=True)
            path.write_text(SOURCE, encoding="utf-8")
            for line in (KEY, True, -1):
                fetch = Mock()
                result = investigate([{"RuleID": "gcp-api-key", "File": SOURCE_FILE, "StartLine": line}], directory, fetch)
                self.assertEqual(0, result["findings"][0]["line"])
                self.assertNotIn(KEY, json.dumps(result))
                fetch.assert_not_called()

    def test_symlink_source_is_not_read(self):
        with tempfile.TemporaryDirectory() as directory, patch.object(pathlib.Path, "is_symlink", return_value=True):
            result = investigate([{"RuleID": "gcp-api-key", "File": SOURCE_FILE, "StartLine": 2}], directory)
            self.assertEqual("source_path_rejected", result["findings"][0]["reason"])

    def response(self, **overrides):
        response = MagicMock()
        response.status = overrides.get("status", 200)
        response.geturl.return_value = overrides.get("url", PUBLIC_URL)
        response.read.return_value = overrides.get("content", DOCUMENT.encode())
        response.__enter__.return_value = response
        return response

    def test_public_fetch_has_fixed_url_no_credentials_and_bounded_read(self):
        response = self.response()
        opener = Mock()
        opener.open.return_value = response
        with patch("classify_public_client_key.urllib.request.build_opener", return_value=opener):
            self.assertEqual(DOCUMENT, fetch_public_config())
        request = opener.open.call_args.args[0]
        self.assertEqual(PUBLIC_URL, request.full_url)
        self.assertFalse(request.has_header("Authorization"))
        self.assertFalse(request.has_header("Cookie"))
        self.assertNotIn(KEY, request.full_url)
        self.assertEqual({"timeout": 15}, opener.open.call_args.kwargs)
        response.read.assert_called_once_with(MAX_BYTES + 1)
        self.assertIsNone(NoRedirect().redirect_request(None, None, 302, "", {}, "https://example.invalid"))

    def test_unexpected_public_responses_are_rejected(self):
        for values in ({"status": 403}, {"url": "https://example.invalid"},
                       {"content": b"x" * (MAX_BYTES + 1)}):
            opener = Mock()
            opener.open.return_value = self.response(**values)
            with self.subTest(values=list(values)), patch("classify_public_client_key.urllib.request.build_opener", return_value=opener):
                with self.assertRaises(ValueError):
                    fetch_public_config()

    def test_cli_emits_only_sanitized_summary(self):
        with tempfile.TemporaryDirectory() as directory:
            report = pathlib.Path(directory) / "report.json"
            output = pathlib.Path(directory) / "output.json"
            report.write_text("[]")
            sanitized = {"schema_version": 1, "findings": []}
            argv = ["classifier", "--report", str(report), "--output", str(output), "--source-root", directory]
            with patch("sys.argv", argv), patch("classify_public_client_key.investigate", return_value=sanitized):
                main()
            self.assertEqual(sanitized, json.loads(output.read_text()))
            report.write_text("invalid synthetic JSON")
            with patch("sys.argv", argv):
                main()
            self.assertEqual("investigation_unavailable", json.loads(output.read_text())["reason"])

    def test_cli_enforcement_records_original_scanner_result_and_fails_closed(self):
        with tempfile.TemporaryDirectory() as directory:
            report = pathlib.Path(directory) / "report.json"
            output = pathlib.Path(directory) / "output.json"
            finding, sanitized = self.allowed()
            report.write_text(json.dumps([finding]))
            argv = ["classifier", "--report", str(report), "--output", str(output), "--scanner-exit", "1"]
            with patch("sys.argv", argv), patch("classify_public_client_key.investigate", return_value=sanitized):
                self.assertEqual(0, main())
            result = json.loads(output.read_text())
            self.assertEqual(1, result["scanner_exit_code"])
            self.assertTrue(result["exception_applied"])
            self.assertNotIn(KEY, json.dumps(result))
            report.write_text("invalid synthetic JSON")
            with patch("sys.argv", argv):
                self.assertEqual(1, main())
            report.write_text("[]")
            argv[-1] = "0"
            with patch("sys.argv", argv), patch("classify_public_client_key.investigate") as investigate_mock:
                self.assertEqual(0, main())
                investigate_mock.assert_not_called()


if __name__ == "__main__":
    unittest.main()
