import subprocess
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[1]


def tracked_files():
    result = subprocess.run(["git", "ls-files"], cwd=str(REPO_ROOT), capture_output=True, text=True)
    return result.stdout.split("\n") if result.returncode == 0 else None


class RepoTest(unittest.TestCase):
    def test_no_compiled_files_tracked(self):
        files = tracked_files()
        if files is None:
            self.skipTest("not a git checkout")
        compiled = [f for f in files if "__pycache__/" in f or f.endswith(".pyc")]
        self.assertEqual(compiled, [])


if __name__ == "__main__":
    unittest.main()
