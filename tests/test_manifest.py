import json
import unittest
from pathlib import Path

import osp

ROOT = Path(__file__).resolve().parents[1]


class ManifestTest(unittest.TestCase):
    def test_plugin_manifest_matches_version(self):
        data = json.loads((ROOT / ".claude-plugin" / "plugin.json").read_text(encoding="utf-8"))
        self.assertEqual(data["name"], "openspec-powers")
        self.assertEqual(data["version"], osp.VERSION)
        self.assertEqual(data["license"], "MIT")

    def test_marketplace_lists_plugin(self):
        data = json.loads((ROOT / ".claude-plugin" / "marketplace.json").read_text(encoding="utf-8"))
        self.assertEqual(data["plugins"][0]["name"], "openspec-powers")
        self.assertEqual(data["plugins"][0]["source"], "./")


if __name__ == "__main__":
    unittest.main()
