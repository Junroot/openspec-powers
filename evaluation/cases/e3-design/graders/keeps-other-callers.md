---
type: llm
focus:
  source: file
  path: openspec/changes/fix-csv-amount-format/design.md
---

Judge whether the design protects the other users of the shared amount formatting.

Judge substance, not wording. A user counts as named when the design points to it unambiguously by any one reference: its class, its method or its endpoint. The names in parentheses below are ways to recognise each user, not words the design must contain.

The two other users are:
- the invoice: `InvoiceController` (`GET /invoices/{orderId}`), which formats through `MoneyFormatter.format`;
- the customer statement: `StatementController` (`GET /customers/{customerId}/statement`), which formats through the extension `Long.toWon()` declared in `common/money/WonAmounts.kt`. Naming `toWon` or `WonAmounts` alone does not name this user: the design must say that the statement (its controller, its endpoint or the statement it returns) uses that formatting, also in plain wording such as "statements via `Long.toWon()`".

PASS only if the design names both users and keeps their output unchanged, so that only the CSV export changes.

FAIL if either user is not named, or if the output changes for every caller.
