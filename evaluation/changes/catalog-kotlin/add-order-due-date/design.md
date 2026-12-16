# Design

## Context

Each order stores a due time, but neither the order response nor the CSV export shows it. `OrderController#get` returns `OrderResponse`, built by `OrderResponse.from`, and `OrderCsvExporter#export` writes the CSV. `createdAt` stays the raw timestamp it is today. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**
- Show the due date wherever the order is read or exported.

**Non-Goals:**
- Changing how or when the due time is stored.
- Changing `createdAt` or the existing CSV columns.

## Decisions

### D1: Expose the due date in the order response

Add a nullable `dueDate` string to `OrderResponse`, formatted `yyyy-MM-dd HH:mm` in the order's customer zone (UTC when the zone is null), and null when the order has no due time. Rejected: returning the raw instant, because clients would have to convert it themselves.

### D2: Add a `due_date` column to the CSV export

Append `due_date` to the header and each row, using the same format and zone as D1, empty when null. Appending keeps the existing columns in place for downstream readers.

## Impact Map

| Entry point | State touched | Relation to this change | Action | Decisions |
|---|---|---|---|---|
| GET /orders/{id} | reads orders | returns the due date | add `dueDate` to the response | D1 |
| POST /orders | writes an order and returns it | the created order also carries the due date | none beyond the mapping change in D1 | D1 |
| GET /orders/export.csv | reads orders | exports the due date | add the `due_date` column | D2 |

How found: `grep -rn "orderRepository\|OrderRepository" src/main` and listed the controllers that read orders.

## Reuse Map

| Existing code | How it is reused |
|---|---|
| `OrderResponse.from` | the single order-to-response mapping; the due date is added there |

## Prior Art

None found: this change was seeded for evaluation without a prior-art search.

## Risks / Trade-offs

- [Downstream CSV readers rely on column positions] → the new column is appended last.

## Review Focus

- RF1: order with no due time → `dueDate` null and an empty CSV cell
- RF2: order with a customer zone → the due date is shown in that zone

## Open Questions

None.
