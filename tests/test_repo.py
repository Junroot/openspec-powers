import re
import subprocess
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[1]
# Documents written for people. Each has a Korean companion `<name>.ko.md` next to it.
HUMAN_DOCS = ("README.md", "evaluation/README.md", "evaluation/answer-key.md")


def tracked_files():
    result = subprocess.run(["git", "ls-files"], cwd=str(REPO_ROOT), capture_output=True, text=True)
    return result.stdout.split("\n") if result.returncode == 0 else None


class RepoTest(unittest.TestCase):
    def test_no_compiled_files_tracked(self):
        files = tracked_files()
        if files is None:
            self.skipTest("not a git checkout")
        compiled = [f for f in files if "__pycache__/" in f or f.endswith(".pyc")]
        self.assertEqual(compiled, [])

    def test_v3_record_warns_that_e3_grading_is_stale(self):
        record = REPO_ROOT / "evaluation" / "records" / "2026-12-12-baseline-v3"
        for name in ("summary.md", "summary.ko.md"):
            header = (record / name).read_text(encoding="utf-8").split("\n# ")[0]
            self.assertIn("e3-design", header, name)
            self.assertIn("answer-key", header, name)

    def test_current_record_is_plan3c(self):
        import json
        readme = (REPO_ROOT / "evaluation" / "README.md").read_text(encoding="utf-8")
        found = re.search(r"records/(\d{4}-\d{2}-\d{2}-plan3c)", readme)
        self.assertIsNotNone(found, "evaluation/README.md names no plan3c record")
        record = REPO_ROOT / "evaluation" / "records" / found.group(1)
        for name in ("baseline.meta.json", "plugin.meta.json"):
            meta = json.loads((record / name).read_text(encoding="utf-8"))
            self.assertIn("inputs", meta, name)
        plugin = [json.loads(line) for line in (record / "plugin.runs.jsonl").read_text(encoding="utf-8").splitlines() if line]
        self.assertTrue([r for r in plugin if r["case"] == "e1-impl" and "verified" in r])

    def test_human_docs_have_korean_companion_in_sync(self):
        fence = re.compile(r"^```.*?^```", re.M | re.S)
        for name in HUMAN_DOCS:
            english = REPO_ROOT / name
            korean = english.with_name(english.stem + ".ko.md")
            with self.subTest(doc=name):
                self.assertTrue(korean.is_file(), f"{korean.name} is missing")
                en_text = english.read_text(encoding="utf-8")
                ko_text = korean.read_text(encoding="utf-8")
                self.assertIn(f"]({korean.name})", en_text, "English doc must link the Korean one")
                self.assertIn(f"]({english.name})", ko_text, "Korean doc must link the English one")
                # Commands and paths are not translated, and both docs keep the same sections.
                # Diagrams are translated, so only their number has to match.
                en_blocks, ko_blocks = fence.findall(en_text), fence.findall(ko_text)
                diagram = re.compile(r"^```mermaid\b")
                self.assertEqual([b for b in ko_blocks if not diagram.match(b)],
                                 [b for b in en_blocks if not diagram.match(b)])
                self.assertEqual(len([b for b in ko_blocks if diagram.match(b)]),
                                 len([b for b in en_blocks if diagram.match(b)]))
                self.assertEqual(
                    len(re.findall(r"^#{1,6} ", ko_text, re.M)), len(re.findall(r"^#{1,6} ", en_text, re.M))
                )


if __name__ == "__main__":
    unittest.main()
