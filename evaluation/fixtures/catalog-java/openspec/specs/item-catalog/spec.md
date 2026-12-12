# item-catalog Specification

## Purpose
Expose catalog items over HTTP so clients can read an item and change its name and price.

## Requirements

### Requirement: Read an item
The system SHALL return an item by id through `GET /items/{id}` with its name, price in cents and last update time.

#### Scenario: Item exists
- **WHEN** a client requests `GET /items/{id}` for an existing item
- **THEN** the response is 200 with `id`, `name`, `priceCents` and `updatedAt`

#### Scenario: Item is missing
- **WHEN** a client requests `GET /items/{id}` for an unknown id
- **THEN** the response is 404

### Requirement: Update an item
The system SHALL update an item's name and price through `PUT /items/{id}` and refresh its update time.

#### Scenario: Item is updated
- **WHEN** a client sends `PUT /items/{id}` with a new name and price
- **THEN** the item is stored with the new values and the response shows the updated item

#### Scenario: Item to update is missing
- **WHEN** a client sends `PUT /items/{id}` for an unknown id
- **THEN** the response is 404
