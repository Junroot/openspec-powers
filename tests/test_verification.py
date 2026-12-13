import shutil
import tempfile
import unittest
from pathlib import Path

from osp.verification import (
    VERIFICATION_FILE, TestRun, append_run, check_verification, count_items, final_verdict, open_findings,
    parse_runs, red_tasks, render_template,
)

REPO_ROOT = Path(__file__).resolve().parents[1]
TEMPLATE = (REPO_ROOT / "templates" / "verification.md").read_text(encoding="utf-8")
VALID_DESIGN = Path(__file__).parent / "fixtures" / "design" / "valid.md"

TASKS = """# Tasks

## Global Constraints

- Java 21.

## 1. Cache

- [x] 1.1 Cache reads; test `ACacheTest#hit` (implements: D1)
- [x] 1.2 Evict on writes; run the existing tests (implements: D2)
"""

SPEC = """# Spec

## ADDED Requirements

### Requirement: Cached reads
The system SHALL cache reads.

#### Scenario: Second read hits the cache
- **WHEN** an item is read twice
- **THEN** the store is read once

#### Scenario: Missing item is not cached
- **WHEN** an unknown id is read
- **THEN** 404 is returned and nothing is cached
"""

LIGHT_DESIGN = """# Design

## Context
The amount is grouped.

## Fix
Write the raw value.

## Callers checked
- `Foo#bar` (GET /x), direct: unchanged, other format
- `Baz#qux` (GET /y), through `Foo#bar`: unchanged, other format
"""

RUNS = [
    TestRun("1.1", "fail", "mvn -q test -Dtest=ACacheTest", 1, "2026-12-14T10:00:00Z"),
    TestRun("1.1", "pass", "mvn -q test -Dtest=ACacheTest", 0, "2026-12-14T10:05:00Z"),
    TestRun("1.2", "pass", "mvn -q test", 0, "2026-12-14T10:10:00Z"),
    TestRun("full", "pass", "mvn -q test", 0, "2026-12-14T10:20:00Z"),
]


def _fill(text, section, body):
    """Put `body` right after the `## section` heading line."""
    head = "## %s\n" % section
    i = text.index(head) + len(head)
    return text[:i] + "\n" + body.strip("\n") + "\n" + text[i:]


def _table_rows(text, section, rows):
    head = "## %s\n" % section
    start = text.index(head)
    nxt = text.find("\n## ", start + len(head))
    block = text[start:nxt if nxt != -1 else len(text)]
    filled = block.rstrip("\n") + "\n" + "".join("| %s |\n" % " | ".join(r) for r in rows)
    return text[:start] + filled + ("\n" if nxt != -1 else "") + (text[nxt + 1:] if nxt != -1 else "")


class VerificationTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)
        self.change = self.root / "openspec" / "changes" / "add-cache"
        (self.change / "specs" / "item-cache").mkdir(parents=True)
        (self.change / "specs" / "item-cache" / "spec.md").write_text(SPEC, encoding="utf-8")
        (self.change / "tasks.md").write_text(TASKS, encoding="utf-8")
        self.v = self.change / VERIFICATION_FILE
        self.final = self.root / "final.md"

    def tearDown(self):
        self._tmp.cleanup()

    def full(self, runs=RUNS, scenarios=None, impact=None, decisions=None, final_rows=None, verdict="Verdict: pass",
             no_red="- 1.2: runs the existing tests only", fill_sections=True):
        shutil.copyfile(VALID_DESIGN, self.change / "design.md")
        self.v.write_text(render_template(TEMPLATE, "full"), encoding="utf-8")
        for run in runs:
            append_run(self.v, run, [])
        text = self.v.read_text(encoding="utf-8")
        if no_red:
            text = _fill(text, "No RED", no_red)
        text = _table_rows(text, "Scenarios", scenarios if scenarios is not None else [
            ["Second read hits the cache", "`ACacheTest#hit`"], ["Missing item is not cached", "`ACacheTest#miss`"]])
        text = _table_rows(text, "Impact Map Evidence", impact if impact is not None else [
            ["GET /items/{id}", "`ACacheTest#hit`"], ["PUT /items/{id}", "`ACacheTest#put`"],
            ["ItemSyncConsumer", "`ItemSyncConsumer.java:40`"]])
        text = _table_rows(text, "Decisions", decisions if decisions is not None else [
            ["D1", "1.1", "`ACacheTest#hit`"], ["D2", "1.2", "`ACacheTest#put`"]])
        text = _table_rows(text, "Final Review", final_rows or [])
        if fill_sections:
            text = _fill(text, "Reuse Check", "None: the tasks add no general-purpose code.")
            text = _fill(text, "Decisions Made For You", "None")
            text = _fill(text, "Deferred", "None")
        self.v.write_text(text, encoding="utf-8")
        if verdict is not None:
            self.final.write_text("# Final review: add-cache\n\n## Findings\n\n%s\n" % verdict, encoding="utf-8")
        return check_verification(self.change, "full", self.final)

    def light(self, callers):
        (self.change / "design.md").write_text(LIGHT_DESIGN, encoding="utf-8")
        self.v.write_text(render_template(TEMPLATE, "light"), encoding="utf-8")
        for run in RUNS:
            append_run(self.v, run, [])
        text = _fill(self.v.read_text(encoding="utf-8"), "No RED", "- 1.2: runs the existing tests only")
        text = _table_rows(text, "Scenarios", [["Second read hits the cache", "`ACacheTest#hit`"],
                                              ["Missing item is not cached", "`ACacheTest#miss`"]])
        text = _table_rows(text, "Callers Evidence", callers)
        for section in ("Reuse Check", "Decisions Made For You", "Deferred"):
            text = _fill(text, section, "None")
        self.v.write_text(text, encoding="utf-8")
        return check_verification(self.change, "light", None)

    @staticmethod
    def codes(problems):
        return [p.code for p in problems]

    def test_template_has_full_or_light_sections(self):
        full, light = render_template(TEMPLATE, "full"), render_template(TEMPLATE, "light")
        self.assertIn("## Impact Map Evidence", full)
        self.assertIn("## Final Review", full)
        self.assertIn("## Decisions\n", full)
        self.assertNotIn("## Callers Evidence", full)
        self.assertIn("## Callers Evidence", light)
        self.assertNotIn("## Decisions\n", light)
        self.assertNotIn("## Final Review", light)
        self.assertNotIn("## Impact Map Evidence", light)
        for text in (full, light):
            self.assertIn("## Decisions Made For You", text)
            self.assertIn("## Deferred", text)

    def test_append_and_parse_runs_round_trip(self):
        self.v.write_text(render_template(TEMPLATE, "full"), encoding="utf-8")
        append_run(self.v, RUNS[0], ["Tests run: 1, Failures: 1"])
        append_run(self.v, RUNS[1], [])
        text = self.v.read_text(encoding="utf-8")
        self.assertEqual(parse_runs(text), RUNS[:2])
        self.assertIn("  > Tests run: 1, Failures: 1", text)
        runs = text.split("## Test Runs", 1)[1].split("\n## ", 1)[0]
        self.assertIn("mvn -q test -Dtest=ACacheTest", runs)

    def test_complete_full_verification_passes(self):
        self.assertEqual(self.full(), [])

    def test_unchecked_task_and_missing_green_are_reported(self):
        (self.change / "tasks.md").write_text(TASKS.replace("- [x] 1.2", "- [ ] 1.2"), encoding="utf-8")
        problems = self.full(runs=[RUNS[0], RUNS[3]])
        self.assertIn("task-unchecked", self.codes(problems))
        self.assertIn("no-green", self.codes(problems))

    def test_red_and_green_must_use_the_same_command(self):
        runs = [TestRun("1.1", "fail", "mvn test -Dtest=Typo", 1, "2026-12-14T10:00:00Z"),
                TestRun("1.1", "pass", "mvn test -Dtest=ACacheTest", 0, "2026-12-14T10:05:00Z")] + RUNS[2:]
        problems = self.full(runs=runs)
        self.assertEqual(self.codes(problems), ["no-red"])
        self.assertIn("1.1", problems[0].message)

    def test_no_red_line_stands_in_for_a_fail_run(self):
        self.assertNotIn("no-red", self.codes(self.full()))
        problems = self.full(no_red="None")
        self.assertEqual(self.codes(problems), ["no-red"])
        self.assertIn("1.2", problems[0].message)

    def test_full_run_must_follow_the_last_task_pass(self):
        runs = [RUNS[0], RUNS[1], TestRun("full", "pass", "mvn -q test", 0, "2026-12-14T10:07:00Z"), RUNS[2]]
        self.assertEqual(self.codes(self.full(runs=runs)), ["no-full-run"])
        self.assertEqual(self.codes(self.full(runs=RUNS[:3])), ["no-full-run"])

    def test_every_scenario_needs_a_test(self):
        problems = self.full(scenarios=[["Second read hits the cache", "`ACacheTest#hit`"],
                                        ["Missing item is not cached", ""]])
        self.assertEqual(self.codes(problems), ["scenario-missing"])
        self.assertIn("Missing item is not cached", problems[0].message)

    def test_full_path_needs_impact_and_decision_evidence(self):
        problems = self.full(impact=[["GET /items/{id}", "`ACacheTest#hit`"], ["`PUT /items/{id}`", "`ACacheTest#put`"]],
                             decisions=[["D1", "1.1", "`ACacheTest#hit`"], ["D2", "1.2", ""]])
        self.assertEqual(sorted(self.codes(problems)), ["decision-evidence", "impact-evidence"])
        messages = " ".join(p.message for p in problems)
        self.assertIn("ItemSyncConsumer", messages)
        self.assertIn("D2", messages)

    def test_full_path_needs_final_review_handling(self):
        problems = self.full(verdict="Verdict: blocked (2 findings)", final_rows=[["Race on evict", "fixed: `ACacheTest#race`"]])
        self.assertEqual(self.codes(problems), ["final-review-handling"])
        ok = self.full(verdict="Verdict: blocked (2 findings)",
                       final_rows=[["Race on evict", "fixed: `ACacheTest#race`"], ["Old API", "Open: needs a design change"]])
        self.assertEqual(ok, [])
        self.final.unlink()
        self.assertEqual(self.codes(check_verification(self.change, "full", self.final)), ["final-review-missing"])
        self.final.write_text("# Final review\n\n## Findings\n", encoding="utf-8")
        self.assertEqual(self.codes(check_verification(self.change, "full", self.final)), ["final-review-missing"])
        self.assertEqual(self.codes(check_verification(self.change, "full", None)), ["final-review-missing"])

    def test_light_path_needs_callers_evidence(self):
        self.assertEqual(self.light([["`Foo#bar` (GET /x)", "`FooTest#keeps`"], ["Baz#qux", "`BazTest#keeps`"]]), [])
        self.assertEqual(self.codes(self.light([])), ["callers-evidence", "callers-evidence"])
        problems = self.light([["Baz#qux", "`BazTest#keeps`"]])
        self.assertEqual(self.codes(problems), ["callers-evidence"])
        self.assertIn("Foo#bar", problems[0].message)

    def test_light_path_without_callers_checked_needs_one_row(self):
        (self.change / "design.md").write_text("# Design\n\n## Context\nx\n\n## Decision\ny\n", encoding="utf-8")
        self.v.write_text(render_template(TEMPLATE, "light"), encoding="utf-8")
        problems = check_verification(self.change, "light", None)
        self.assertIn("callers-evidence", self.codes(problems))

    def test_empty_required_sections_are_reported(self):
        problems = self.full(fill_sections=False)
        self.assertEqual(self.codes(problems), ["empty-section"] * 3)
        messages = " ".join(p.message for p in problems)
        for section in ("Reuse Check", "Decisions Made For You", "Deferred"):
            self.assertIn(section, messages)

    def test_task_without_number_is_reported(self):
        (self.change / "tasks.md").write_text(TASKS + "- [x] Tidy up (implements: none)\n", encoding="utf-8")
        self.assertIn("task-number", self.codes(self.full()))

    def test_missing_file_is_reported(self):
        self.assertEqual(self.codes(check_verification(self.change, "light", None)), ["missing-file"])

    def test_final_verdict_reads_bold_and_case_variants(self):
        cases = (("Verdict: pass", ("pass", 0)), ("**Verdict: pass**", ("pass", 0)), ("Verdict: Pass", ("pass", 0)),
                 ("_Verdict: pass_", ("pass", 0)), ("Verdict: blocked (3 findings)", ("blocked", 3)),
                 ("**Verdict:** blocked (1 finding)", ("blocked", 1)), ("Looks fine", None))
        for line, want in cases:
            with self.subTest(line=line):
                self.final.write_text("# Final review\n\n## Findings\n\n- x\n\n%s\n\n" % line, encoding="utf-8")
                self.assertEqual(final_verdict(self.final), want)
        self.assertIsNone(final_verdict(self.root / "absent.md"))

    def test_counts_for_the_record(self):
        self.full(final_rows=[["Race", "Open: needs a design change"], ["Dup", "open: proposal"], ["Old", "fixed"],
                              ["Order", "Partly fixed: `T#order`. Open: needs a design change"],
                              ["Reopened", "fixed: reopen: none"]])
        text = self.v.read_text(encoding="utf-8")
        self.assertEqual(red_tasks(text), 1)
        self.assertEqual(count_items(text, "Deferred"), 0)
        self.assertEqual(open_findings(text), 3)
        text = text.replace("## Deferred\n\nNone", "## Deferred\n\n- Extract a shared helper (touches 3 callers)\n- Rename x")
        self.assertEqual(count_items(text, "Deferred"), 2)


if __name__ == "__main__":
    unittest.main()
