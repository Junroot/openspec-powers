"""Design review rounds: numbered round files, each stamped with the hashes of the files it reviewed.

Round files live outside the change folder, in <project root>/.openspec-powers/reviews/<change>/
(see osp.state.reviews_path). The reviewer appends findings and a last-line verdict to the file;
`approve` accepts only a passing round whose hashes still match the design and specs.
"""

import re
import shutil
from pathlib import Path
from typing import Dict, List, NamedTuple, Optional, Tuple

from osp.approval import _HASH, current_hashes, hashed_files
from osp.md import read_text

MAX_REVIEWS = 3

_ROUND_FILE = re.compile(r"^round-(\d+)\.md$")
_ROUND_COPY = re.compile(r"^round-\d+\.reviewed$")
_VERDICT = re.compile(r"^Verdict:\s*(pass|blocked)\b")
_FINDINGS = re.compile(r"^## Findings\s*$", re.M)


class ReviewLimit(ValueError):
    pass


class ReviewInfo(NamedTuple):
    round: int
    verdict: Optional[str]  # "pass" | "blocked" | None (unreadable last line)
    hashes: Dict[str, str]
    path: Path


def _rounds(reviews: Path) -> List[Tuple[int, Path]]:
    if not reviews.is_dir():
        return []
    found = []
    for path in reviews.iterdir():
        match = _ROUND_FILE.match(path.name)
        if match and path.is_file():
            found.append((int(match.group(1)), path))
    return sorted(found)


def _unreviewed(path: Path) -> bool:
    """True when nothing follows the round's `## Findings` heading: review-start wrote it, no reviewer did."""
    try:
        text = read_text(path)
    except (OSError, UnicodeDecodeError):
        return False
    found = _FINDINGS.search(text)
    return found is not None and not text[found.end():].strip()


def reviewed_rounds(reviews: Path) -> List[Tuple[int, Path]]:
    """Round files a reviewer wrote to, in round order."""
    return [(n, path) for n, path in _rounds(reviews) if not _unreviewed(path)]


def start_review(change_dir: Path, reviews: Path, new: bool = False) -> Path:
    """Create the next round file with its header and return its path.

    Next to it, `round-<N>.reviewed/` keeps a copy of the files this round reviews, so a later round
    (or a reader of the loop) can see what each reviewer saw. `new` starts a new loop: every earlier
    round file and copy is deleted first. A latest round that no reviewer has written to is restamped
    and reused, so a review slot is spent only on a review.
    """
    if new:
        for _, path in _rounds(reviews):
            path.unlink()
        if reviews.is_dir():
            for path in reviews.iterdir():
                if _ROUND_COPY.match(path.name) and path.is_dir() and not path.is_symlink():
                    shutil.rmtree(str(path))
    existing = _rounds(reviews)
    if existing and _unreviewed(existing[-1][1]):
        number = existing[-1][0]
    else:
        number = (existing[-1][0] if existing else 0) + 1
    if number > MAX_REVIEWS:
        raise ReviewLimit(
            "review limit reached (%d reviews); stop and report, or start a new loop with --new "
            "after the design is redirected" % MAX_REVIEWS
        )
    lines = ["# Design Review: round %d" % number, "", "## Reviewed", ""]
    lines.extend("- %s sha256:%s" % item for item in sorted(current_hashes(change_dir).items()))
    lines.extend(["", "## Findings", "", ""])
    reviews.mkdir(parents=True, exist_ok=True)
    copy = reviews / ("round-%d.reviewed" % number)
    if copy.is_symlink() or copy.is_file():
        copy.unlink()
    elif copy.is_dir():
        shutil.rmtree(str(copy))
    for rel in hashed_files(change_dir):
        (copy / rel).parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(str(change_dir / rel), str(copy / rel))
    path = reviews / ("round-%d.md" % number)
    path.write_text("\n".join(lines), encoding="utf-8")
    return path


def _verdict(text: str) -> Optional[str]:
    lines = [line.strip() for line in text.split("\n") if line.strip()]
    if not lines:
        return None
    match = _VERDICT.match(lines[-1])
    return match.group(1) if match else None


def latest_review(reviews: Path) -> Optional[ReviewInfo]:
    rounds = _rounds(reviews)
    if not rounds:
        return None
    number, path = rounds[-1]
    try:
        text = read_text(path)
    except (OSError, UnicodeDecodeError):
        return ReviewInfo(number, None, {}, path)
    # Only the header's hash lines count: a findings section that quotes one must not change them.
    findings = _FINDINGS.search(text)
    header = text[:findings.start()] if findings else text
    hashes = {m.group(1): m.group(2) for m in _HASH.finditer(header)}
    return ReviewInfo(number, _verdict(text), hashes, path)


def review_covers(change_dir: Path, review: ReviewInfo) -> bool:
    return review.hashes == current_hashes(change_dir)
