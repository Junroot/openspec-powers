import json
import tempfile
import unittest
from pathlib import Path

from osp.settings import allow_web, web_allowed


class SettingsTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)
        self.file = self.root / ".claude" / "settings.local.json"

    def tearDown(self):
        self._tmp.cleanup()

    def write(self, text):
        self.file.parent.mkdir(parents=True, exist_ok=True)
        self.file.write_text(text, encoding="utf-8")

    def test_allow_web_creates_the_file(self):
        self.assertFalse(web_allowed(self.root))
        self.assertEqual(allow_web(self.root), "added")
        data = json.loads(self.file.read_text(encoding="utf-8"))
        self.assertEqual(data["permissions"]["allow"], ["WebSearch", "WebFetch"])
        self.assertTrue(web_allowed(self.root))

    def test_allow_web_is_idempotent(self):
        allow_web(self.root)
        before = self.file.read_bytes()
        self.assertEqual(allow_web(self.root), "present")
        self.assertEqual(self.file.read_bytes(), before)

    def test_allow_web_keeps_other_settings_and_refuses_bad_json(self):
        self.write(json.dumps({
            "enabledPlugins": {"x@y": False},
            "permissions": {"allow": ["Bash(ls:*)"], "deny": ["Read(./.env)"]},
        }))
        self.assertEqual(allow_web(self.root), "added")
        data = json.loads(self.file.read_text(encoding="utf-8"))
        self.assertEqual(data["enabledPlugins"], {"x@y": False})
        self.assertEqual(data["permissions"]["deny"], ["Read(./.env)"])
        self.assertEqual(data["permissions"]["allow"], ["Bash(ls:*)", "WebSearch", "WebFetch"])
        self.write("{not json")
        self.assertEqual(allow_web(self.root), "invalid")
        self.assertEqual(self.file.read_bytes(), b"{not json")
        self.assertFalse(web_allowed(self.root))

    def test_allow_web_refuses_foreign_shapes(self):
        for text in ('[1]', '{"permissions": []}', '{"permissions": {"allow": "x"}}'):
            self.write(text)
            self.assertEqual(allow_web(self.root), "invalid", text)
            self.assertEqual(self.file.read_text(encoding="utf-8"), text)

    def test_allow_web_adds_only_the_missing_entry(self):
        self.write('{"permissions": {"allow": ["WebFetch"]}}')
        self.assertEqual(allow_web(self.root), "added")
        data = json.loads(self.file.read_text(encoding="utf-8"))
        self.assertEqual(data["permissions"]["allow"], ["WebFetch", "WebSearch"])


if __name__ == "__main__":
    unittest.main()
