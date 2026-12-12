"""Check a full-path design.md against the openspec-powers artifact contract."""

import re
from pathlib import Path
from typing import List

from osp.md import parse_table, read_text, sections, strip_comments
from osp.report import Problem

REQUIRED_SECTIONS = ("Decisions", "Impact Map", "Reuse Map", "Review Focus")
IMPACT_COLUMNS = ["entry point", "state touched", "relation to this change", "action", "decisions"]
REUSE_COLUMNS = ["existing code", "how it is reused"]
MAX_REVIEW_FOCUS = 5

_DECISION = re.compile(r"^###\s+D(\d+):\s*\S")
_RF_LINE = re.compile(r"^[-*]\s+RF(\d+):(.*)$")
_WORD = re.compile(r"\w")
_EMPTY_CELL = {"—", "-", "–", ""}
_ID = re.compile(r"^D\d+$")


def _has_line(body: str, prefix: str) -> bool:
    """True when some line starts with `prefix` and has words after it."""
    for line in body.split("\n"):
        text = line.strip().lstrip("*_")
        if text.startswith(prefix) and _WORD.search(text[len(prefix):]):
            return True
    return False


def _filled_rows(rows: List[List[str]]) -> List[List[str]]:
    """Rows whose first cell has text; placeholder rows left empty by the template are not rows."""
    return [row for row in rows if row and row[0].strip()]


def _decision_numbers(text: str) -> List[int]:
    body = sections(strip_comments(text), 2).get("Decisions", "")
    return [int(m.group(1)) for m in (_DECISION.match(l.strip()) for l in body.split("\n")) if m]


def _rf_entries(text: str) -> List[tuple]:
    body = sections(strip_comments(text), 2).get("Review Focus", "")
    return [(int(m.group(1)), m.group(2)) for m in (_RF_LINE.match(l.strip()) for l in body.split("\n")) if m]


def _rf_numbers(text: str) -> List[int]:
    return [n for n, _ in _rf_entries(text)]


def decision_ids(text: str) -> List[str]:
    return ["D%d" % n for n in _decision_numbers(text)]


def review_focus_ids(text: str) -> List[str]:
    return ["RF%d" % n for n in _rf_numbers(text)]


def _numbered_from_one(numbers: List[int]) -> bool:
    return numbers == list(range(1, len(numbers) + 1))


def check_design(design_path: Path) -> List[Problem]:
    text = strip_comments(read_text(design_path))
    secs = sections(text, 2)
    problems: List[Problem] = []

    for name in REQUIRED_SECTIONS:
        if name not in secs:
            problems.append(Problem("missing-section:%s" % name, "design.md has no '## %s' section" % name))

    known = set()
    if "Decisions" in secs:
        numbers = _decision_numbers(text)
        if not numbers:
            problems.append(Problem("no-decisions", "'## Decisions' has no '### D1: <title>' subsection"))
        elif not _numbered_from_one(numbers):
            problems.append(Problem(
                "decision-numbering",
                "decisions must be numbered D1..D%d in order without gaps or repeats; found %s"
                % (len(numbers), ", ".join("D%d" % n for n in numbers)),
            ))
        known = {"D%d" % n for n in numbers}

    if "Impact Map" in secs:
        problems.extend(_check_impact_map(secs["Impact Map"], known))

    if "Reuse Map" in secs:
        body = secs["Reuse Map"]
        header, rows = parse_table(body)
        has_table = [h.lower() for h in header] == REUSE_COLUMNS and len(_filled_rows(rows)) > 0
        if not has_table and not _has_line(body, "None found:"):
            problems.append(Problem(
                "reuse-map-empty",
                "'## Reuse Map' needs a '| Existing code | How it is reused |' table with rows, "
                "or a line starting 'None found:'",
            ))

    if "Review Focus" in secs:
        problems.extend(_check_review_focus(secs["Review Focus"], text))

    return problems


def _check_impact_map(body: str, known: set) -> List[Problem]:
    problems: List[Problem] = []
    header, rows = parse_table(body)
    rows = _filled_rows(rows)
    if not header:
        problems.append(Problem("impact-map-empty", "'## Impact Map' has no table"))
    elif [h.lower() for h in header] != IMPACT_COLUMNS:
        problems.append(Problem(
            "impact-map-columns",
            "Impact Map header must be 'Entry point | State touched | Relation to this change | Action | "
            "Decisions'; found '%s'" % " | ".join(header),
        ))
    elif not rows:
        problems.append(Problem("impact-map-empty", "Impact Map table has no rows with an Entry point"))
    else:
        for n, row in enumerate(rows, 1):
            if len(row) != len(IMPACT_COLUMNS):
                problems.append(Problem("impact-map-columns", "Impact Map row %d has %d cells, expected 5" % (n, len(row))))
                continue
            cell = row[4].strip()
            if cell in _EMPTY_CELL:
                continue
            for token in (t.strip() for t in cell.split(",")):
                if not _ID.match(token) or token not in known:
                    problems.append(Problem(
                        "impact-map-unknown-decision",
                        "Impact Map row %d ('%s') cites %s, which is not a decision under '## Decisions'"
                        % (n, row[0], token or "an empty id"),
                    ))
    if not _has_line(body, "How found:"):
        problems.append(Problem(
            "impact-map-how-found", "'## Impact Map' needs a line starting 'How found:' followed by the searches you ran",
        ))
    return problems


def _check_review_focus(body: str, text: str) -> List[Problem]:
    entries = _rf_entries(text)
    numbers = [n for n, _ in entries]
    if not numbers:
        if _has_line(body, "None:"):
            return []
        return [Problem(
            "review-focus-format",
            "'## Review Focus' needs '- RF1: ...' lines or a line starting 'None:' followed by what you checked",
        )]
    problems: List[Problem] = []
    for n, item in entries:
        if not _WORD.search(item):
            problems.append(Problem("review-focus-format", "RF%d has no text" % n))
    if not _numbered_from_one(numbers):
        problems.append(Problem(
            "review-focus-format",
            "Review Focus items must be numbered RF1..RF%d without gaps; found %s"
            % (len(numbers), ", ".join("RF%d" % n for n in numbers)),
        ))
    if len(numbers) > MAX_REVIEW_FOCUS:
        problems.append(Problem(
            "review-focus-too-many",
            "Review Focus has %d items; keep the %d most likely to bite" % (len(numbers), MAX_REVIEW_FOCUS),
        ))
    return problems
