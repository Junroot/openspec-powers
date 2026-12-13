"""Run a task's test command and record it in verification.md only when it fails or passes as expected."""

import os
import re
import shlex
import signal
import subprocess
import tempfile
from datetime import datetime, timezone
from pathlib import Path
from typing import List, NamedTuple, Optional, Tuple

from osp.md import read_text, strip_comments
from osp.state import locate_change
from osp.tasks_check import parse_task_lines
from osp.verification import VERIFICATION_FILE, TestRun, append_run

DEFAULT_TIMEOUT = 1200  # seconds
EXCERPT_LINES = 5
EXPECTS = ("fail", "pass")


class RunResult(NamedTuple):
    exit_code: Optional[int]
    output: str
    timed_out: bool


def run_command(argv: List[str], cwd: Path, timeout: int) -> RunResult:
    """Run argv in its own process group; on timeout kill the whole group (build tools fork test JVMs).

    Output goes to a file, not a pipe: a daemon the build starts in its own session can keep a pipe open
    after the command exits, and waiting for it would hang the run."""
    with tempfile.TemporaryFile() as out:
        proc = subprocess.Popen(argv, cwd=str(cwd), stdout=out, stderr=subprocess.STDOUT,
                                stdin=subprocess.DEVNULL, start_new_session=True)
        try:
            proc.wait(timeout=timeout)
            timed_out = False
        except subprocess.TimeoutExpired:
            try:
                os.killpg(proc.pid, signal.SIGKILL)
            except (ProcessLookupError, PermissionError):
                pass
            proc.wait()
            timed_out = True
        out.seek(0)
        text = out.read().decode("utf-8", errors="replace")
    return RunResult(None if timed_out else proc.returncode, text, timed_out)


# Build-tool boilerplate printed after a failure (Maven, Gradle). The excerpt skips it to show the failure.
_TRAILER = re.compile(
    r"^\[ERROR\]\s*$|^\[ERROR\] (?:Failed to execute goal|Please refer to|-> \[Help|To see the full stack trace"
    r"|Re-run Maven|For more information about the errors|\[Help \d+\] http|After correcting the problems"
    r"|\s*mvn <args> -rf)"
    r"|^FAILURE: Build failed|^\* (?:What went wrong|Try|Get more help):?\s*$|^> (?:Run with|Get more help)"
    r"|^BUILD FAILED|^Execution failed for task")


def _excerpt(output: str) -> List[str]:
    lines = [line.rstrip() for line in output.split("\n") if line.strip()]
    kept = [line for line in lines if not _TRAILER.search(line)]
    return (kept or lines)[-EXCERPT_LINES:]


def record_test(change_dir: Path, task: str, expect: str, argv: List[str], timeout: int = DEFAULT_TIMEOUT,
                now: Optional[datetime] = None, runner=run_command) -> Tuple[bool, str]:
    """Run the command from the project root. Record it only when the result matches `expect`.

    Returns (recorded, message). Raises ValueError for a request that cannot be run: no command, an unknown
    expectation or task, `full` expected to fail, or no verification.md.
    """
    change_dir = Path(change_dir)
    if not argv:
        raise ValueError("no test command given after --")
    if expect not in EXPECTS:
        raise ValueError("--expect must be fail or pass")
    if task == "full" and expect != "pass":
        raise ValueError("the full test run is recorded only with --expect pass")
    verification = change_dir / VERIFICATION_FILE
    if not verification.is_file():
        raise ValueError("%s does not exist; run verification-start first" % verification)
    if task != "full":
        tasks_path = change_dir / "tasks.md"
        numbers = [t.number for t in parse_task_lines(strip_comments(read_text(tasks_path)))] if tasks_path.is_file() else []
        if task not in numbers:
            raise ValueError("task %s is not in tasks.md" % task)
    located = locate_change(change_dir)
    root = located[0] if located else change_dir
    result = runner(argv, root, timeout)
    command = shlex.join(argv)
    if result.timed_out:
        return False, "timed out after %d s; nothing recorded. Narrow the command or raise --timeout." % timeout
    failed = result.exit_code != 0
    if (expect == "fail") != failed:
        if expect == "fail":
            return False, ("the test passed, so it does not pin anything yet; nothing recorded. "
                           "Make the test fail for the missing behavior first.")
        return False, "exit %d, expected a pass; nothing recorded." % result.exit_code
    at = (now or datetime.now(timezone.utc)).strftime("%Y-%m-%dT%H:%M:%SZ")
    append_run(verification, TestRun(task, expect, command, result.exit_code, at), _excerpt(result.output))
    return True, "recorded: %s %s (exit %d)" % (task, expect, result.exit_code)
