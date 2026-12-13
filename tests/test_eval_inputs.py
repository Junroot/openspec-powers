import dataclasses
import re
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from osp_eval.cases import case_by_name
from osp_eval.inputs import case_paths, input_hashes
from osp_eval.suite import PLUGIN_PATHS

REPO = Path(__file__).resolve().parents[1]


class InputHashTests(unittest.TestCase):
    def test_input_hashes_are_short_hex(self):
        hashes = input_hashes(REPO, ["e1-design", "e3-impl"])
        self.assertEqual(set(hashes), {"e1-design", "e3-impl", "plugin"})
        for key, value in hashes.items():
            self.assertRegex(value, r"^[0-9a-f]{16}$", key)

    def test_input_hash_changes_with_the_fixture(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, str(tmp), True)
        for rel in ["evaluation/cases", "evaluation/fixtures/catalog-java", "evaluation/fixtures/catalog-kotlin"] + list(PLUGIN_PATHS):
            src = REPO / rel
            if src.is_dir():
                shutil.copytree(str(src), str(tmp / rel), ignore=shutil.ignore_patterns("target", "__pycache__"))
            elif src.is_file():
                (tmp / rel).parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(str(src), str(tmp / rel))
        env = {"GIT_CONFIG_NOSYSTEM": "1", "GIT_CONFIG_GLOBAL": "/dev/null", "PATH": "/usr/bin:/bin"}
        subprocess.run(["git", "init", "-q"], cwd=str(tmp), check=True, env=env)
        subprocess.run(["git", "add", "-A"], cwd=str(tmp), check=True, env=env)
        before = input_hashes(tmp, ["e1-design", "e3-design"])
        extra = tmp / "evaluation" / "fixtures" / "catalog-java" / "src" / "main" / "java" / "Extra.java"
        extra.write_text("class Extra {}\n", encoding="utf-8")
        untracked = input_hashes(tmp, ["e1-design", "e3-design"])
        self.assertNotEqual(before["e1-design"], untracked["e1-design"])
        extra.unlink()
        self.assertEqual(before, input_hashes(tmp, ["e1-design", "e3-design"]))
        pom = tmp / "evaluation" / "fixtures" / "catalog-java" / "pom.xml"
        pom.write_text(pom.read_text(encoding="utf-8") + "\n<!-- changed -->\n", encoding="utf-8")
        after = input_hashes(tmp, ["e1-design", "e3-design"])
        self.assertNotEqual(before["e1-design"], after["e1-design"])
        self.assertEqual(before["e3-design"], after["e3-design"])
        self.assertEqual(before["plugin"], after["plugin"])

    def test_input_hash_covers_a_seeded_change(self):
        plain = case_by_name("e1-design")
        seeded = dataclasses.replace(plain, seed=True)
        self.assertNotIn("evaluation/changes/catalog-java/add-item-cache", case_paths("e1-design"))
        with mock.patch("osp_eval.inputs.case_by_name", return_value=seeded):
            self.assertIn("evaluation/changes/catalog-java/add-item-cache", case_paths("e1-design"))
            seeded_hash = input_hashes(REPO, ["e1-design"])["e1-design"]
        self.assertNotEqual(seeded_hash, input_hashes(REPO, ["e1-design"])["e1-design"])


if __name__ == "__main__":
    unittest.main()
