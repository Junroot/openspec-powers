# order-api Specification

## Purpose
Expose orders over HTTP: a single order, its summary and a CSV export for downstream reporting.

## Requirements

### Requirement: Read an order
The system SHALL return an order by id through `GET /orders/{id}` with its item, quantity, amount in won and creation time formatted in the customer's zone.

#### Scenario: Order exists
- **WHEN** a client requests `GET /orders/{id}` for an existing order
- **THEN** the response is 200 with `id`, `itemId`, `quantity`, `amountWon` and `createdAt`

#### Scenario: Order is missing
- **WHEN** a client requests `GET /orders/{id}` for an unknown id
- **THEN** the response is 404

### Requirement: Order summary
The system SHALL return an order's total through `GET /orders/{id}/summary` as `id` and `total`, with the total grouped in thousands, for example `1,234,000`.

#### Scenario: Summary is requested
- **WHEN** a client requests `GET /orders/{id}/summary` for an order of 1234000 won
- **THEN** the response contains `total` equal to "1,234,000"

### Requirement: Export orders as CSV
The system SHALL export all orders through `GET /orders/export.csv` with the header `id,item_id,quantity,amount_won`.

#### Scenario: Export is requested
- **WHEN** a client requests `GET /orders/export.csv`
- **THEN** the first line is `id,item_id,quantity,amount_won` and each order follows on its own line
