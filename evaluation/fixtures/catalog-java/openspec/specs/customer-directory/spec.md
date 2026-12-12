# customer-directory Specification

## Purpose
Keep the customers who place orders, with the time zone used to show them dates.

## Requirements

### Requirement: Create a customer
The system SHALL create a customer through `POST /customers` with a name, email and zone, and refuse an email that is already taken.

#### Scenario: Customer is created
- **WHEN** a client posts a customer with a new email
- **THEN** the response contains the customer with its generated `id`

#### Scenario: Email is taken
- **WHEN** a client posts a customer whose email already exists
- **THEN** the response is 400

### Requirement: Read a customer
The system SHALL return a customer by id through `GET /customers/{id}`.

#### Scenario: Customer is missing
- **WHEN** a client requests `GET /customers/{id}` for an unknown id
- **THEN** the response is 404
