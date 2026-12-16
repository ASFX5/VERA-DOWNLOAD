import hashlib
import json
import os
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from release_metadata import finalize
from test_release_metadata import archive, SOURCE


class FinalizeTests(unittest.TestCase):
    def run_candidate(self, ref_type, event, bad_xpath=False):
        with tempfile.TemporaryDirectory() as directory:
            previous = Path.cwd()
            try:
                os.chdir(directory)
                files = {
                    'app/build.gradle.kts': SOURCE.encode(),
                    'app/build/outputs/apk/release/app-release-unsigned.apk': archive({'AndroidManifest.xml': b'test', 'classes.dex': b'synthetic'}),
                    'app/build/outputs/bundle/release/app-release.aab': archive({'BundleConfig.pb': b'test', 'base/manifest/AndroidManifest.xml': b'test', 'base/dex/classes.dex': b'synthetic'}),
                    'tmp/badging.txt': b"package: name='com.vera.downloader' versionCode='5' versionName='1.0.3'\nsdkVersion:'26'\ntargetSdkVersion:'36'\n",
                    '.github/workflows/release-candidate.yml': b'synthetic',
                    'gradle/wrapper/gradle-wrapper.jar': b'synthetic',
                    'gradle/wrapper/gradle-wrapper.properties': b'synthetic',
                    'bundletool.jar': b'synthetic',
                }
                for filename, data in files.items():
                    p = Path(filename)
                    p.parent.mkdir(parents=True, exist_ok=True)
                    p.write_bytes(data)
                Path('release-output').mkdir()
                env = {'GITHUB_REF_TYPE': ref_type, 'GITHUB_REF_NAME': 'v1.0.3' if ref_type == 'tag' else '1/merge',
                       'RUNNER_TEMP': str(Path('tmp').resolve()), 'SOURCE_SHA': 'a' * 40,
                       'GITHUB_EVENT_NAME': event, 'GITHUB_RUN_ID': '123', 'GITHUB_RUN_ATTEMPT': '1',
                       'GITHUB_REPOSITORY': 'example/app', 'WORKFLOW_REF': 'example/workflow', 'WORKFLOW_SHA': 'a' * 40}
                def command(args, **kwargs):
                    if args[0] == 'git':
                        return 'a' * 40 + '\n'
                    if args == ['java', '-version']:
                        return 'synthetic java 17\n'
                    xpath = args[-1].removeprefix('--xpath=')
                    return ('mismatch' if bad_xpath else {'/manifest/@package': 'com.vera.downloader',
                        '/manifest/@android:versionName': '1.0.3', '/manifest/@android:versionCode': '5',
                        '/manifest/uses-sdk/@android:minSdkVersion': '26', '/manifest/uses-sdk/@android:targetSdkVersion': '36'}[xpath]) + '\n'
                with patch.dict(os.environ, env), patch('release_metadata.subprocess.check_output', side_effect=command):
                    if bad_xpath:
                        with self.assertRaisesRegex(ValueError, 'bundle_metadata_mismatch'):
                            finalize('bundletool.jar')
                        self.assertEqual(list(Path('release-output').iterdir()), [])
                        return
                    finalize('bundletool.jar')
                manifest = json.loads(Path('release-output/manifest.json').read_text())
                for extension in ('apk', 'aab'):
                    data = Path('release-output/vera-downloader-1.0.3-unsigned.' + extension).read_bytes()
                    self.assertEqual(hashlib.sha256(data).hexdigest(), manifest[extension + '_sha256'])
                    self.assertEqual(len(data), manifest[extension + '_size'])
                self.assertEqual(manifest['publication_status'], 'not_signed_not_published')
                self.assertEqual(manifest['candidate_eligible_for_release'], ref_type == 'tag' and event == 'push')
            finally:
                os.chdir(previous)

    def test_tag_candidate(self):
        self.run_candidate('tag', 'push')

    def test_pr_never_eligible(self):
        self.run_candidate('branch', 'pull_request')

    def test_mismatched_bundle_emits_no_candidates(self):
        self.run_candidate('tag', 'push', bad_xpath=True)


if __name__ == '__main__':
    unittest.main()
