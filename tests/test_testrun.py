import os
import sys
import tempfile
import time
import unittest
from datetime import datetime, timezone
from pathlib import Path

from osp.testrun import EXCERPT_LINES, record_test
from osp.verification import VERIFICATION_FILE, parse_runs, render_template

REPO_ROOT = Path(__file__).resolve().parents[1]
TEMPLATE = (REPO_ROOT / "templates" / "verification.md").read_text(encoding="utf-8")
TASKS = "# Tasks\n\n## Global Constraints\n\n- Java 21.\n\n## 1. Work\n\n- [ ] 1.1 Do it (implements: none)\n"
NOW = datetime(2026, 12, 14, 10, 0, 0, tzinfo=timezone.utc)
PY = sys.executable


class RecordTestTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name).resolve()
        self.change = self.root / "openspec" / "changes" / "c"
        self.change.mkdir(parents=True)
        (self.change / "tasks.md").write_text(TASKS, encoding="utf-8")
        self.v = self.change / VERIFICATION_FILE
        self.v.write_text(render_template(TEMPLATE, "light"), encoding="utf-8")

    def tearDown(self):
        self._tmp.cleanup()

    def runs(self):
        return parse_runs(self.v.read_text(encoding="utf-8"))

    def test_fail_run_is_recorded_only_when_it_fails(self):
        recorded, _ = record_test(self.change, "1.1", "fail", [PY, "-c", "import sys; sys.exit(1)"], now=NOW)
        self.assertTrue(recorded)
        recorded, message = record_test(self.change, "1.1", "fail", [PY, "-c", "pass"], now=NOW)
        self.assertFalse(recorded)
        self.assertIn("does not pin", message)
        self.assertEqual([(r.task, r.expect, r.exit_code) for r in self.runs()], [("1.1", "fail", 1)])
        self.assertEqual(self.runs()[0].at, "2026-12-14T10:00:00Z")

    def test_pass_run_is_recorded_only_when_it_passes(self):
        self.assertFalse(record_test(self.change, "1.1", "pass", [PY, "-c", "import sys; sys.exit(2)"], now=NOW)[0])
        self.assertTrue(record_test(self.change, "full", "pass", [PY, "-c", "pass"], now=NOW)[0])
        self.assertEqual([(r.task, r.expect) for r in self.runs()], [("full", "pass")])

    def test_command_runs_from_the_project_root(self):
        record_test(self.change, "1.1", "pass", [PY, "-c", "import os; open('where.txt', 'w').write(os.getcwd())"], now=NOW)
        self.assertEqual(Path((self.root / "where.txt").read_text()).resolve(), self.root)

    def test_excerpt_keeps_the_last_lines(self):
        script = "import sys\nfor i in range(30): print('line %d' % i)\nsys.exit(1)"
        record_test(self.change, "1.1", "fail", [PY, "-c", script], now=NOW)
        excerpt = [l for l in self.v.read_text(encoding="utf-8").split("\n") if l.startswith("  > ")]
        self.assertEqual(excerpt, ["  > line %d" % i for i in range(30 - EXCERPT_LINES, 30)])

    def test_timeout_records_nothing_and_kills_the_group(self):
        pid_file = self.root / "child.pid"
        script = ("import subprocess, sys, time\n"
                  "p = subprocess.Popen([sys.executable, '-c', 'import time; time.sleep(60)'])\n"
                  "open(%r, 'w').write(str(p.pid))\n"
                  "time.sleep(60)\n" % str(pid_file))
        recorded, message = record_test(self.change, "1.1", "fail", [PY, "-c", script], timeout=2, now=NOW)
        self.assertFalse(recorded)
        self.assertIn("timed out", message)
        self.assertEqual(self.runs(), [])
        pid = int(pid_file.read_text())
        deadline = time.time() + 5
        while time.time() < deadline:
            try:
                os.kill(pid, 0)
            except ProcessLookupError:
                break
            time.sleep(0.1)
        else:
            os.kill(pid, 9)
            self.fail("the child process outlived the timeout")

    def test_unknown_task_is_refused(self):
        with self.assertRaises(ValueError):
            record_test(self.change, "9.9", "fail", [PY, "-c", "pass"], now=NOW)
        with self.assertRaises(ValueError):
            record_test(self.change, "full", "fail", [PY, "-c", "pass"], now=NOW)
        self.v.unlink()
        with self.assertRaises(ValueError):
            record_test(self.change, "1.1", "fail", [PY, "-c", "pass"], now=NOW)


if __name__ == "__main__":
    unittest.main()
