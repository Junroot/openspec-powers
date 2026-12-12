## Why

Support staff cannot see when an order is due without opening the database. The due time is already stored on each order, but the API and the CSV export do not expose it.

## What Changes

- Add `dueDate` to the `GET /orders/{id}` response, formatted `yyyy-MM-dd HH:mm` in the order's customer zone (UTC when the order has no zone).
- Add a `due_date` column to the CSV export, in the same format.
- An order without a due time has `dueDate` null and an empty `due_date` cell.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `order-api`: order reads and the CSV export gain the due date.

## Impact

Order read endpoint, order response type, CSV exporter.
