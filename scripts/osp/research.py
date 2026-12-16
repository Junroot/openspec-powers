"""The prior-art research note: a private file per change under .openspec-powers/research/ (see osp.state.research_path).

The research agent writes its findings there and ends the note with a `## Summary`; `approve` requires one.
"""

import hashlib
from pathlib import Path
from typing import Optional

from osp.md import parse_table, read_text, sections, strip_comments

SUMMARY_COLUMNS = ["source", "practice", "pitfall", "applies when"]
NONE_FOUND = "None found:"


def _hashed(change_dir: Path):
    files = []
    if (change_dir / "proposal.md").is_file():
        files.append("proposal.md")
    specs = change_dir / "specs"
    if specs.is_dir():
        files.extend(p.relative_to(change_dir).as_posix() for p in specs.rglob("*.md") if p.is_file())
    return sorted(files)


def start_research(change_dir: Path, note: Path, new: bool = False) -> bool:
    """Create the note with the hashes of the files it researched; False when it already exists (unless `new`)."""
    if new:
        try:
            note.unlink()
        except FileNotFoundError:
            pass
    elif note.exists():
        return False
    lines = ["# Prior Art Research: %s" % Path(change_dir).resolve().name, "", "## Researched", ""]
    for rel in _hashed(Path(change_dir)):
        lines.append("- %s sha256:%s" % (rel, hashlib.sha256((Path(change_dir) / rel).read_bytes()).hexdigest()))
    lines += ["", "## Notes", "", ""]
    note.parent.mkdir(parents=True, exist_ok=True)
    note.write_text("\n".join(lines), encoding="utf-8")
    return True


def research_summary(note: Path) -> Optional[str]:
    """The body of `## Summary` when it holds a table with a row that has a source, or a `None found:` line."""
    try:
        text = read_text(note)
    except (OSError, UnicodeDecodeError):
        return None
    body = sections(strip_comments(text), 2).get("Summary")
    if body is None:
        return None
    body = body.strip()
    header, rows = parse_table(body)
    if [h.strip().lower() for h in header] == SUMMARY_COLUMNS and any(r and r[0].strip() for r in rows):
        return body
    for line in body.split("\n"):
        if line.startswith(NONE_FOUND) and line[len(NONE_FOUND):].strip():
            return body
    return None
