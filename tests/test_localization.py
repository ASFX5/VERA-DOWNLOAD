import json
import re
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'app/src/main/assets/i18n'
JAVA = ROOT / 'app/src/main/java/com/media/downloader'
PORTUGUESE = {
    '__how_step_1': 'Abra o app do vídeo e toque em Compartilhar.',
    '__how_step_2': 'Toque em Copiar link e volte ao Media Link.',
    '__how_step_3': 'Cole, toque em Analisar e escolha o formato.',
    '__home_step_1': 'Copie o link no app do vídeo ou use Compartilhar.',
    '__home_step_2': 'Cole aqui e toque em Analisar.',
    '__home_step_3': 'Escolha o formato e baixe direto para a galeria.',
}
ENGLISH = {
    '__how_step_1': 'Open the video app and tap Share.',
    '__how_step_2': 'Tap Copy link and return to Media Link.',
    '__how_step_3': 'Paste, tap Analyze and choose the format.',
    '__home_step_1': 'Copy the link in the video app or use Share.',
    '__home_step_2': 'Paste here and tap Analyze.',
    '__home_step_3': 'Choose the format and download straight to your gallery.',
}


def unique_keys(pairs):
    result = {}
    for key, value in pairs:
        if key in result:
            raise ValueError(f'Duplicate translation key: {key}')
        result[key] = value
    return result


def load(language):
    return json.loads(
        (ASSETS / f'{language}.json').read_text(encoding='utf-8-sig'),
        object_pairs_hook=unique_keys,
    )


class ScreenshotTranslationTests(unittest.TestCase):
    def test_every_supported_language_has_six_nonempty_step_translations(self):
        source = (JAVA / 'i18n/I18n.kt').read_text(encoding='utf-8')
        languages = set(re.findall(r'AppLanguage\("([^"]+)"', source)) - {'system'}
        self.assertEqual(30, len(languages))
        self.assertEqual(languages, {path.stem for path in ASSETS.glob('*.json')})
        for language in languages:
            with self.subTest(language=language):
                values = load(language)
                for key in PORTUGUESE:
                    self.assertIsInstance(values[key], str)
                    self.assertTrue(values[key].strip())

    def test_english_steps_are_translated_and_faithful(self):
        values = load('en')
        for key, expected in ENGLISH.items():
            with self.subTest(key=key):
                self.assertEqual(expected, values[key])
                self.assertNotEqual(PORTUGUESE[key], values[key])

    def test_portuguese_catalog_preserves_only_the_six_original_steps(self):
        self.assertEqual(PORTUGUESE, load('pt-BR'))

    def test_both_screens_use_the_translated_step_keys(self):
        source = (JAVA / 'ui/Ui.kt').read_text(encoding='utf-8')
        for number in range(1, 4):
            self.assertIn(f'StepCard("{number}", "__how_step_{number}")', source)
            self.assertIn(f'StepRow("{number}", "__home_step_{number}")', source)
        for original in PORTUGUESE.values():
            self.assertNotIn(f'"{original}"', source)


if __name__ == '__main__':
    unittest.main()
