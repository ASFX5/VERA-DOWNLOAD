import io
import struct
import unittest
import zipfile

from verify_unsigned import verify_unsigned


def fixture(extra=None):
    stream = io.BytesIO()
    with zipfile.ZipFile(stream, "w") as archive:
        archive.writestr("AndroidManifest.xml", b"synthetic manifest")
        archive.writestr("classes.dex", b"synthetic dex")
        for name in extra or []:
            archive.writestr(name, b"synthetic signing marker, no key")
    return stream.getvalue()


class UnsignedTests(unittest.TestCase):
    def test_unsigned_container(self):
        verify_unsigned(fixture())

    def test_jar_signatures_rejected(self):
        for name in ("META-INF/MANIFEST.MF", "META-INF/CERT.RSA", "META-INF/CERT.SF"):
            with self.subTest(name=name), self.assertRaisesRegex(ValueError, "jar_signature"):
                verify_unsigned(fixture([name]))

    def test_apk_signing_block_rejected(self):
        original = fixture()
        end = original.rfind(b"PK\x05\x06")
        offset = struct.unpack_from("<I", original, end + 16)[0]
        block = struct.pack("<Q", 24) + struct.pack("<Q", 24) + b"APK Sig Block 42"
        changed = bytearray(original[:offset] + block + original[offset:])
        struct.pack_into("<I", changed, end + len(block) + 16, offset + len(block))
        with self.assertRaisesRegex(ValueError, "apk_signing_block"):
            verify_unsigned(bytes(changed))

    def test_truncated_and_nonzip_rejected(self):
        for data in (b"not a zip", fixture()[:-5], fixture() + b"unexpected footer"):
            with self.subTest(length=len(data)), self.assertRaises(ValueError):
                verify_unsigned(data)

    def test_zip64_and_invalid_directory_rejected(self):
        original = fixture()
        end = original.rfind(b"PK\x05\x06")
        for offset in (0xFFFFFFFF, 0):
            changed = bytearray(original)
            struct.pack_into("<I", changed, end + 16, offset)
            with self.subTest(offset=offset), self.assertRaises(ValueError):
                verify_unsigned(bytes(changed))

    def test_corrupt_payload_rejected(self):
        changed = bytearray(fixture())
        changed[30 + len("AndroidManifest.xml")] ^= 1
        with self.assertRaisesRegex(ValueError, "zip_crc_invalid"):
            verify_unsigned(bytes(changed))

    def test_nonapk_zip_rejected(self):
        stream = io.BytesIO()
        with zipfile.ZipFile(stream, "w") as archive:
            archive.writestr("other.txt", "synthetic")
        with self.assertRaisesRegex(ValueError, "apk_entries_missing"):
            verify_unsigned(stream.getvalue())

    def test_invalid_local_header_rejected(self):
        changed = bytearray(fixture())
        changed[:4] = b"BAD!"
        with self.assertRaisesRegex(ValueError, "zip_crc_invalid"):
            verify_unsigned(bytes(changed))


if __name__ == "__main__":
    unittest.main()
