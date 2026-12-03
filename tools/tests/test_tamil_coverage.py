import json
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'app/src/main/assets'


def suspicious_translation(source, translated):
    # A heuristic for runaway machine output, not a substitute for human review.
    return len(translated) > max(160, len(source) * 9) or bool(re.search(r'(.{5,60}?)\1{3,}', translated))


class TranslationCoverageTest(unittest.TestCase):
    def test_preview_packs_do_not_contain_runaway_repetitions(self):
        for directory in ('translations', 'identity_translations'):
            for file in (ASSETS / directory).glob('*.json'):
                with self.subTest(language=file.stem, pack=directory):
                    data = json.loads(file.read_text(encoding='utf-8'))['translations']
                    self.assertEqual([], [key for key, value in data.items() if suspicious_translation(key, value)])

    def test_known_kashmiri_draft_problem_is_detected(self):
        draft = json.loads((ROOT / 'docs/translation_drafts/ks.json').read_text(encoding='utf-8'))['translations']
        self.assertTrue(suspicious_translation('All', draft['All']))

    def test_odia_preview_avoids_known_inserted_english_fragments(self):
        phrases = json.loads((ASSETS / 'translations/or.json').read_text(encoding='utf-8'))['translations']
        corruption = re.compile(r'ଅନ of ପଚାରିକ|କ\s+(?:government|account|log|official|match|No|support)\s+ଣସି|ପ\s+Read\s+|Histor\s+ତିହାସିକ|ମ\s+basic\s+ଳିକ|medicines\s+ଷଧ|[HJ]\s+ାଡଖଣ୍ଡ')
        self.assertEqual([], [key for key, value in phrases.items() if corruption.search(value)])

    def test_identity_previews_cover_bundled_catalogue(self):
        entries = json.loads((ASSETS / 'catalog.json').read_text(encoding='utf-8'))['entries']
        required = {value for e in entries for value in (e['name'], e['official_owner'])}
        expected = {p.stem for p in (ASSETS / 'translations').glob('*.json')} | {'hi'}
        files = list((ASSETS / 'identity_translations').glob('*.json'))
        self.assertEqual(expected, {p.stem for p in files})
        for file in files:
            with self.subTest(language=file.stem):
                data = json.loads(file.read_text(encoding='utf-8'))
                self.assertEqual(data['language'], file.stem)
                self.assertEqual(data['status'], 'machine-translated-preview')
                self.assertEqual([], sorted(k for k in required if not data['translations'].get(k)))

    def test_current_ui_and_active_descriptions_have_preview_text(self):
        source = (ROOT / 'app/src/main/java/com/bharatseva/hub/ui/BharatSevaScreens.kt').read_text(encoding='utf-8')
        ui = set(re.findall(r'tr\(\s*(?:hi|settings\.language\s*==\s*"hi")\s*,\s*"([^"\n]*)"', source))
        entries = json.loads((ASSETS / 'catalog.json').read_text(encoding='utf-8'))['entries']
        # These are passed to tr/stateLabel as variables, so the literal tr() scan misses them.
        categories = set(re.findall(r'ServiceCategory\("[^"]+",\s*"([^"]+)"', source))
        disclaimer = re.search(r'private const val DISCLAIMER\s*=\s*"([^"\n]+)"', source)
        self.assertTrue(categories, 'Could not find category labels in the UI source')
        self.assertIsNotNone(disclaimer, 'Could not find the full disclaimer in the UI source')
        states = {e['state'] for e in entries if e['state'] != 'central'}
        required = ui | categories | states | {disclaimer.group(1)} | {
            e['why_helpful']['en'] for e in entries if e['status'] == 'live'
        }
        for file in sorted((ASSETS / 'translations').glob('*.json')):
            with self.subTest(language=file.stem):
                data = json.loads(file.read_text(encoding='utf-8'))
                self.assertEqual(data['language'], file.stem)
                self.assertEqual(data['status'], 'machine-translated-preview')
                self.assertEqual([], sorted(k for k in required if not data['translations'].get(k)))


if __name__ == '__main__':
    unittest.main()
