"""Static QA for the updated native Compose design; not a substitute for building an APK."""
import unittest
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / 'app/src/main/java/com/bharatseva/hub/ui/BharatSevaScreens.kt'
THEME = ROOT / 'app/src/main/java/com/bharatseva/hub/ui/BharatSevaTheme.kt'

class DesignContractTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.src = SRC.read_text(encoding='utf-8')
        cls.theme = THEME.read_text(encoding='utf-8')

    def test_native_component_structure(self):
        for component in ('HomeHeader(', 'CornerDecoration(', 'BrandSymbol(', 'CategoryTile(',
                          'ServiceRow(', 'ItemDetailScreen(', 'CategoryListScreen(',
                          'ExamLinksScreen(', 'JobsResultsScreen(', 'SettingsScreen(', 'SavedScreen('):
            self.assertIn(component, self.src)

    def test_four_new_bottom_nav_routes(self):
        for route in ('"home"', '"categories"', '"favorites"', '"settings"'):
            self.assertIn(route, self.src)
        self.assertIn('BrandedBottomBar(', self.src)

    def test_exact_unofficial_disclaimer(self):
        self.assertIn('Unofficial directory. Not affiliated with any government body. We only link to official apps and sites.', self.src)
        self.assertIn('DisclaimerNote(hi)', self.src)

    def test_source_contains_ref_palette(self):
        for value in ('0xFF047645', '0xFFFF921E', '0xFF0E1913', '0xFFFEFEFC'):
            self.assertIn(value, self.theme)

    def test_previews_all_generated(self):
        pngs = sorted((ROOT/'design/mockups').glob('*.png'))
        self.assertEqual(14, len(pngs))
        for f in pngs:
            with Image.open(f) as im:
                self.assertEqual((900, 2000), im.size)

if __name__ == '__main__': unittest.main()
