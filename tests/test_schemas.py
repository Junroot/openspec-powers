import json
import tempfile
import unittest
from pathlib import Path

from tests.helpers import OPENSPEC, copy_schemas, make_openspec_project, run


def status(project: Path, change: str) -> dict:
    out = run([OPENSPEC, "status", "--change", change, "--json"], project).stdout
    return json.loads(out)


def by_id(data: dict) -> dict:
    return {a["id"]: a for a in data["artifacts"]}


@unittest.skipIf(OPENSPEC is None, "openspec binary not on PATH")
class SchemaTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.project = make_openspec_project(Path(self._tmp.name))
        copy_schemas(self.project)

    def tearDown(self):
        self._tmp.cleanup()

    def test_full_schema_validates_and_orders(self):
        result = run([OPENSPEC, "schema", "validate", "openspec-powers"], self.project, check=False)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        run([OPENSPEC, "new", "change", "demo", "--schema", "openspec-powers"], self.project)
        data = status(self.project, "demo")
        self.assertEqual(
            [a["id"] for a in data["artifacts"]],
            ["proposal", "specs", "design", "design-approved", "tasks"],
        )
        requires = {a["id"]: a.get("requires", []) for a in data["artifacts"]}
        self.assertEqual(requires, {
            "proposal": [],
            "specs": ["proposal"],
            "design": ["proposal"],
            "design-approved": ["design", "specs"],
            "tasks": ["design-approved"],
        })
        self.assertEqual(data["applyRequires"], ["tasks"])

    def test_light_schema_skip_specs(self):
        run([OPENSPEC, "new", "change", "fix", "--schema", "openspec-powers-light"], self.project)
        change = self.project / "openspec" / "changes" / "fix"
        with open(change / ".openspec.yaml", "a", encoding="utf-8") as f:
            f.write("skip_specs: true\n")
        arts = by_id(status(self.project, "fix"))
        self.assertEqual(arts["specs"]["status"], "skipped")
        self.assertEqual(arts["tasks"]["status"], "blocked")
        (change / "proposal.md").write_text("# Proposal\n\nFix a typo.\n", encoding="utf-8")
        arts = by_id(status(self.project, "fix"))
        self.assertEqual(arts["tasks"]["status"], "ready")

    def test_project_default_untouched(self):
        run([OPENSPEC, "new", "change", "other"], self.project)
        meta = (self.project / "openspec" / "changes" / "other" / ".openspec.yaml").read_text(encoding="utf-8")
        self.assertIn("schema: spec-driven", meta)


if __name__ == "__main__":
    unittest.main()
