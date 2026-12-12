## MODIFIED Requirements

### Requirement: Read an item
The system SHALL return an item by id through `GET /items/{id}` with its name, price in cents and last update time. Repeated reads of the same item SHALL be served from the `items` cache, and a read SHALL never return a value older than the last write to that item.

#### Scenario: Item exists
- **WHEN** a client requests `GET /items/{id}` for an existing item
- **THEN** the response is 200 with `id`, `name`, `priceCents` and `updatedAt`

#### Scenario: Item is missing
- **WHEN** a client requests `GET /items/{id}` for an unknown id
- **THEN** the response is 404

#### Scenario: Repeated read is served from the cache
- **WHEN** a client requests `GET /items/{id}` twice for an existing item with no write in between
- **THEN** the item is loaded from the database once

#### Scenario: Read after a write
- **WHEN** the item is changed and a client then requests `GET /items/{id}`
- **THEN** the response shows the changed values

#### Scenario: Read after a category discount change
- **WHEN** the discount of an item's category changes and a client then requests `GET /items/{id}`
- **THEN** the response shows the price after the new discount
