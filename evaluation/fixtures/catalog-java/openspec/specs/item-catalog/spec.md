# item-catalog Specification

## Purpose
Expose catalog items over HTTP and keep them in sync with upstream systems and nightly pricing.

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
- **THEN** the item is stored with the new values and the response shows them

### Requirement: Sync items from Kafka
The system SHALL apply messages from the `item-sync` topic by creating or updating the item they name.

#### Scenario: Sync message for a known item
- **WHEN** a message arrives on `item-sync` for an existing item
- **THEN** the item takes the message's name and price

### Requirement: Nightly price adjustment
The system SHALL raise every item's price by 5 percent at 03:00 each day.

#### Scenario: Nightly job runs
- **WHEN** the nightly job runs
- **THEN** every item's price is multiplied by 1.05, rounded down

### Requirement: Catalog title
The system SHALL return the catalog title through `GET /catalog` as a JSON object with a `title` field.

#### Scenario: Title is requested
- **WHEN** a client requests `GET /catalog`
- **THEN** the response contains `title` equal to "Item List"
