import json
import subprocess
import tempfile
import unittest
from pathlib import Path

from osp.doctor import doctor
from osp.settings import allow_web
from osp.state import ensure_git_exclude



def fake_run(version=None, error=None):
    def run(args, **kwargs):
        if error is not None:
            raise error
        return subprocess.CompletedProcess(args, 0, stdout=version + "\n", stderr="")
    return run


class DoctorTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.home = Path(self._tmp.name)
        self.env = {"HOME": str(self.home)}

    def tearDown(self):
        self._tmp.cleanup()

    def test_doctor_reports_web_allowed(self):
        root = self.home / "proj"
        root.mkdir()
        self.assertFalse(doctor(root, self.env, run=fake_run("2.4.0"))["web_allowed"])
        allow_web(root)
        self.assertTrue(doctor(root, self.env, run=fake_run("2.4.0"))["web_allowed"])
        self.assertFalse(doctor(None, self.env, run=fake_run("2.4.0"))["web_allowed"])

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
        self.assertNotIn("schemas", missing)

    def project(self, config=None):
        root = self.home / "app"
        (root / "openspec").mkdir(parents=True)
        if config is not None:
            (root / "openspec" / "config.yaml").write_text(config, encoding="utf-8")
        return root

    def test_doctor_project_schema(self):
        report = doctor(self.project("schema: spec-driven\n\ncontext: |\n  Java 21\n"), self.env, run=fake_run("2.4.0"))
        self.assertEqual((report["project_schema"], report["project_schema_ok"]), ("spec-driven", True))

    def test_doctor_custom_project_schema(self):
        report = doctor(self.project('schema: "team-custom"\n'), self.env, run=fake_run("2.4.0"))
        self.assertEqual((report["project_schema"], report["project_schema_ok"]), ("team-custom", False))

    def test_doctor_no_config(self):
        report = doctor(self.project(), self.env, run=fake_run("2.4.0"))
        self.assertEqual((report["project_schema"], report["project_schema_ok"]), (None, False))
        self.assertFalse(doctor(None, self.env, run=fake_run("2.4.0"))["state_excluded"])

    def test_doctor_state_excluded(self):
        root = self.project("schema: spec-driven\n")
        subprocess.run(["git", "init", "-q"], cwd=str(root), check=True)
        self.assertFalse(doctor(root, self.env, run=subprocess.run)["state_excluded"])
        ensure_git_exclude(root)
        self.assertTrue(doctor(root, self.env, run=subprocess.run)["state_excluded"])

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
