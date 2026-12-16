import io
import unittest
import zipfile
from release_metadata import version, unsigned_bundle

SOURCE = 'applicationId = "com.vera.downloader"\nversionName = "1.0.3"\nversionCode = 5\n'


def archive(entries):
    stream = io.BytesIO()
    with zipfile.ZipFile(stream, "w") as z:
        for name, data in entries.items():
            z.writestr(name, data)
    return stream.getvalue()


class VersionTests(unittest.TestCase):
    def test_main_version(self):
        self.assertEqual(version(SOURCE)["version_code"], 5)

    def test_matching_tag(self):
        self.assertEqual(version(SOURCE, "tag", "v1.0.3")["version_name"], "1.0.3")

    def test_future_version(self):
        self.assertEqual(version(SOURCE.replace("1.0.3", "2.1.0").replace("= 5", "= 99"), "tag", "v2.1.0")["version_code"], 99)

    def test_mismatched_tag(self):
        with self.assertRaisesRegex(ValueError, "tag_version_mismatch"):
            version(SOURCE, "tag", "v1.0.4")

    def test_ambiguous_source(self):
        with self.assertRaisesRegex(ValueError, "ambiguous"):
            version(SOURCE + 'versionName = "1.0.4"\n')

    def test_invalid_versions(self):
        for old, new in (("1.0.3", "../evil"), ("= 5", "= 0"), ("= 5", "= 2100000001"), ("com.vera.downloader", "other.app")):
            with self.subTest(new=new), self.assertRaises(ValueError):
                version(SOURCE.replace(old, new))


class BundleTests(unittest.TestCase):
    def setUp(self):
        self.apk = archive({"AndroidManifest.xml": b"test", "classes.dex": b"synthetic-dex"})
        self.entries = {"BundleConfig.pb": b"test", "base/manifest/AndroidManifest.xml": b"test", "base/dex/classes.dex": b"synthetic-dex"}

    def test_unsigned_matching_payload(self):
        unsigned_bundle(archive(self.entries), self.apk)

    def test_signed_bundle_rejected(self):
        for name in ("META-INF/MANIFEST.MF", "META-INF/CERT.RSA", "META-INF/CERT.SF"):
            with self.subTest(name=name), self.assertRaisesRegex(ValueError, "already_signed"):
                unsigned_bundle(archive({**self.entries, name: b"synthetic"}), self.apk)

    def test_missing_bundle_entries(self):
        del self.entries["BundleConfig.pb"]
        with self.assertRaisesRegex(ValueError, "entries_missing"):
            unsigned_bundle(archive(self.entries), self.apk)

    def test_dex_mismatch(self):
        self.entries["base/dex/classes.dex"] = b"different"
        with self.assertRaisesRegex(ValueError, "dex_mismatch"):
            unsigned_bundle(archive(self.entries), self.apk)

    def test_extra_dex(self):
        self.entries["base/dex/classes2.dex"] = b"extra"
        with self.assertRaisesRegex(ValueError, "dex_mismatch"):
            unsigned_bundle(archive(self.entries), self.apk)

    def test_invalid_zip(self):
        with self.assertRaises(zipfile.BadZipFile):
            unsigned_bundle(b"invalid", self.apk)


if __name__ == "__main__":
    unittest.main()
