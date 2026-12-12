import tempfile
import unittest
from pathlib import Path

from osp.design_check import check_design, decision_ids, review_focus_ids
from osp.md import parse_table, sections

VALID = (Path(__file__).parent / "fixtures" / "design" / "valid.md").read_text(encoding="utf-8")
TEMPLATE = (Path(__file__).resolve().parents[1] / "schemas" / "openspec-powers" / "templates" / "design.md").read_text(encoding="utf-8")


class DesignCheckTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.dir = Path(self._tmp.name)

    def tearDown(self):
        self._tmp.cleanup()

    def check(self, text, newline="\n"):
        path = self.dir / "design.md"
        with open(path, "w", encoding="utf-8", newline=newline) as f:
            f.write(text)
        return check_design(path)

    def codes(self, text):
        return [p.code for p in self.check(text)]

    def test_valid_design_has_no_problems(self):
        self.assertEqual(self.check(VALID), [])

    def test_crlf_and_trailing_spaces_parse_same(self):
        noisy = "\n".join(line + "  " for line in VALID.split("\n"))
        self.assertEqual(self.check(noisy, newline="\r\n"), [])

    def test_escaped_pipe_in_cell_not_split(self):
        header, rows = parse_table(sections(VALID, 2)["Impact Map"])
        self.assertEqual(len(header), 5)
        sync_row = rows[2]
        self.assertEqual(len(sync_row), 5)
        self.assertEqual(sync_row[1], "writes `a | b` items")

    def test_missing_impact_map(self):
        start = VALID.index("## Impact Map")
        end = VALID.index("## Reuse Map")
        self.assertIn("missing-section:Impact Map", self.codes(VALID[:start] + VALID[end:]))

    def test_decision_numbering_gap(self):
        text = VALID.replace("### D2: Evict", "### D3: Evict").replace("| D2 |", "| D3 |").replace("D1, D2", "D1, D3")
        self.assertIn("decision-numbering", self.codes(text))

    def test_impact_map_wrong_columns(self):
        text = VALID.replace("| Action | Decisions |", "| Fix | Decisions |")
        self.assertIn("impact-map-columns", self.codes(text))

    def test_impact_map_unknown_decision(self):
        text = VALID.replace("| evict after commit | D2 |", "| evict after commit | D9 |")
        problems = [p for p in self.check(text) if p.code == "impact-map-unknown-decision"]
        self.assertEqual(len(problems), 1)
        self.assertIn("D9", problems[0].message)

    def test_impact_map_without_how_found(self):
        text = "\n".join(l for l in VALID.split("\n") if not l.startswith("How found:"))
        self.assertIn("impact-map-how-found", self.codes(text))

    def test_review_focus_more_than_five(self):
        extra = "".join("- RF%d: case %d → handled\n" % (n, n) for n in range(3, 7))
        self.assertIn("review-focus-too-many", self.codes(VALID + extra))

    def test_review_focus_none_accepted(self):
        start = VALID.index("- RF1:")
        text = VALID[:start] + "None: checked empty, duplicate, and concurrent writes; specs cover them.\n"
        self.assertEqual(self.check(text), [])

    def test_unfilled_template_is_rejected(self):
        text = TEMPLATE.replace("### D1: <!-- decision title -->", "### D1: Cache reads")
        codes = self.codes(text)
        for code in ("impact-map-empty", "impact-map-how-found", "reuse-map-empty", "review-focus-format"):
            self.assertIn(code, codes)

    def test_empty_none_lines_are_rejected(self):
        text = VALID.replace(
            "None found: searched for existing cache helpers (grep -rn \"@Cacheable\\|RedisTemplate\" src/main).",
            "None found:",
        )
        self.assertIn("reuse-map-empty", self.codes(text))
        start = VALID.index("- RF1:")
        self.assertIn("review-focus-format", self.codes(VALID[:start] + "None:\n"))

    def test_ids_helpers(self):
        self.assertEqual(decision_ids(VALID), ["D1", "D2"])
        self.assertEqual(review_focus_ids(VALID), ["RF1", "RF2"])


if __name__ == "__main__":
    unittest.main()
