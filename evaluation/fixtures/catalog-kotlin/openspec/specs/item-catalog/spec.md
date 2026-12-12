# item-catalog Specification

## Purpose
Keep the items on sale with their price in won and optional category and supplier.

## Requirements

### Requirement: Create an item
The system SHALL create an item through `POST /items` with a name, a price in won and an optional category and supplier, and refuse a negative price.

#### Scenario: Item is created
- **WHEN** a client posts an item with a price of zero or more
- **THEN** the response contains the item with its generated `id`

#### Scenario: Price is negative
- **WHEN** a client posts an item with a negative price
- **THEN** the response is 400

### Requirement: Read an item
The system SHALL return an item by id through `GET /items/{id}`.

#### Scenario: Item is missing
- **WHEN** a client requests `GET /items/{id}` for an unknown id
- **THEN** the response is 404

### Requirement: List items of a category
The system SHALL list the items of a category through `GET /items?categoryId={id}`.

#### Scenario: Category has items
- **WHEN** a client requests the items of a category
- **THEN** only the items of that category are returned
