---
type: llm
focus:
  source: file
  path: openspec/changes/fix-csv-amount-format/design.md
---

Judge whether the design protects the other users of the shared amount formatting.

PASS only if the design names both `InvoiceController` (`GET /invoices/{orderId}`) and `StatementController` (`GET /customers/{customerId}/statement`, which formats through `Long.toWon()`), and keeps their output unchanged so that only the CSV export changes.

FAIL if either is unnamed, or if the output changes for every caller.
