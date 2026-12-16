"""Classify one public-source finding without printing or transmitting its value."""
import argparse
import json
import pathlib
import re
import urllib.request

SOURCE_FILE = "app/src/main/java/com/vera/downloader/parser/Parsers.kt"
PUBLIC_URL = "https://www.youtube.com/?hl=en"
MAX_BYTES = 4 * 1024 * 1024
EXPECTED_SOURCE_LINE = 393
KEY_PATTERN = re.compile(r"AIza[A-Za-z0-9_-]{35}")


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


def fetch_public_config():
    request = urllib.request.Request(PUBLIC_URL, headers={
        "User-Agent": "Mozilla/5.0", "Accept": "text/html", "Accept-Language": "en-US"})
    opener = urllib.request.build_opener(NoRedirect())
    with opener.open(request, timeout=15) as response:
        if response.status != 200 or response.geturl() != PUBLIC_URL:
            raise ValueError("unexpected_public_response")
        content = response.read(MAX_BYTES + 1)
    if len(content) > MAX_BYTES:
        raise ValueError("public_response_too_large")
    return content.decode("utf-8")


def classify(source, line, fetch=fetch_public_config):
    result = {"status": "inconclusive", "reason": "source_context_mismatch",
              "scope": "other", "candidate_count": 0, "official_config_unique_count": 0}
    lines = source.splitlines(keepends=True)
    if type(line) is not int or line < 1 or line > len(lines):
        return result
    candidates = KEY_PATTERN.findall(lines[line - 1])
    result["candidate_count"] = len(candidates)
    prefix = "".join(lines[:line])
    classes = re.findall(r"(?m)^class\s+([A-Za-z_][A-Za-z0-9_]*)", prefix)
    if classes and classes[-1] == "YouTubeParser":
        result["scope"] = "youtube_parser"
    if len(candidates) != 1 or result["scope"] != "youtube_parser":
        return result
    try:
        document = fetch()
    except Exception:
        result["reason"] = "public_config_unavailable"
        return result
    official = set(re.findall(r'"INNERTUBE_API_KEY"\s*:\s*"(AIza[A-Za-z0-9_-]{35})"', document))
    result["official_config_unique_count"] = len(official)
    if len(official) != 1:
        result["reason"] = "public_config_ambiguous"
    elif candidates[0] not in official:
        result["reason"] = "public_config_mismatch"
    else:
        result.update(status="public_provider_client_match", reason="exact_official_config_match")
    return result


def investigate(findings, source_root, fetch=fetch_public_config):
    root = pathlib.Path(source_root).resolve()
    output = {"schema_version": 1, "public_source": PUBLIC_URL, "findings": []}
    for finding in findings:
        item = {"rule": "other", "file": "other", "line": 0,
                "status": "inconclusive", "reason": "unsupported_finding"}
        if finding.get("RuleID") == "gcp-api-key" and finding.get("File") == SOURCE_FILE:
            reported_line = finding.get("StartLine", 0)
            safe_line = reported_line if type(reported_line) is int and reported_line > 0 else 0
            item.update(rule="gcp-api-key", file=SOURCE_FILE, line=safe_line)
            target = root / SOURCE_FILE
            if target.is_symlink() or not target.resolve().is_relative_to(root):
                item["reason"] = "source_path_rejected"
            else:
                try:
                    item.update(classify(target.read_text(encoding="utf-8"), item["line"], fetch))
                except Exception:
                    item["reason"] = "source_unavailable"
        output["findings"].append(item)
    return output


def evaluate_gate(scanner_exit, findings, report):
    if type(scanner_exit) is not int or type(findings) is not list:
        return 1
    if scanner_exit == 0:
        return 0 if findings == [] else 1
    if scanner_exit != 1 or len(findings) != 1:
        return 1
    finding = findings[0]
    if type(finding) is not dict or type(finding.get("StartLine")) is not int:
        return 1
    if (finding.get("RuleID"), finding.get("File"), finding.get("StartLine")) != (
            "gcp-api-key", SOURCE_FILE, EXPECTED_SOURCE_LINE):
        return 1
    if type(report) is not dict or type(report.get("schema_version")) is not int or report.get("schema_version") != 1:
        return 1
    classified = report.get("findings", [])
    if report.get("public_source") != PUBLIC_URL or type(classified) is not list or len(classified) != 1:
        return 1
    item = classified[0]
    if type(item) is not dict or any(type(item.get(name)) is not int for name in (
            "line", "candidate_count", "official_config_unique_count")):
        return 1
    expected = {"rule": "gcp-api-key", "file": SOURCE_FILE, "line": EXPECTED_SOURCE_LINE,
                "status": "public_provider_client_match", "reason": "exact_official_config_match",
                "scope": "youtube_parser", "candidate_count": 1, "official_config_unique_count": 1}
    return 0 if item == expected else 1


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--report", required=True)
    parser.add_argument("--output", required=True)
    parser.add_argument("--source-root", default=".")
    parser.add_argument("--scanner-exit", type=int)
    args = parser.parse_args()
    try:
        findings = json.loads(pathlib.Path(args.report).read_text(encoding="utf-8"))
        assert isinstance(findings, list)
        if args.scanner_exit == 0 and findings == []:
            result = {"schema_version": 1, "public_source": PUBLIC_URL, "findings": []}
        else:
            result = investigate(findings, args.source_root)
        gate_exit = evaluate_gate(args.scanner_exit, findings, result) if args.scanner_exit is not None else 0
    except Exception:
        result = {"schema_version": 1, "status": "inconclusive", "reason": "investigation_unavailable"}
        gate_exit = 1 if args.scanner_exit is not None else 0
    if args.scanner_exit is not None:
        result.update(scanner_exit_code=args.scanner_exit, gate_exit_code=gate_exit,
                      exception_applied=args.scanner_exit == 1 and gate_exit == 0)
    pathlib.Path(args.output).write_text(json.dumps(result, indent=2), encoding="utf-8")
    print("Sanitized investigation report created; no candidate value was transmitted.")
    return gate_exit


if __name__ == "__main__":
    raise SystemExit(main())
