import tempfile
import unittest
from pathlib import Path

from osp.research import research_summary, start_research
from tests.helpers import PROPOSAL, SPEC

TABLE = "| Source | Practice | Pitfall | Applies when |\n|---|---|---|---|\n"


class ResearchTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        tmp = Path(self._tmp.name)
        self.change = tmp / "openspec" / "changes" / "add-cache"
        (self.change / "specs" / "item-cache").mkdir(parents=True)
        (self.change / "proposal.md").write_text(PROPOSAL, encoding="utf-8")
        (self.change / "specs" / "item-cache" / "spec.md").write_text(SPEC, encoding="utf-8")
        self.note = tmp / ".openspec-powers" / "research" / "add-cache.md"

    def tearDown(self):
        self._tmp.cleanup()

    def write(self, text):
        self.note.parent.mkdir(parents=True, exist_ok=True)
        self.note.write_text(text, encoding="utf-8")
        return self.note

    def test_start_writes_header_with_hashes(self):
        self.assertTrue(start_research(self.change, self.note))
        text = self.note.read_text(encoding="utf-8")
        self.assertTrue(text.startswith("# Prior Art Research: add-cache\n\n## Researched\n\n- proposal.md sha256:"))
        self.assertIn("- specs/item-cache/spec.md sha256:", text)
        self.assertTrue(text.endswith("\n## Notes\n\n"))

    def test_start_keeps_an_existing_note_unless_new(self):
        start_research(self.change, self.note)
        self.note.write_text(self.note.read_text(encoding="utf-8") + "kept\n", encoding="utf-8")
        self.assertFalse(start_research(self.change, self.note))
        self.assertIn("kept", self.note.read_text(encoding="utf-8"))
        self.assertTrue(start_research(self.change, self.note, new=True))
        self.assertNotIn("kept", self.note.read_text(encoding="utf-8"))

    def test_summary_reads_a_table_or_none_found(self):
        row = "| https://x | p | q | r |\n"
        got = research_summary(self.write("## Summary\n\n" + TABLE + row))
        self.assertEqual(got, (TABLE + row).strip())
        self.assertEqual(research_summary(self.write("## Summary\n\nNone found: searched X\n")),
                         "None found: searched X")

    def test_summary_without_rows_is_not_a_summary(self):
        for body in ("## Summary\n", "## Summary\n\n" + TABLE, "## Summary\n\nNone found:\n",
                     "## Notes\n\nNone found: x\n", "## Summary\n\n" + TABLE + "| | p | q | r |\n",
                     "## Summary\n\n<!-- None found: x -->\n"):
            self.assertIsNone(research_summary(self.write(body)), body)

    def test_summary_of_a_missing_note_is_none(self):
        self.assertIsNone(research_summary(self.note))


if __name__ == "__main__":
    unittest.main()
