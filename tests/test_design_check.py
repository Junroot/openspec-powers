import tempfile
import unittest
from pathlib import Path

from osp.design_check import check_design, decision_ids, review_focus_ids
from osp.md import parse_table, sections

VALID = (Path(__file__).parent / "fixtures" / "design" / "valid.md").read_text(encoding="utf-8")
TEMPLATE = (Path(__file__).resolve().parents[1] / "templates" / "design.md").read_text(encoding="utf-8")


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
        text = text.replace("| D2, RF2 |", "| D2 |")
        self.assertEqual(self.check(text), [])

    def test_unfilled_template_is_rejected(self):
        text = TEMPLATE.replace("### D1: <!-- decision title -->", "### D1: Cache reads")
        codes = self.codes(text)
        for code in ("impact-map-empty", "impact-map-how-found", "reuse-map-empty", "prior-art-empty",
                     "review-focus-format"):
            self.assertIn(code, codes)

    def test_empty_none_lines_are_rejected(self):
        text = VALID.replace(
            "None found: searched for existing cache helpers (grep -rn \"@Cacheable\\|RedisTemplate\" src/main).",
            "None found:",
        )
        self.assertIn("reuse-map-empty", self.codes(text))
        start = VALID.index("- RF1:")
        self.assertIn("review-focus-format", self.codes(VALID[:start] + "None:\n"))

    def with_prior_art(self, rows):
        header = "| Source | Practice | Pitfall | Handled by |\n|---|---|---|---|\n"
        start = VALID.index("## Prior Art")
        end = VALID.index("## Risks / Trade-offs")
        return VALID[:start] + "## Prior Art\n\n" + header + rows + "\n\n" + VALID[end:]

    def test_missing_prior_art(self):
        start = VALID.index("## Prior Art")
        end = VALID.index("## Risks / Trade-offs")
        self.assertIn("missing-section:Prior Art", self.codes(VALID[:start] + VALID[end:]))

    def test_prior_art_none_found_line_passes(self):
        start = VALID.index("## Prior Art")
        end = VALID.index("## Risks / Trade-offs")
        text = VALID[:start] + "## Prior Art\n\nNone found: searched the web for similar caches.\n\n" + VALID[end:]
        self.assertEqual(self.check(text), [])

    def test_prior_art_needs_rows_or_none_found(self):
        self.assertIn("prior-art-empty", self.codes(self.with_prior_art("")))
        self.assertIn("prior-art-empty", self.codes(self.with_prior_art("| | | | |")))

    def test_prior_art_wrong_columns(self):
        text = VALID.replace("| Pitfall | Handled by |", "| Pitfall | Done by |")
        self.assertIn("prior-art-columns", self.codes(text))

    def test_handled_by_must_not_be_empty(self):
        for cell in ("—", " "):
            problems = [p for p in self.check(self.with_prior_art("| https://a.example/x | p | q | %s |" % cell))
                        if p.code == "prior-art-handled-by"]
            self.assertEqual(len(problems), 1, cell)
            self.assertIn("row 1", problems[0].message)
            self.assertIn("https://a.example/x", problems[0].message)

    def test_handled_by_rejects_other_tokens(self):
        self.assertIn("prior-art-handled-by", self.codes(self.with_prior_art("| s | p | q | fixed later |")))
        self.assertIn("prior-art-handled-by", self.codes(self.with_prior_art("| s | p | q | D1, maybe |")))

    def test_unknown_ids_are_reported(self):
        problems = [p for p in self.check(self.with_prior_art("| s | p | q | D9, RF7 |"))
                    if p.code == "prior-art-unknown-id"]
        self.assertEqual(len(problems), 2)
        self.assertIn("D9", problems[0].message)
        self.assertIn("RF7", problems[1].message)

    def test_known_ids_and_risk_pass_case_insensitively(self):
        self.assertEqual(self.check(self.with_prior_art("| s | p | q | D1, rf1, risk |")), [])

    def test_na_cell_is_read_whole(self):
        ok = "| s | p | q | N/A: no concurrent writers, one service owns the table |"
        self.assertEqual(self.check(self.with_prior_art(ok)), [])
        bad = self.with_prior_art("| s | p | q | N/A: |")
        self.assertIn("prior-art-handled-by", self.codes(bad))

    def test_risk_needs_a_risks_section(self):
        start = VALID.index("## Risks / Trade-offs")
        end = VALID.index("## Review Focus")
        self.assertIn("prior-art-risk", self.codes(VALID[:start] + VALID[end:]))
        empty = VALID[:start] + "## Risks / Trade-offs\n\n<!-- nothing yet -->\n\n" + VALID[end:]
        self.assertIn("prior-art-risk", self.codes(empty))

    def test_template_headings_include_prior_art(self):
        self.assertIn("## Prior Art", TEMPLATE)
        self.assertLess(TEMPLATE.index("## Reuse Map"), TEMPLATE.index("## Prior Art"))
        self.assertLess(TEMPLATE.index("## Prior Art"), TEMPLATE.index("## Risks / Trade-offs"))

    def test_ids_helpers(self):
        self.assertEqual(decision_ids(VALID), ["D1", "D2"])
        self.assertEqual(review_focus_ids(VALID), ["RF1", "RF2"])


if __name__ == "__main__":
    unittest.main()
