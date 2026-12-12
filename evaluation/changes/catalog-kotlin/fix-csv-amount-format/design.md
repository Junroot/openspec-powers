## Context

`OrderCsvExporter` formats `amount_won` with the shared `MoneyFormatter`, which groups digits in thousands. `InvoiceController` and `StatementController` also show amounts through `MoneyFormatter` (`MoneyFormatter.format` and the extension `Long.toWon()`), and their specs require grouped amounts.

## Decision

Make the CSV write the raw `amountWon` value instead of the formatted string. Other users of the formatter keep their output: `InvoiceController` still returns `1,234,000` and `StatementController` still returns `1,234,000` for a line total. Rejected: changing `MoneyFormatter` itself, which would change those responses too.
