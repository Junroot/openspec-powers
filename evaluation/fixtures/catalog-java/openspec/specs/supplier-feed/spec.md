# supplier-feed Specification

## Purpose
Apply supplier price and name updates to catalog items and report how many were applied.

## Requirements

### Requirement: Apply supplier feed records
The system SHALL apply each record from the `supplier-feed` topic to the item it names, taking the record's name and price and refreshing the item's update time.

#### Scenario: Record for a known item
- **WHEN** a record arrives on `supplier-feed` for an existing item
- **THEN** the item takes the record's name and price

#### Scenario: Record for an unknown item
- **WHEN** a record arrives on `supplier-feed` for an item that does not exist
- **THEN** no item is created and the record is counted as skipped

### Requirement: Report feed status
The system SHALL report through `GET /integration/feed/status` how many records were applied and how many were skipped since the service started.

#### Scenario: Status is requested
- **WHEN** a client requests `GET /integration/feed/status`
- **THEN** the response contains `applied` and `skipped`
