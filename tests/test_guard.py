import json
import subprocess
import tempfile
import unittest
from datetime import datetime, timezone
from pathlib import Path

from osp.approval import write_approval
from osp.guard import decide
from osp.state import STATE_DIR, approval_path, clear_current, find_project_root, read_current, write_current

REPO_ROOT = Path(__file__).resolve().parents[1]
NOW = datetime(2026, 12, 12, 10, 0, 0, tzinfo=timezone.utc)


class GuardTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name).resolve() / "app"
        self.change = self.root / "openspec" / "changes" / "add-cache"
        (self.change / "specs" / "items").mkdir(parents=True)
        (self.change / "design.md").write_text("# Design\n", encoding="utf-8")
        (self.change / "specs" / "items" / "spec.md").write_text("# Spec\n", encoding="utf-8")
        (self.root / "src" / "main" / "kotlin").mkdir(parents=True)

    def tearDown(self):
        self._tmp.cleanup()

    def event(self, file_path, cwd=None, tool="Edit"):
        return {
            "hook_event_name": "PreToolUse",
            "cwd": str(cwd or self.root),
            "tool_name": tool,
            "tool_input": {"file_path": str(file_path)},
        }

    def source(self):
        return self.root / "src" / "main" / "kotlin" / "A.kt"

    def assert_deny(self, decision, *fragments):
        self.assertIsNotNone(decision)
        out = decision["hookSpecificOutput"]
        self.assertEqual(out["hookEventName"], "PreToolUse")
        self.assertEqual(out["permissionDecision"], "deny")
        for fragment in fragments:
            self.assertIn(fragment, out["permissionDecisionReason"])

    def test_allows_when_no_openspec_root(self):
        plain = Path(self._tmp.name).resolve() / "plain"
        plain.mkdir()
        self.assertIsNone(find_project_root(plain))
        self.assertIsNone(decide(self.event(plain / "A.java", cwd=plain)))

    def test_allows_when_no_state(self):
        self.assertIsNone(decide(self.event(self.source())))

    def test_allows_when_state_corrupt(self):
        state = self.root / STATE_DIR
        state.mkdir()
        (state / "state.json").write_text("{not json", encoding="utf-8")
        self.assertIsNone(read_current(self.root))
        self.assertIsNone(decide(self.event(self.source())))

    def test_allows_light_path(self):
        write_current(self.root, "add-cache", "light")
        self.assertIsNone(decide(self.event(self.source())))

    def test_denies_when_approval_missing(self):
        write_current(self.root, "add-cache", "full")
        self.assert_deny(decide(self.event(self.source())), "'add-cache'", "missing", "clear-current")

    def test_denies_when_stale(self):
        write_current(self.root, "add-cache", "full")
        write_approval(self.change, approval_path(self.root, "add-cache"), 1, NOW)
        (self.change / "design.md").write_text("# Design\n\nChanged.\n", encoding="utf-8")
        self.assert_deny(decide(self.event(self.source())), "stale")

    def test_allows_when_fresh(self):
        write_current(self.root, "add-cache", "full")
        write_approval(self.change, approval_path(self.root, "add-cache"), 1, NOW)
        self.assertIsNone(decide(self.event(self.source())))

    def test_allows_when_change_dir_absent(self):
        write_current(self.root, "archived-change", "full")
        self.assertIsNone(decide(self.event(self.source())))

    def test_allows_after_clear_current(self):
        write_current(self.root, "add-cache", "full")
        clear_current(self.root)
        self.assertIsNone(decide(self.event(self.source())))

    def test_path_resolution(self):
        write_current(self.root, "add-cache", "full")
        self.assertIsNone(decide(self.event("openspec/changes/add-cache/design.md")))
        self.assert_deny(decide(self.event("src/main/kotlin/A.kt")))
        outside = Path(self._tmp.name).resolve() / "elsewhere" / "B.java"
        self.assertIsNone(decide(self.event(outside)))
        self.assert_deny(decide(self.event(self.root / STATE_DIR / "state.json")), "written only by the osp helper")

    def test_nested_cwd_finds_root(self):
        write_current(self.root, "add-cache", "full")
        self.assert_deny(decide(self.event("A.kt", cwd=self.root / "src" / "main" / "kotlin")))

    def test_monorepo_root_found_from_target(self):
        # Claude started at the monorepo root, which has no openspec/; the service does.
        mono = Path(self._tmp.name).resolve()
        write_current(self.root, "add-cache", "full")
        self.assert_deny(decide(self.event(self.source(), cwd=mono)), "add-cache")
        self.assert_deny(decide(self.event("app/src/main/kotlin/A.kt", cwd=mono)))

    def test_nested_inner_root_not_governed_by_outer(self):
        inner = self.root / "libs" / "inner"
        (inner / "openspec" / "changes" / "z").mkdir(parents=True)
        write_current(self.root, "add-cache", "full")
        self.assertIsNone(decide(self.event(inner / "openspec" / "changes" / "z" / "design.md")))
        self.assertIsNone(decide(self.event(inner / "src" / "B.kt")))

    def approve(self):
        write_approval(self.change, approval_path(self.root, "add-cache"), 1, NOW)

    def test_tasks_md_gated_until_fresh(self):
        write_current(self.root, "add-cache", "full")
        tasks = self.change / "tasks.md"
        self.assert_deny(decide(self.event(tasks)), "missing", "tasks.md")
        self.approve()
        self.assertIsNone(decide(self.event(tasks)))

    def test_design_and_specs_editable_before_approval(self):
        write_current(self.root, "add-cache", "full")
        self.assertIsNone(decide(self.event(self.change / "design.md")))
        self.assertIsNone(decide(self.event(self.change / "specs" / "items" / "spec.md")))
        self.assertIsNone(decide(self.event(self.change / "proposal.md")))

    def test_other_tasks_files_not_gated(self):
        write_current(self.root, "add-cache", "full")
        self.assertIsNone(decide(self.event(self.root / "openspec" / "changes" / "other" / "tasks.md")))
        archived = self.root / "openspec" / "changes" / "archive" / "2026-01-01-add-cache" / "tasks.md"
        self.assertIsNone(decide(self.event(archived)))

    def test_reviews_dir_is_writable_and_approvals_are_not(self):
        write_current(self.root, "add-cache", "full")
        review = self.root / STATE_DIR / "reviews" / "add-cache" / "round-1.md"
        self.assertIsNone(decide(self.event(review)))
        self.assertIsNone(decide(self.event(review, tool="Write")))
        self.assertIsNone(decide(self.event(".openspec-powers/reviews/add-cache/round-1.md", tool="Write")))
        for denied in (
            self.root / STATE_DIR / "approvals" / "add-cache.md",
            self.root / STATE_DIR / "state.json",
            ".openspec-powers/reviews/../state.json",
            ".openspec-powers/reviews/../approvals/add-cache.md",
            self.root / STATE_DIR / "reviews",
        ):
            with self.subTest(path=str(denied)):
                self.assert_deny(decide(self.event(denied, tool="Write")), "written only by the osp helper")

    def test_research_note_writable(self):
        write_current(self.root, "add-cache", "full")
        note = self.root / STATE_DIR / "research" / "add-cache.md"
        self.assertIsNone(decide(self.event(note, tool="Write")))
        self.assertIsNone(decide(self.event(".openspec-powers/research/add-cache.md", tool="Write")))

    def test_research_dir_cannot_escape(self):
        write_current(self.root, "add-cache", "full")
        for denied in (
            ".openspec-powers/research/../state.json",
            ".openspec-powers/research/../approvals/add-cache.md",
            self.root / STATE_DIR / "research",
        ):
            with self.subTest(path=str(denied)):
                self.assert_deny(decide(self.event(denied, tool="Write")), "written only by the osp helper")

    def test_state_dir_protected_without_current_change(self):
        event = self.event(".openspec-powers/approvals/x.md", tool="Write")
        self.assert_deny(decide(event), "written only by the osp helper", "osp_cli.py")

    def test_source_dir_named_openspec_is_not_a_project_root(self):
        write_current(self.root, "add-cache", "full")
        package = self.root / "src" / "main" / "java" / "com" / "acme"
        (package / "openspec").mkdir(parents=True)
        self.assert_deny(decide(self.event(package / "openspec" / "Foo.java")))
        self.assert_deny(decide(self.event(package / "Bar.java")))
        self.assertEqual(find_project_root(package), self.root)

    def test_notebook_path(self):
        write_current(self.root, "add-cache", "full")
        event = self.event(self.source(), tool="NotebookEdit")
        event["tool_input"] = {"notebook_path": str(self.root / "analysis.ipynb")}
        self.assert_deny(decide(event))

    def test_write_current_rejects_unknown_path(self):
        with self.assertRaises(ValueError):
            write_current(self.root, "add-cache", "medium")

    def test_hook_script_end_to_end(self):
        write_current(self.root, "add-cache", "full")
        script = REPO_ROOT / "hooks" / "guard_edit.py"
        result = subprocess.run(
            ["python3", str(script)], input=json.dumps(self.event(self.source())),
            capture_output=True, text=True,
        )
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assert_deny(json.loads(result.stdout), "add-cache")
        self.assertIn(str(REPO_ROOT / "scripts" / "osp_cli.py"), result.stdout.replace("\\\"", "\""))

        bad = subprocess.run(["python3", str(script)], input="not json", capture_output=True, text=True)
        self.assertEqual((bad.returncode, bad.stdout), (0, ""))


if __name__ == "__main__":
    unittest.main()
