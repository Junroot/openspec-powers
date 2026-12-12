import shutil
import tempfile
import unittest
from pathlib import Path

from osp.tasks_check import check_tasks, parse_task_lines

DESIGN = Path(__file__).parent / "fixtures" / "design" / "valid.md"  # D1, D2, RF1, RF2

VALID_TASKS = """# Tasks

## Global Constraints

- Java 21, Spring Boot 3.3: use java.time, never java.util.Date

## 1. Cache

- [ ] 1.1 Add ItemCache read-through in ItemService; ItemCacheTest (implements: D1; pins: RF1)
- [ ] 1.2 Evict in ItemController.put and ItemSyncConsumer; EvictionTest (implements: D2; pins: RF2)
- [ ] 1.3 Document the cache TTL in README (implements: none)
"""


class TasksCheckTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.dir = Path(self._tmp.name)
        shutil.copy(DESIGN, self.dir / "design.md")

    def tearDown(self):
        self._tmp.cleanup()

    def check(self, text, design=True):
        path = self.dir / "tasks.md"
        path.write_text(text, encoding="utf-8")
        return check_tasks(path, self.dir / "design.md" if design else None)

    def codes(self, text, design=True):
        return [p.code for p in self.check(text, design)]

    def test_full_path_valid(self):
        self.assertEqual(self.check(VALID_TASKS), [])

    def test_missing_global_constraints(self):
        text = VALID_TASKS.replace("## Global Constraints\n\n- Java 21, Spring Boot 3.3: use java.time, never java.util.Date\n", "")
        self.assertIn("missing-global-constraints", self.codes(text))

    def test_task_without_annotation_full_path(self):
        text = VALID_TASKS.replace(" EvictionTest (implements: D2; pins: RF2)", " EvictionTest")
        problems = [p for p in self.check(text) if p.code == "task-annotation"]
        self.assertEqual(len(problems), 1)
        self.assertIn("1.2", problems[0].message)

    def test_unimplemented_decision(self):
        text = VALID_TASKS.replace("(implements: D2; pins: RF2)", "(implements: D1; pins: RF2)")
        problems = [p for p in self.check(text) if p.code == "unimplemented-decision"]
        self.assertEqual(len(problems), 1)
        self.assertIn("D2", problems[0].message)

    def test_unknown_decision(self):
        text = VALID_TASKS.replace("(implements: none)", "(implements: D7)")
        self.assertIn("unknown-decision", self.codes(text))

    def test_unknown_review_focus(self):
        text = VALID_TASKS.replace("(implements: none)", "(implements: none; pins: RF9)")
        self.assertIn("unknown-review-focus", self.codes(text))

    def test_unpinned_review_focus(self):
        text = VALID_TASKS.replace("(implements: D2; pins: RF2)", "(implements: D2)")
        problems = [p for p in self.check(text) if p.code == "unpinned-review-focus"]
        self.assertEqual(len(problems), 1)
        self.assertIn("RF2", problems[0].message)

    def test_implements_none_allowed(self):
        text = VALID_TASKS + "- [ ] 1.4 Bump the version (implements: none)\n"
        self.assertEqual(self.check(text), [])

    def test_light_path_annotations_optional(self):
        text = "# Tasks\n\n## Global Constraints\n\n- Kotlin 2.0\n\n## 1. Fix\n\n- [ ] 1.1 Fix the typo; GreetingTest\n"
        self.assertEqual(self.check(text, design=False), [])

    def test_parse_checked_and_unchecked(self):
        lines = parse_task_lines(
            "- [x] 1.1 A (implements: D1; pins: RF1)\n"
            "- [ ] 1.2 B (implements: none)\n"
            "- [ ] 1.3 C\n"
        )
        self.assertEqual([(t.number, t.done, t.implements, t.pins) for t in lines], [
            ("1.1", True, ["D1"], ["RF1"]),
            ("1.2", False, [], []),
            ("1.3", False, None, []),
        ])
        self.assertEqual(lines[0].text, "A")


if __name__ == "__main__":
    unittest.main()
