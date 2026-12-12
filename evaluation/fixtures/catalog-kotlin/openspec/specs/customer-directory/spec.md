# customer-directory Specification

## Purpose
Keep customer contact details and their preferred time zone, and link customers to their orders.

## Requirements

### Requirement: Create a customer
The system SHALL create a customer through `POST /customers` with a name, an email and an optional zone, and refuse an email that is already taken.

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

### Requirement: Link an order to a customer
The system SHALL link an existing order to an existing customer through `PUT /customers/{customerId}/orders/{orderId}`, keeping a single link when the call is repeated.

#### Scenario: Order is linked twice
- **WHEN** a client links the same order to the same customer twice
- **THEN** both calls succeed and only one link exists

#### Scenario: Order is missing
- **WHEN** a client links an unknown order
- **THEN** the response is 404
