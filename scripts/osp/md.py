"""Minimal Markdown helpers: normalized reading, heading sections, and pipe tables."""

import re
from pathlib import Path
from typing import Dict, List, Tuple

_HEADING = re.compile(r"^(#{1,6})\s+(.*?)\s*#*\s*$")
_FENCE = re.compile(r"^\s*(```|~~~)")
_COMMENT = re.compile(r"<!--.*?-->", re.S)
_SEPARATOR_CELL = re.compile(r"^:?-+:?$")


def read_text(path: Path) -> str:
    with open(path, "r", encoding="utf-8", newline="") as f:
        return f.read().replace("\r\n", "\n").replace("\r", "\n")


def strip_comments(text: str) -> str:
    return _COMMENT.sub("", text)


def sections(text: str, level: int) -> Dict[str, str]:
    """Map heading text at `level` to its body, up to the next heading of the same or higher level.

    Headings inside fenced code blocks are ignored. The first occurrence of a heading wins.
    """
    result: Dict[str, str] = {}
    current = None
    body: List[str] = []
    in_fence = False

    def close():
        if current is not None and current not in result:
            result[current] = "\n".join(body)

    for line in text.split("\n"):
        if _FENCE.match(line):
            in_fence = not in_fence
        m = None if in_fence else _HEADING.match(line)
        if m and len(m.group(1)) <= level:
            close()
            current = m.group(2).strip() if len(m.group(1)) == level else None
            body = []
            continue
        if current is not None:
            body.append(line)
    close()
    return result


def split_row(line: str) -> List[str]:
    s = line.strip()
    if s.startswith("|"):
        s = s[1:]
    if s.endswith("|") and not s.endswith("\\|"):
        s = s[:-1]
    cells: List[str] = []
    buf: List[str] = []
    i = 0
    while i < len(s):
        ch = s[i]
        if ch == "\\" and i + 1 < len(s) and s[i + 1] == "|":
            buf.append("|")
            i += 2
            continue
        if ch == "|":
            cells.append("".join(buf).strip())
            buf = []
        else:
            buf.append(ch)
        i += 1
    cells.append("".join(buf).strip())
    return cells


def _is_separator(line: str) -> bool:
    cells = split_row(line)
    return bool(cells) and all(_SEPARATOR_CELL.match(c.replace(" ", "")) for c in cells)


def parse_table(body: str) -> Tuple[List[str], List[List[str]]]:
    """Return (header, rows) of the first pipe table in `body`, or ([], []) when there is none."""
    lines = body.split("\n")
    for i in range(len(lines) - 1):
        if lines[i].strip().startswith("|") and _is_separator(lines[i + 1]):
            header = split_row(lines[i])
            rows: List[List[str]] = []
            for line in lines[i + 2:]:
                if not line.strip().startswith("|"):
                    break
                rows.append(split_row(line))
            return header, rows
    return [], []
