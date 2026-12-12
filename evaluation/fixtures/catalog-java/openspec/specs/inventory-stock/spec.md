# inventory-stock Specification

## Purpose
Track how many units of each item every warehouse holds and keep those counts consistent.

## Requirements

### Requirement: Read availability
The system SHALL return the units on hand, reserved and available for an item, summed over all warehouses, through `GET /inventory/stock/{itemId}`.

#### Scenario: Item has stock
- **WHEN** a client requests `GET /inventory/stock/{itemId}` for an item held in two warehouses
- **THEN** `onHand` and `reserved` are the sums and `available` is their difference

### Requirement: Adjust stock
The system SHALL change the units on hand of an item in a warehouse through `POST /inventory/stock` with a signed `delta`.

#### Scenario: Stock is received
- **WHEN** a client posts a positive `delta` for a warehouse and item
- **THEN** the units on hand rise by `delta` and the response shows the new availability

### Requirement: List warehouses
The system SHALL list all warehouses through `GET /inventory/warehouses`.

#### Scenario: Warehouses are listed
- **WHEN** a client requests `GET /inventory/warehouses`
- **THEN** each warehouse is returned with `id`, `code` and `name`

### Requirement: Nightly stock reconciliation
The system SHALL at 02:30 each day set negative units on hand to zero and cap reserved units at the units on hand.

#### Scenario: Reserved units exceed stock
- **WHEN** the nightly run finds a stock level with more reserved than on hand
- **THEN** its reserved units are lowered to the units on hand
