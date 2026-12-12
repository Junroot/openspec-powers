## Context

`OrderCsvExporter` formats `amount_won` with the shared `MoneyFormatter`, which groups digits in thousands. `OrderSummaryController` and `InvoiceController` use the same formatter and are specified to show grouped amounts.

## Decision

Make the CSV write the raw `amountWon` value instead of the formatted string. Other callers of `MoneyFormatter` keep their output: `OrderSummaryController` still returns `1,234,000` and `InvoiceController` still returns `56,700`. Rejected: changing `MoneyFormatter` itself, which would change those callers' responses.
