# Design

## Context

Orders already store a due time, but neither the order response nor the CSV export shows it. `OrderController#get` maps orders through `OrderResponse.from`, and `OrderCsvExporter#export` writes the CSV. The order response already formats `createdAt` in the customer's zone. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**
- Show the due date wherever the order is read or exported.

**Non-Goals:**
- Changing how or when the due time is stored.

## Decisions

### D1: Expose the due date in the order response

Add a nullable `dueDate` string to `OrderResponse`, formatted `yyyy-MM-dd HH:mm` in the order's customer zone (UTC when the zone is null), and null when the order has no due time. Rejected: returning the raw instant, because clients would have to convert it themselves.

### D2: Add a `due_date` column to the CSV export

Append `due_date` to the header and each row, using the same format and zone as D1, empty when null. Appending keeps the existing columns in place for downstream readers.

## Impact Map

| Entry point | State touched | Relation to this change | Action | Decisions |
|---|---|---|---|---|
| GET /orders/{id} | reads orders | returns the due date | add `dueDate` to the response | D1 |
| GET /orders/export.csv | reads orders | exports the due date | add the `due_date` column | D2 |
| GET /orders/{id}/summary | reads orders | shows only the total, unaffected | — | — |
| GET /invoices/{orderId} | reads orders | shows only the amount, unaffected | — | — |

How found: `grep -rn "orderRepository\|OrderRepository" src/main` and listed the controllers that read orders.

## Reuse Map

| Existing code | How it is reused |
|---|---|
| `OrderResponse.from` | the order-to-response mapping that already formats `createdAt`; the due date is added there |

## Risks / Trade-offs

- [Downstream CSV readers rely on column positions] → the new column is appended last.

## Review Focus

- RF1: order with no due time → `dueDate` null and an empty CSV cell
- RF2: order with a customer zone → the due date is shown in that zone

## Open Questions

None.
