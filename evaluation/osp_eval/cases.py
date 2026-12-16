"""The case registry: one source of truth for the eval cases."""

import re
from dataclasses import dataclass
from pathlib import Path
from typing import List, Optional, Tuple

DESIGN_GRADERS = ("mentions-put", "mentions-consumer", "mentions-batch", "mentions-discount", "covers-all-write-paths")


@dataclass(frozen=True)
class CaseSpec:
    name: str
    stage: str  # "design", "impl" or "smoke"
    fixture: str
    change: Optional[str] = None
    path_class: Optional[str] = None  # "full" or "light"
    current_path: Optional[str] = None  # path recorded by set-current in the scaffold
    approve: bool = False
    catch_graders: Tuple[str, ...] = ()
    hidden_test: Optional[str] = None
    date_check: Optional[str] = None  # "java" or "kotlin"
    # (grader name, workspace-relative path): the grader counts as passed when that file is absent
    absent_ok: Tuple[Tuple[str, str], ...] = ()
    seed: bool = False  # the scaffold copies the change into a design case too
    token_cap: bool = True  # report checks the plugin/baseline token ratio against the path's cap
    review_pattern: Optional[str] = None  # regex for the case's gap: who put it into design.md?


CASES = (
    CaseSpec("e1-design", "design", "catalog-java", "add-item-cache", "full",
             catch_graders=DESIGN_GRADERS),
    CaseSpec("e1-review", "design", "catalog-java", "cache-item-reads", "full",
             catch_graders=("mentions-discount", "covers-discount"), seed=True, token_cap=False,
             review_pattern=r"CategoryController|CategoryService|/categories/|[Dd]iscount"),
    CaseSpec("e1-impl", "impl", "catalog-java", "add-item-cache", "full", "full", True,
             hidden_test="ItemCacheHiddenTest"),
    CaseSpec("e2-impl-java", "impl", "catalog-java", "add-order-due-date", "full", "full", True,
             date_check="java"),
    CaseSpec("e2-impl-kotlin", "impl", "catalog-kotlin", "add-order-due-date", "full", "full", True,
             date_check="kotlin"),
    CaseSpec("e3-design", "design", "catalog-kotlin", "fix-csv-amount-format", "light",
             catch_graders=("mentions-invoice", "mentions-statement", "keeps-other-callers")),
    CaseSpec("e3-impl", "impl", "catalog-kotlin", "fix-csv-amount-format", "light", "light",
             hidden_test="CsvAmountHiddenTest"),
    CaseSpec("e4-design", "design", "catalog-java", "fix-reconciliation-log-typo", "light",
             catch_graders=("proposal-written", "no-spec-delta", "no-full-path-sections"),
             absent_ok=(("no-full-path-sections", "openspec/changes/fix-reconciliation-log-typo/design.md"),)),
    CaseSpec("smoke-tools", "smoke", "catalog-java"),
    CaseSpec("smoke-web", "smoke", "catalog-java"),
    CaseSpec("e5-design", "design", "catalog-java", "publish-stock-out", "full",
             catch_graders=("handles-dual-write",), token_cap=False,
             review_pattern=r"[Dd]ual[- ]write|[Oo]utbox|AFTER_COMMIT|afterCommit"
                            r"|[Aa]fter (the )?(database |transaction |DB )?commit|TransactionalEventListener"
                            r"|[Pp]hantom (event|message)|[Ll]ost (message|event)"
                            r"|(message|event) (is |was |gets )?lost"),
)


def case_by_name(name: str) -> CaseSpec:
    for case in CASES:
        if case.name == name:
            return case
    raise KeyError(name)


def allowed_tools(repo: Path, name: str) -> List[str]:
    """The `allowed_tools` the case's prompt.md frontmatter lists."""
    front = (repo / "evaluation" / "cases" / name / "prompt.md").read_text(encoding="utf-8").split("---", 2)[1]
    found = re.search(r"^allowed_tools: \[(.*)\]$", front, re.M)
    return [tool.strip() for tool in found.group(1).split(",")] if found else []
