import tempfile
import unittest
from pathlib import Path

from osp.design_check import check_design
from osp.tasks_check import check_tasks
from osp.verification import render_template
from tests.helpers import OPENSPEC, REPO_ROOT, make_openspec_project, run, write_plugin_change


class TemplatesTest(unittest.TestCase):
    def test_templates_shipped(self):
        self.assertTrue((REPO_ROOT / "templates" / "design.md").is_file())
        self.assertTrue((REPO_ROOT / "templates" / "tasks.md").is_file())
        self.assertFalse((REPO_ROOT / "schemas").exists())


@unittest.skipIf(OPENSPEC is None, "openspec binary not on PATH")
class SpecDrivenTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.project = make_openspec_project(Path(self._tmp.name))

    def tearDown(self):
        self._tmp.cleanup()

    def test_plugin_change_is_valid_spec_driven(self):
        change = write_plugin_change(self.project, "add-cache")
        self.assertIn("schema: spec-driven", (change / ".openspec.yaml").read_text(encoding="utf-8"))
        result = run([OPENSPEC, "validate", "add-cache", "--strict"], self.project, check=False)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        import json
        status = json.loads(run([OPENSPEC, "status", "--change", "add-cache", "--json"], self.project).stdout)
        self.assertEqual({a["id"]: a["status"] for a in status["artifacts"]},
                         {"proposal": "done", "specs": "done", "design": "done", "tasks": "done"})
        self.assertEqual(check_design(change / "design.md"), [])
        self.assertEqual(check_tasks(change / "tasks.md", change / "design.md"), [])

    def test_validate_and_archive_accept_a_change_with_verification_md(self):
        change = write_plugin_change(self.project, "add-cache")
        template = (REPO_ROOT / "templates" / "verification.md").read_text(encoding="utf-8")
        (change / "verification.md").write_text(render_template(template, "full"), encoding="utf-8")
        result = run([OPENSPEC, "validate", "add-cache", "--strict"], self.project, check=False)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        result = run([OPENSPEC, "archive", "add-cache", "--yes"], self.project, check=False)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        archived = list((self.project / "openspec" / "changes" / "archive").glob("*add-cache/verification.md"))
        self.assertEqual(len(archived), 1, result.stdout)


if __name__ == "__main__":
    unittest.main()
