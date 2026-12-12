## Why

The CSV export writes `amount_won` with thousands separators, such as `1,234,000`. The comma breaks column parsing in the downstream reporting tools that read the file, so those rows shift by one column.

## What Changes

- Write `amount_won` in `GET /orders/export.csv` as plain digits, for example `1234000`.
- Leave every other place that shows an amount unchanged.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `order-api`: the CSV export requirement states the amount format.

## Impact

`OrderCsvExporter`.
