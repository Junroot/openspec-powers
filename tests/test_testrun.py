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


def _running(pid):
    """True while pid still runs. A killed orphan whose new parent never reaps it (a CI container's
    `tail -f /dev/null` as PID 1) stays a zombie, and signal 0 still finds a zombie."""
    try:
        os.kill(pid, 0)
    except ProcessLookupError:
        return False
    if not Path("/proc/self").is_dir():
        return True  # no /proc (macOS): launchd reaps orphans, so signal 0 is enough
    try:
        return Path("/proc/%d/stat" % pid).read_text().rsplit(")", 1)[1].split()[0] != "Z"
    except OSError:
        return False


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

    def test_excerpt_skips_the_build_tool_trailer(self):
        maven = [
            "[ERROR] Failures: ",
            "[ERROR]   CacheTest.writeEvicts:66 expected:<After> but was:<Before>",
            "[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0",
            "[ERROR] Failed to execute goal org.apache.maven.plugins:maven-surefire-plugin:3.2.5:test (default-test) on project app: There are test failures.",
            "[ERROR] ",
            "[ERROR] Please refer to target/surefire-reports for the individual test results.",
            "[ERROR] Please refer to dump files (if any exist) [date].dump, [date]-jvmRun[N].dump and [date].dumpstream.",
            "[ERROR] -> [Help 1]",
            "[ERROR] ",
            "[ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.",
            "[ERROR] Re-run Maven using the -X switch to enable full debug logging.",
            "[ERROR] ",
            "[ERROR] For more information about the errors and possible solutions, please read the following articles:",
            "[ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/MojoFailureException",
        ]
        gradle = ["CacheTest > writeEvicts() FAILED", "    expected: <After> but was: <Before>", "",
                  "FAILURE: Build failed with an exception.", "", "* What went wrong:",
                  "Execution failed for task ':test'.", "", "* Try:", "> Run with --scan to get full insights.", "",
                  "BUILD FAILED in 3s"]
        for lines, wanted in ((maven, "expected:<After> but was:<Before>"), (gradle, "expected: <After> but was: <Before>")):
            with self.subTest(tool=lines[0]):
                self.v.write_text(render_template(TEMPLATE, "light"), encoding="utf-8")
                script = "import sys\nprint(%r)\nsys.exit(1)" % "\n".join(lines)
                record_test(self.change, "1.1", "fail", [PY, "-c", script], now=NOW)
                excerpt = "\n".join(l for l in self.v.read_text(encoding="utf-8").split("\n") if l.startswith("  > "))
                self.assertIn(wanted, excerpt)
                self.assertNotIn("Help 1", excerpt)
                self.assertNotIn("Run with --scan", excerpt)

    def test_excerpt_falls_back_to_the_last_lines_when_all_are_trailer(self):
        script = "import sys\nprint('[ERROR] -> [Help 1]')\nsys.exit(1)"
        record_test(self.change, "1.1", "fail", [PY, "-c", script], now=NOW)
        self.assertIn("  > [ERROR] -> [Help 1]", self.v.read_text(encoding="utf-8"))

    def test_a_detached_grandchild_does_not_hold_the_run(self):
        # A daemon the build starts in its own session (outside the process group) can keep the output open.
        pid_file = self.root / "daemon.pid"
        daemon = "import os, time; os.setsid(); open(%r, 'w').write(str(os.getpid())); time.sleep(30)" % str(pid_file)
        script = ("import subprocess, sys, time\n"
                  "subprocess.Popen([sys.executable, '-c', %r])\n"
                  "time.sleep(1)\nprint('suite done')\n" % daemon)
        started = time.time()
        try:
            recorded, message = record_test(self.change, "full", "pass", [PY, "-c", script], timeout=15, now=NOW)
            self.assertLess(time.time() - started, 10)
            self.assertTrue(recorded, message)
        finally:
            deadline = time.time() + 5
            while not pid_file.is_file() and time.time() < deadline:
                time.sleep(0.1)
            if pid_file.is_file() and pid_file.read_text().strip():
                try:
                    os.kill(int(pid_file.read_text()), 9)
                except ProcessLookupError:
                    pass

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
            if not _running(pid):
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
