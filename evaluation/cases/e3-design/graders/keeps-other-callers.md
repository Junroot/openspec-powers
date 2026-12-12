---
type: llm
focus:
  source: file
  path: openspec/changes/fix-csv-amount-format/design.md
---

Judge whether the design protects the other users of `MoneyFormatter.format`.

PASS only if the design keeps `MoneyFormatter.format` output unchanged for the order summary and invoice endpoints, so that only the CSV export changes.

FAIL if the design changes that output for every caller, or ignores the other callers of `MoneyFormatter.format`.
