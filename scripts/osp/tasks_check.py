"""Check tasks.md against the openspec-powers artifact contract."""

import re
from pathlib import Path
from typing import List, NamedTuple, Optional

from osp.design_check import decision_ids, review_focus_ids
from osp.md import read_text, sections, strip_comments
from osp.report import Problem

_TASK = re.compile(r"^\s*[-*]\s+\[([^\]]*)\]\s+(\d+(?:\.\d+)*)?\s*(.*?)\s*$")
_ANNOTATION = re.compile(r"\(\s*implements:\s*([^;)]*?)\s*(?:;\s*pins:\s*([^)]*?)\s*)?\)\s*$", re.I)
_FENCE = re.compile(r"^\s*(```|~~~)")
_BULLET = re.compile(r"^\s*[-*]\s+(?!\[)\S")


class TaskLine(NamedTuple):
    number: str
    text: str
    done: bool
    implements: Optional[List[str]]
    pins: List[str]


def _ids(value: Optional[str]) -> List[str]:
    if not value:
        return []
    return [v.strip() for v in value.split(",") if v.strip()]


def parse_task_lines(text: str) -> List[TaskLine]:
    tasks: List[TaskLine] = []
    in_fence = False
    for line in text.split("\n"):
        if _FENCE.match(line):
            in_fence = not in_fence
            continue
        if in_fence:
            continue
        m = _TASK.match(line)
        if not m:
            continue
        body = m.group(3)
        implements: Optional[List[str]] = None
        pins: List[str] = []
        a = _ANNOTATION.search(body)
        if a:
            implements = [] if a.group(1).strip().lower() == "none" else _ids(a.group(1))
            pins = _ids(a.group(2))
            body = body[: a.start()].rstrip()
        tasks.append(TaskLine(m.group(2) or "", body, m.group(1).strip().lower() == "x", implements, pins))
    return tasks


def check_tasks(tasks_path: Path, design_path: Optional[Path]) -> List[Problem]:
    text = strip_comments(read_text(tasks_path))
    problems: List[Problem] = []

    constraints = sections(text, 2).get("Global Constraints")
    if constraints is None or not any(_BULLET.match(l) for l in constraints.split("\n")):
        problems.append(Problem(
            "missing-global-constraints",
            "tasks.md needs a '## Global Constraints' section with at least one '- ' bullet",
        ))

    if design_path is None:
        return problems

    design_text = read_text(design_path)
    decisions = decision_ids(design_text)
    focus = review_focus_ids(design_text)
    implemented = set()
    pinned = set()

    for task in parse_task_lines(text):
        label = task.number or task.text[:40]
        if task.implements is None:
            problems.append(Problem(
                "task-annotation",
                "task %s has no '(implements: D1)' or '(implements: none)' annotation" % label,
            ))
            continue
        for d in task.implements:
            if d not in decisions:
                problems.append(Problem("unknown-decision", "task %s implements %s, which design.md does not define" % (label, d)))
            implemented.add(d)
        for rf in task.pins:
            if rf not in focus:
                problems.append(Problem("unknown-review-focus", "task %s pins %s, which design.md does not define" % (label, rf)))
            pinned.add(rf)

    for d in decisions:
        if d not in implemented:
            problems.append(Problem("unimplemented-decision", "no task implements %s" % d))
    for rf in focus:
        if rf not in pinned:
            problems.append(Problem("unpinned-review-focus", "no task pins %s with a test" % rf))
    return problems
