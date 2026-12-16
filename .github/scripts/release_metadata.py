"""Public, unsigned Android candidate metadata; never signs or publishes."""
import argparse
import hashlib
import io
import json
import os
from pathlib import Path
import re
import subprocess
import zipfile


def version(source, ref_type="branch", ref_name="main"):
    def one(pattern):
        found = re.findall(pattern, source, re.M)
        if len(found) != 1:
            raise ValueError("ambiguous_version_configuration")
        return found[0]
    package = one(r'^\s*applicationId\s*=\s*"([^"]+)"\s*$')
    name = one(r'^\s*versionName\s*=\s*"([^"]+)"\s*$')
    code = int(one(r'^\s*versionCode\s*=\s*(\d+)\s*$'))
    if package != "com.vera.downloader" or not re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", name):
        raise ValueError("unexpected_package_or_version")
    if not 0 < code <= 2100000000:
        raise ValueError("invalid_version_code")
    if ref_type == "tag" and ref_name != "v" + name:
        raise ValueError("tag_version_mismatch")
    return {"package": package, "version_name": name, "version_code": code}


def unsigned_bundle(data, apk_data):
    with zipfile.ZipFile(io.BytesIO(data)) as bundle, zipfile.ZipFile(io.BytesIO(apk_data)) as apk:
        names = bundle.namelist()
        if len(names) != len(set(names)) or bundle.testzip() is not None:
            raise ValueError("bundle_zip_invalid")
        if any(re.fullmatch(r"META-INF/(MANIFEST\.MF|[^/]+\.(SF|RSA|DSA|EC))", n, re.I) for n in names):
            raise ValueError("bundle_already_signed")
        if not {"BundleConfig.pb", "base/manifest/AndroidManifest.xml", "base/dex/classes.dex"}.issubset(names):
            raise ValueError("bundle_entries_missing")
        bundle_dex = {n.removeprefix("base/dex/"): bundle.read(n) for n in names
                      if re.fullmatch(r"base/dex/classes(?:[2-9]|[1-9][0-9]+)?\.dex", n)}
        apk_dex = {n: apk.read(n) for n in apk.namelist()
                   if re.fullmatch(r"classes(?:[2-9]|[1-9][0-9]+)?\.dex", n)}
        if bundle_dex != apk_dex:
            raise ValueError("apk_bundle_dex_mismatch")


def finalize(bundletool):
    import sys
    sys.path.insert(0, str(Path(__file__).resolve().parent))
    from verify_unsigned import verify_unsigned
    info = version(Path("app/build.gradle.kts").read_text(), os.environ["GITHUB_REF_TYPE"], os.environ["GITHUB_REF_NAME"])
    apk = Path("app/build/outputs/apk/release/app-release-unsigned.apk").read_bytes()
    bundle_path = Path("app/build/outputs/bundle/release/app-release.aab")
    bundle = bundle_path.read_bytes()
    verify_unsigned(apk)
    unsigned_bundle(bundle, apk)
    badging = (Path(os.environ["RUNNER_TEMP"]) / "badging.txt").read_text()
    package = re.search(r"^package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'", badging, re.M)
    if not package or package.groups() != (info["package"], str(info["version_code"]), info["version_name"]):
        raise ValueError("apk_metadata_mismatch")
    for label, expected in (("sdkVersion", "26"), ("targetSdkVersion", "36")):
        if not re.search(r"^" + label + r":'" + expected + r"'$", badging, re.M):
            raise ValueError("apk_sdk_mismatch")
    for xpath, expected in (("/manifest/@package", info["package"]),
                            ("/manifest/@android:versionName", info["version_name"]),
                            ("/manifest/@android:versionCode", str(info["version_code"])),
                            ("/manifest/uses-sdk/@android:minSdkVersion", "26"),
                            ("/manifest/uses-sdk/@android:targetSdkVersion", "36")):
        actual = subprocess.check_output(["java", "-jar", bundletool, "dump", "manifest",
                                          "--bundle=" + str(bundle_path), "--xpath=" + xpath], text=True).strip()
        if actual != expected:
            raise ValueError("bundle_metadata_mismatch")
    source = subprocess.check_output(["git", "rev-parse", "HEAD"], text=True).strip()
    if source != os.environ["SOURCE_SHA"]:
        raise ValueError("source_identity_mismatch")
    manifest = {**info, "source_sha": source, "unsigned": True, "min_sdk": 26, "target_sdk": 36,
                "publication_status": "not_signed_not_published", "apk_bundle_dex_identical": True}
    manifest["event_name"] = os.environ["GITHUB_EVENT_NAME"]
    manifest["candidate_eligible_for_release"] = (os.environ["GITHUB_EVENT_NAME"] in ("push", "workflow_dispatch")
                                                   and os.environ["GITHUB_REF_TYPE"] == "tag")
    for field, env in (("run_id", "GITHUB_RUN_ID"), ("run_attempt", "GITHUB_RUN_ATTEMPT"),
                       ("repository", "GITHUB_REPOSITORY"), ("workflow_ref", "WORKFLOW_REF"),
                       ("workflow_sha", "WORKFLOW_SHA"), ("ref_type", "GITHUB_REF_TYPE"), ("ref_name", "GITHUB_REF_NAME")):
        manifest[field] = os.environ[env]
    manifest["workflow_sha256"] = hashlib.sha256(Path(".github/workflows/release-candidate.yml").read_bytes()).hexdigest()
    manifest["gradle_wrapper_sha256"] = hashlib.sha256(Path("gradle/wrapper/gradle-wrapper.jar").read_bytes()).hexdigest()
    manifest["gradle_properties_sha256"] = hashlib.sha256(Path("gradle/wrapper/gradle-wrapper.properties").read_bytes()).hexdigest()
    manifest["bundletool_sha256"] = hashlib.sha256(Path(bundletool).read_bytes()).hexdigest()
    manifest["bundletool_version"] = "1.18.3"
    manifest["build_tools"] = "36.0.0"
    manifest["java"] = subprocess.check_output(["java", "-version"], stderr=subprocess.STDOUT, text=True).splitlines()[0]
    output = Path("release-output")
    checksums = []
    for kind, data in (("apk", apk), ("aab", bundle)):
        filename = "vera-downloader-" + info["version_name"] + "-unsigned." + kind
        digest = hashlib.sha256(data).hexdigest()
        (output / filename).write_bytes(data)
        manifest[kind + "_sha256"] = digest
        manifest[kind + "_size"] = len(data)
        checksums.append(digest + "  " + filename)
    (output / "manifest.json").write_text(json.dumps(manifest, indent=2))
    (output / "SHA256SUMS.txt").write_text("\n".join(checksums) + "\n")
    print("Unsigned APK and AAB verified for source", source)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--bundletool")
    args = parser.parse_args()
    if args.bundletool:
        finalize(args.bundletool)
    else:
        print(json.dumps(version(Path("app/build.gradle.kts").read_text(), os.environ["GITHUB_REF_TYPE"], os.environ["GITHUB_REF_NAME"])))
