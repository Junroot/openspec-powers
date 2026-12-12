import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest import mock

import run as run_module
from osp_eval import toolchain

REPO = Path(__file__).resolve().parents[1]


def _fake_jdk(root: Path, version: str = "21.0.12") -> Path:
    (root / "bin").mkdir(parents=True)
    (root / "bin" / "java").write_text("#!/bin/sh\n", encoding="utf-8")
    (root / "release").write_text('IMPLEMENTOR="x"\nJAVA_VERSION="%s"\n' % version, encoding="utf-8")
    return root


def _ok(cmd, **kwargs):
    return subprocess.CompletedProcess(cmd, 0, "", "")


class ToolchainTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name).resolve()
        self.home = self.root / "home"
        self.home.mkdir()
        env = mock.patch.dict(os.environ, {"HOME": str(self.home)})
        env.start()
        self.addCleanup(env.stop)
        # Temp dirs may live under /tmp on some systems; only the home rule applies by default.
        roots = mock.patch.object(toolchain, "_forbidden_roots", lambda: [self.home])
        roots.start()
        self.addCleanup(roots.stop)
        self.calls = []

    def runner(self, cmd, **kwargs):
        self.calls.append((list(cmd), kwargs))
        return _ok(cmd)

    def test_jdk_major(self):
        self.assertEqual(toolchain.jdk_major(_fake_jdk(self.root / "a", "21.0.12")), 21)
        self.assertEqual(toolchain.jdk_major(_fake_jdk(self.root / "b", "17")), 17)
        self.assertEqual(toolchain.jdk_major(_fake_jdk(self.root / "c", "1.8.0_402")), 8)

    def test_prepare_copies_jdk_from_home(self):
        jdk = _fake_jdk(self.home / "jdks" / "21")
        tool = self.root / "tool"
        toolchain.prepare(tool, jdk, REPO, run=self.runner)
        self.assertFalse((tool / "jdk").is_symlink())
        self.assertTrue((tool / "jdk" / "bin" / "java").is_file())
        self.assertTrue((tool / "m2").is_dir())

    def test_prepare_links_jdk_outside_home(self):
        jdk = _fake_jdk(self.root / "elsewhere" / "jdk21")
        tool = self.root / "tool"
        toolchain.prepare(tool, jdk, REPO, run=self.runner)
        self.assertTrue((tool / "jdk").is_symlink())
        self.assertEqual((tool / "jdk").resolve(), jdk.resolve())

    def test_prepare_warms_each_fixture_online_with_cache_starter(self):
        poms = []

        def run(cmd, **kwargs):
            if cmd[0] == "mvn":
                self.assertNotIn("-o", cmd)
                self.assertIn("-Dmaven.repo.local=%s" % (self.root / "tool" / "m2"), cmd)
                self.assertEqual(kwargs["env"]["JAVA_HOME"], str(self.root / "tool" / "jdk"))
                poms.append((Path(kwargs["cwd"]) / "pom.xml").read_text(encoding="utf-8"))
            return _ok(cmd)
        toolchain.prepare(self.root / "tool", _fake_jdk(self.root / "jdk"), REPO, run=run)
        self.assertGreaterEqual(len(poms), 4)  # two fixtures, plus a patched run each
        self.assertTrue(any("spring-boot-starter-cache" in p for p in poms))

    def test_prepare_skips_stray_files_in_fixtures(self):
        repo = self.root / "repo"
        shutil.copytree(str(REPO / "evaluation" / "fixtures"), str(repo / "evaluation" / "fixtures"))
        shutil.copytree(str(REPO / "evaluation" / "hidden-tests"), str(repo / "evaluation" / "hidden-tests"))
        (repo / "evaluation" / "fixtures" / ".DS_Store").write_bytes(b"\0")
        toolchain.prepare(self.root / "tool", _fake_jdk(self.root / "jdk"), repo, run=self.runner)
        self.assertTrue(any(c[0][0] == "mvn" for c in self.calls))

    def test_prepare_skips_fixture_dirs_without_a_pom(self):
        repo = self.root / "repo"
        shutil.copytree(str(REPO / "evaluation" / "fixtures"), str(repo / "evaluation" / "fixtures"),
                        ignore=shutil.ignore_patterns("target"))
        shutil.copytree(str(REPO / "evaluation" / "hidden-tests"), str(repo / "evaluation" / "hidden-tests"))
        (repo / "evaluation" / "fixtures" / "tools").mkdir()
        (repo / "evaluation" / "fixtures" / "tools" / "generate.py").write_text("print()\n")
        warmed = []

        def run(cmd, **kwargs):
            if cmd[0] == "mvn":
                warmed.append((Path(kwargs["cwd"]) / "pom.xml").is_file())
            return _ok(cmd)
        toolchain.prepare(self.root / "tool", _fake_jdk(self.root / "jdk"), repo, run=run)
        self.assertTrue(warmed)
        self.assertTrue(all(warmed))

    def test_prepare_rejects_tool_dir_in_home_and_non_21_jdk(self):
        jdk21 = _fake_jdk(self.root / "j21")
        with self.assertRaises(ValueError):
            toolchain.prepare(self.home / "tool", jdk21, REPO, run=self.runner)
        with self.assertRaises(ValueError):
            toolchain.prepare(self.root / "tool", _fake_jdk(self.root / "j17", "17.0.1"), REPO, run=self.runner)
        self.assertEqual(self.calls, [])
        self.assertFalse((self.root / "tool").exists())

    def test_prepare_rejects_tool_dir_in_users_and_tmp(self):
        jdk21 = _fake_jdk(self.root / "j21")
        real = [self.home, Path("/Users"), Path("/tmp"), Path("/private/tmp")]
        with mock.patch.object(toolchain, "_forbidden_roots", lambda: real):
            for bad in ("/tmp/osp-x", "/private/tmp/osp-x", "/Users/Shared/osp-x"):
                with self.assertRaises(ValueError, msg=bad):
                    toolchain.prepare(Path(bad), jdk21, REPO, run=self.runner)
        self.assertEqual(self.calls, [])

    def test_default_tool_dir_is_outside_sandbox_blind_spots(self):
        self.assertEqual(str(toolchain.DEFAULT_TOOL_DIR), "/opt/homebrew/var/osp-eval")


class PreflightLoadCheckTest(unittest.TestCase):
    def _runner(self, text):
        seen = []

        def run(cmd, **kwargs):
            seen.append((cmd, kwargs))
            return subprocess.CompletedProcess(cmd, 0, text, "")
        return run, seen

    def test_could_not_load_output_fails(self):
        run, seen = self._runner("✗ e1-design: bad yaml\nCouldn't load 1 case file — see above.\n")
        error = run_module.check_suite_loads(REPO / "evaluation" / "out" / "suite-plugin", REPO, run)
        self.assertIn("could not load", error)
        cmd, kwargs = seen[0]
        self.assertEqual(cmd[cmd.index("--eval-dir") + 1], "evaluation/out/suite-plugin")
        self.assertIn("--max-cost-usd", cmd)
        self.assertEqual(cmd[cmd.index("--ablation") + 1], "none")
        self.assertEqual(kwargs["stdin"], subprocess.DEVNULL)

    def test_output_with_neither_marker_fails(self):
        run, _ = self._runner("Error: not logged in\n")
        self.assertNotEqual(run_module.check_suite_loads(Path("/x/suite-plugin"), REPO, run), "")

    def test_clean_load_passes(self):
        run, _ = self._runner("No eval cases found matching --case __osp_preflight_no_match__\n")
        self.assertEqual(run_module.check_suite_loads(Path("/x/suite-plugin"), REPO, run), "")


if __name__ == "__main__":
    unittest.main()


class PreflightParentTest(unittest.TestCase):
    def test_missing_tool_dir_parent_fails_with_advice(self):
        lines = []
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, str(tmp), True)
        args = mock.Mock(jdk=str(_fake_jdk(tmp / "j")), tool_dir=str(tmp / "missing" / "osp-eval"))
        with mock.patch.object(run_module.toolchain, "prepare") as prepare:
            code = run_module.preflight(
                args, run=lambda cmd, **kw: subprocess.CompletedProcess(cmd, 0, "9.9.9", ""), out=lines.append)
        self.assertEqual(code, 1)
        prepare.assert_not_called()
        self.assertTrue(any("--tool-dir" in l and "outside home" in l for l in lines))


class PreflightCrashTest(unittest.TestCase):
    def test_unexpected_exceptions_become_fail_lines(self):
        lines = []
        args = mock.Mock(jdk=str(_fake_jdk(Path(tempfile.mkdtemp()))), tool_dir="/tmp/osp-eval-unit")
        boom = mock.Mock(side_effect=RuntimeError("git apply failed"))
        with mock.patch.object(run_module.toolchain, "prepare"), \
                mock.patch.object(run_module, "check_hidden_test", boom), \
                mock.patch.object(run_module, "build_openspec_plugin", side_effect=ValueError("bad")), \
                mock.patch.object(run_module, "build_suite", side_effect=ValueError("bad")):
            code = run_module.preflight(
                args, run=lambda cmd, **kw: subprocess.CompletedProcess(cmd, 0, "9.9.9", ""), out=lines.append)
        self.assertEqual(code, 1)
        self.assertTrue(any("e1-impl" in l and "FAIL" in l and "git apply failed" in l for l in lines))
        self.assertTrue(any("openspec plugin" in l and "FAIL" in l for l in lines))
        self.assertTrue(lines[-1].startswith("preflight: failed"))
