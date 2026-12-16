"""Validate a normal-sized ZIP APK has neither JAR nor APK signing material."""
import io
import re
import struct
import zipfile


def verify_unsigned(data: bytes) -> None:
    end = data.rfind(b"PK\x05\x06", max(0, len(data) - 65557))
    if end < 0 or end + 22 > len(data):
        raise ValueError("zip_end_missing")
    if end + 22 + struct.unpack_from("<H", data, end + 20)[0] != len(data):
        raise ValueError("zip_end_invalid")
    size, offset = struct.unpack_from("<II", data, end + 12)
    # shortcut: ZIP64 APKs are unsupported, upgrade before producing 4 GiB artifacts.
    if size == 0xFFFFFFFF or offset == 0xFFFFFFFF:
        raise ValueError("zip64_unsupported")
    if offset < 4 or offset + size != end or data[offset:offset + 4] != b"PK\x01\x02":
        raise ValueError("zip_directory_invalid")
    if data[offset - 16:offset] == b"APK Sig Block 42":
        raise ValueError("apk_signing_block_present")
    try:
        with zipfile.ZipFile(io.BytesIO(data)) as archive:
            if archive.testzip() is not None:
                raise ValueError("zip_crc_invalid")
            if any(re.fullmatch(r"META-INF/(MANIFEST\.MF|[^/]+\.(SF|RSA|DSA|EC))", name, re.I)
                   for name in archive.namelist()):
                raise ValueError("jar_signature_entries_present")
            if not {"AndroidManifest.xml", "classes.dex"}.issubset(archive.namelist()):
                raise ValueError("apk_entries_missing")
    except zipfile.BadZipFile:
        raise ValueError("zip_invalid") from None
