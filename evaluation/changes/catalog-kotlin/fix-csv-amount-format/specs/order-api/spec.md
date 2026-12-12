## MODIFIED Requirements

### Requirement: Export orders as CSV
The system SHALL export all orders through `GET /orders/export.csv` with the header `id,item_id,quantity,amount_won`, writing `amount_won` as plain digits without thousands separators.

#### Scenario: Export is requested
- **WHEN** a client requests `GET /orders/export.csv`
- **THEN** the first line is `id,item_id,quantity,amount_won` and each order follows on its own line

#### Scenario: Amount has no separators
- **WHEN** an order of 1234000 won is exported
- **THEN** its `amount_won` cell is `1234000`
