"""Problem records and the shared exit-code convention for checks."""

import sys
from typing import List, NamedTuple


class Problem(NamedTuple):
    code: str
    message: str


def emit(problems: List[Problem]) -> int:
    for p in problems:
        print("%s: %s" % (p.code, p.message), file=sys.stdout)
    return 1 if problems else 0
