# invoicing Specification

## Purpose
Give customers an invoice for an order with the amount written for people to read.

## Requirements

### Requirement: Show an invoice
The system SHALL return an invoice through `GET /invoices/{orderId}` with the order id and the order amount in won written with thousands separators.

#### Scenario: Order has a large amount
- **WHEN** a client requests the invoice of an order worth 1234000 won
- **THEN** the response contains `orderId` and `amount` equal to `1,234,000`

#### Scenario: Order is missing
- **WHEN** a client requests the invoice of an unknown order
- **THEN** the response is 404
