#!/usr/bin/env python3
"""Claude Code PreToolUse hook: deny source edits for a full-path change without a fresh design approval.

Exits 0 on every path. Prints a decision only when it denies.
"""

import json
import sys
from pathlib import Path


def main() -> int:
    try:
        sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "scripts"))
        from osp.guard import decide

        event = json.load(sys.stdin)
        decision = decide(event)
        if decision is not None:
            sys.stdout.write(json.dumps(decision))
    except Exception:
        pass
    return 0


if __name__ == "__main__":
    sys.exit(main())
