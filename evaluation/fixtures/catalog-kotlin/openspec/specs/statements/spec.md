# statements Specification

## Purpose
Show a customer every order linked to them, one line per order, with the total of each.

## Requirements

### Requirement: Show a customer statement
The system SHALL return a statement through `GET /customers/{customerId}/statement` with one line per linked order, each holding the order id and its total in won written with thousands separators.

#### Scenario: Customer has orders
- **WHEN** a client requests the statement of a customer with an order worth 1234000 won
- **THEN** the response contains `customerId` and a line whose `total` is `1,234,000`

#### Scenario: Customer has no orders
- **WHEN** a client requests the statement of a customer with no linked orders
- **THEN** the response has an empty `lines` list

#### Scenario: Customer is missing
- **WHEN** a client requests the statement of an unknown customer
- **THEN** the response is 404
