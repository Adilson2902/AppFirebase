"""Execute com python3 tests/test_menu.py. Verifica o contrato estático do menu."""
from pathlib import Path
import re
import unittest
from xml.etree import ElementTree as ET

MAIN = Path(__file__).resolve().parents[1] / "app/src/main"
ANDROID = "{http://schemas.android.com/apk/res/android}"


class MenuTest(unittest.TestCase):
    def setUp(self):
        self.root = ET.parse(MAIN / "res/layout/activity_main.xml").getroot()
        self.cards = self.root.findall(".//androidx.cardview.widget.CardView")

    def test_scroll(self):
        self.assertEqual(self.root.tag, "ScrollView")
        self.assertEqual(self.root.get(ANDROID + "fillViewport"), "true")
        self.assertEqual(len(self.root), 1)
        self.assertEqual(self.root[0].get(ANDROID + "layout_height"), "wrap_content")

    def test_references(self):
        source = (MAIN / "java/com/example/firebasecurso2/MainActivity.java").read_text(encoding="utf-8")
        expected = set(re.findall(r"findViewById\(R\.id\.(\w+)\)", source))
        actual = [card.get(ANDROID + "id").split("/")[-1] for card in self.cards]
        self.assertEqual(len(expected), 5)
        self.assertCountEqual(actual, expected)

    def test_scalable_labels(self):
        strings = ET.parse(MAIN / "res/values/strings.xml").getroot()
        keys = {"@string/" + node.get("name") for node in strings if node.text}
        for card in self.cards:
            label = card.find("TextView")
            self.assertEqual(card.get(ANDROID + "layout_height"), "wrap_content")
            self.assertEqual(card.get(ANDROID + "focusable"), "true")
            self.assertEqual(label.get(ANDROID + "layout_height"), "wrap_content")
            self.assertTrue(label.get(ANDROID + "textSize").endswith("sp"))
            self.assertIn(label.get(ANDROID + "text"), keys)
            self.assertIsNone(label.get(ANDROID + "maxLines"))


if __name__ == "__main__":
    unittest.main()
