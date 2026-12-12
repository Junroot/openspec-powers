# order-api Specification

## Purpose
Place and read orders over HTTP, summarize them, and export them as CSV for downstream reporting.

## Requirements

### Requirement: Place an order
The system SHALL create an order through `POST /orders` with an item id, a quantity and an optional customer zone, pricing it as the item's price in won times the quantity.

#### Scenario: Order is placed
- **WHEN** a client posts an order for an existing item with a positive quantity
- **THEN** the response contains the new order with `amountWon` equal to the item price times the quantity

#### Scenario: Item is missing
- **WHEN** a client posts an order for an unknown item
- **THEN** the response is 404

#### Scenario: Quantity is not positive
- **WHEN** a client posts an order with a quantity of zero or less
- **THEN** the response is 400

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
