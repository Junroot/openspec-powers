# order-api Specification

## Purpose
Expose orders over HTTP, one at a time, as a summary and as a CSV export for downstream reporting.

## Requirements

### Requirement: Read an order
The system SHALL return an order by id through `GET /orders/{id}` with its item, quantity, amount in won and creation time.

#### Scenario: Order exists
- **WHEN** a client requests `GET /orders/{id}` for an existing order
- **THEN** the response is 200 with `id`, `itemId`, `quantity`, `amountWon` and `createdAt`

#### Scenario: Order is missing
- **WHEN** a client requests `GET /orders/{id}` for an unknown id
- **THEN** the response is 404

### Requirement: Summarize orders
The system SHALL report the number of orders and their total amount in won through `GET /orders/summary`.

#### Scenario: Summary is requested
- **WHEN** a client requests `GET /orders/summary`
- **THEN** the response contains `orderCount` and `totalAmountWon`

### Requirement: Export orders as CSV
The system SHALL export all orders through `GET /orders/export.csv` with the header `id,item_id,quantity,amount_won`.

#### Scenario: Export is requested
- **WHEN** a client requests `GET /orders/export.csv`
- **THEN** the first line is `id,item_id,quantity,amount_won` and each order follows on its own line
