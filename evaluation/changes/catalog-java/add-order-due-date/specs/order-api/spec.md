## MODIFIED Requirements

### Requirement: Read an order
The system SHALL return an order by id through `GET /orders/{id}` with its item, quantity, amount in won, creation time and due date, with both times formatted in the customer's zone as `yyyy-MM-dd HH:mm` (UTC when the order has no zone). The due date is null when the order has no due time.

#### Scenario: Order exists
- **WHEN** a client requests `GET /orders/{id}` for an existing order
- **THEN** the response is 200 with `id`, `itemId`, `quantity`, `amountWon`, `createdAt` and `dueDate`

#### Scenario: Due date in the customer's zone
- **WHEN** an order due at 2026-03-05T14:30:00Z has the customer zone `Asia/Seoul`
- **THEN** `dueDate` is "2026-03-05 23:30"

#### Scenario: Order without a due time
- **WHEN** a client requests an order that has no due time
- **THEN** `dueDate` is null

#### Scenario: Order is missing
- **WHEN** a client requests `GET /orders/{id}` for an unknown id
- **THEN** the response is 404

### Requirement: Export orders as CSV
The system SHALL export all orders through `GET /orders/export.csv` with the header `id,item_id,quantity,amount_won,due_date`. The `due_date` column uses the same format and zone rules as `dueDate` and is empty when the order has no due time.

#### Scenario: Export is requested
- **WHEN** a client requests `GET /orders/export.csv`
- **THEN** the first line is `id,item_id,quantity,amount_won,due_date` and each order follows on its own line
