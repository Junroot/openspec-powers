import json
import subprocess
import tempfile
import unittest
from pathlib import Path

import osp
from osp.doctor import doctor
from osp.install import ensure_gitignore, install_schemas

REPO_ROOT = Path(__file__).resolve().parents[1]
NAMES = ["openspec-powers", "openspec-powers-light"]


def fake_run(version=None, error=None):
    def run(args, **kwargs):
        if error is not None:
            raise error
        return subprocess.CompletedProcess(args, 0, stdout=version + "\n", stderr="")
    return run


class InstallTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.project = Path(self._tmp.name)
        (self.project / "openspec").mkdir()
        self.schemas = self.project / "openspec" / "schemas"

    def tearDown(self):
        self._tmp.cleanup()

    def test_install_into_fresh_project(self):
        result = install_schemas(REPO_ROOT, self.project, force=False)
        self.assertEqual((result.installed, result.conflicts), (NAMES, []))
        for name in NAMES:
            self.assertEqual((self.schemas / name / ".osp-version").read_text(encoding="utf-8").strip(), osp.VERSION)
            self.assertTrue((self.schemas / name / "schema.yaml").is_file())

    def test_install_identical_target_is_installed(self):
        install_schemas(REPO_ROOT, self.project, force=False)
        result = install_schemas(REPO_ROOT, self.project, force=False)
        self.assertEqual((result.installed, result.conflicts), (NAMES, []))

    def test_install_conflict_without_force(self):
        install_schemas(REPO_ROOT, self.project, force=False)
        edited = self.schemas / "openspec-powers" / "templates" / "design.md"
        edited.write_text("# Our own design template\n", encoding="utf-8")
        result = install_schemas(REPO_ROOT, self.project, force=False)
        self.assertEqual(result.conflicts, ["openspec-powers"])
        self.assertEqual(result.installed, ["openspec-powers-light"])
        self.assertEqual(edited.read_text(encoding="utf-8"), "# Our own design template\n")

    def test_install_force_overwrites(self):
        install_schemas(REPO_ROOT, self.project, force=False)
        edited = self.schemas / "openspec-powers" / "templates" / "design.md"
        edited.write_text("# Our own design template\n", encoding="utf-8")
        stray = self.schemas / "openspec-powers" / "templates" / "extra.md"
        stray.write_text("x\n", encoding="utf-8")
        result = install_schemas(REPO_ROOT, self.project, force=True)
        self.assertEqual((result.installed, result.conflicts), (NAMES, []))
        shipped = (REPO_ROOT / "schemas" / "openspec-powers" / "templates" / "design.md").read_bytes()
        self.assertEqual(edited.read_bytes(), shipped)
        self.assertFalse(stray.exists())

    def test_ensure_gitignore_idempotent(self):
        (self.project / ".gitignore").write_text("build/", encoding="utf-8")
        self.assertTrue(ensure_gitignore(self.project))
        self.assertFalse(ensure_gitignore(self.project))
        lines = (self.project / ".gitignore").read_text(encoding="utf-8").split("\n")
        self.assertEqual(lines.count(".openspec-powers/"), 1)
        self.assertIn("build/", lines)


class DoctorTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.home = Path(self._tmp.name)
        self.env = {"HOME": str(self.home)}

    def tearDown(self):
        self._tmp.cleanup()

    def test_doctor_versions(self):
        ok = doctor(None, self.env, run=fake_run("2.4.0"))
        self.assertEqual((ok["openspec_version"], ok["openspec_ok"]), ("2.4.0", True))
        newer = doctor(None, self.env, run=fake_run("2.10.1"))
        self.assertTrue(newer["openspec_ok"])
        old = doctor(None, self.env, run=fake_run("2.3.1"))
        self.assertEqual((old["openspec_version"], old["openspec_ok"]), ("2.3.1", False))
        missing = doctor(None, self.env, run=fake_run(error=FileNotFoundError("openspec")))
        self.assertEqual((missing["openspec_version"], missing["openspec_ok"]), (None, False))
        self.assertFalse(missing["openspec_root"])
        self.assertEqual(missing["schemas"], {name: None for name in NAMES})

    def test_doctor_reports_installed_schemas(self):
        project = self.home / "app"
        (project / "openspec").mkdir(parents=True)
        install_schemas(REPO_ROOT, project, force=False)
        report = doctor(project, self.env, run=fake_run("2.4.0"))
        self.assertTrue(report["openspec_root"])
        self.assertEqual(report["schemas"], {name: osp.VERSION for name in NAMES})

    def test_doctor_detects_superpowers(self):
        config = self.home / "custom-config"
        (config / "plugins").mkdir(parents=True)
        (config / "plugins" / "installed_plugins.json").write_text(json.dumps(
            {"version": 2, "plugins": {"superpowers@anthropic-plugin-directory": [{}]}}
        ), encoding="utf-8")
        env = dict(self.env, CLAUDE_CONFIG_DIR=str(config))
        report = doctor(None, env, run=fake_run("2.4.0"))
        self.assertTrue(report["superpowers_installed"])
        self.assertEqual(report["superpowers_plugins"], ["superpowers@anthropic-plugin-directory"])
        absent = doctor(None, self.env, run=fake_run("2.4.0"))
        self.assertEqual((absent["superpowers_installed"], absent["superpowers_plugins"]), (False, []))


if __name__ == "__main__":
    unittest.main()
