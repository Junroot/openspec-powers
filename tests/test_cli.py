import io
import shutil
import subprocess
import tempfile
import unittest
from contextlib import redirect_stderr, redirect_stdout
from pathlib import Path

from osp.approval import APPROVAL_FILE
from osp.cli import main
from osp.state import read_current
from tests.helpers import OPENSPEC, make_openspec_project, run

REPO_ROOT = Path(__file__).resolve().parents[1]
VALID_DESIGN = Path(__file__).parent / "fixtures" / "design" / "valid.md"


def call(*argv):
    out = io.StringIO()
    with redirect_stdout(out), redirect_stderr(io.StringIO()):
        code = main([str(a) for a in argv])
    return code, out.getvalue()


class CliTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name).resolve()
        self.change = self.root / "openspec" / "changes" / "add-cache"
        self.change.mkdir(parents=True)

    def tearDown(self):
        self._tmp.cleanup()

    def test_cli_approve_refuses_invalid_design(self):
        (self.change / "design.md").write_text("# Design\n\n## Context\n\nTBD\n", encoding="utf-8")
        code, out = call("approve", self.change, "--rounds", 1)
        self.assertEqual(code, 1)
        self.assertIn("missing-section:Impact Map", out)
        self.assertFalse((self.change / APPROVAL_FILE).exists())

    def test_cli_approval_status_exit_codes(self):
        shutil.copy(VALID_DESIGN, self.change / "design.md")
        code, out = call("approval-status", self.change)
        self.assertEqual((code, out.split("\n")[0]), (1, "missing"))
        self.assertEqual(call("approve", self.change, "--rounds", 2)[0], 0)
        code, out = call("approval-status", self.change)
        self.assertEqual((code, out.split("\n")[0]), (0, "fresh"))
        with open(self.change / "design.md", "a", encoding="utf-8") as f:
            f.write("\nEdited after review.\n")
        code, out = call("approval-status", self.change)
        self.assertEqual(code, 1)
        self.assertIn("stale", out)
        self.assertIn("design.md", out)

    def test_cli_check_design_and_tasks(self):
        shutil.copy(VALID_DESIGN, self.change / "design.md")
        self.assertEqual(call("check-design", self.change), (0, ""))
        (self.change / "tasks.md").write_text("# Tasks\n\n## 1. Work\n\n- [ ] 1.1 Do it\n", encoding="utf-8")
        code, out = call("check-tasks", self.change)
        self.assertEqual(code, 1)
        self.assertIn("missing-global-constraints", out)
        self.assertIn("task-annotation", out)

    def test_cli_set_and_clear_current(self):
        self.assertEqual(call("set-current", "add-cache", "--path", "full", "--root", self.root)[0], 0)
        self.assertEqual(tuple(read_current(self.root)), ("add-cache", "full"))
        self.assertEqual(call("set-current", "no-such-change", "--path", "full", "--root", self.root)[0], 2)
        self.assertEqual(tuple(read_current(self.root)), ("add-cache", "full"))
        self.assertEqual(call("clear-current", "--root", self.root)[0], 0)
        self.assertIsNone(read_current(self.root))

    def test_cli_install_conflict_exit_code(self):
        self.assertEqual(call("install-schemas", self.root)[0], 0)
        (self.root / "openspec" / "schemas" / "openspec-powers-light" / "schema.yaml").write_text("name: x\n", encoding="utf-8")
        code, out = call("install-schemas", self.root)
        self.assertEqual(code, 3)
        self.assertIn("openspec-powers-light", out)
        self.assertIn(".openspec-powers/", (self.root / ".gitignore").read_text(encoding="utf-8"))

    def test_osp_cli_script_runs(self):
        result = subprocess.run(
            ["python3", str(REPO_ROOT / "scripts" / "osp_cli.py"), "approval-status", str(self.change)],
            capture_output=True, text=True,
        )
        self.assertEqual((result.returncode, result.stdout.strip()), (1, "missing"))

    @unittest.skipIf(OPENSPEC is None, "openspec binary not on PATH")
    def test_cli_end_to_end_with_openspec(self):
        (self.root / "real").mkdir()
        project = make_openspec_project(self.root / "real")
        self.assertEqual(call("install-schemas", project)[0], 0)
        out = run([OPENSPEC, "schema", "which", "openspec-powers"], project).stdout
        self.assertIn("Source: project", out)


if __name__ == "__main__":
    unittest.main()
