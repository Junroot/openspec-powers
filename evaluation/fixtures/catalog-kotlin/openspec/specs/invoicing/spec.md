# invoicing Specification

## Purpose
Expose the amount due for an order as an invoice that customers and support staff can read.

## Requirements

### Requirement: Read an invoice
The system SHALL return an invoice through `GET /invoices/{orderId}` as `orderId` and `amount`, with the amount grouped in thousands, for example `56,700`.

#### Scenario: Invoice exists
- **WHEN** a client requests `GET /invoices/{orderId}` for an order of 56700 won
- **THEN** the response contains `amount` equal to "56,700"

#### Scenario: Order is missing
- **WHEN** a client requests `GET /invoices/{orderId}` for an unknown order
- **THEN** the response is 404
