#!/usr/bin/env python3
"""Entry point for the osp helper: python3 scripts/osp_cli.py <command> ..."""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from osp.cli import main  # noqa: E402

if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
