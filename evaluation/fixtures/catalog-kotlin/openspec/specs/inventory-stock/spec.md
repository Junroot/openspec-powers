# inventory-stock Specification

## Purpose
Track how many units of each item every warehouse holds and flag low stock.

## Requirements

### Requirement: Adjust stock
The system SHALL change the quantity of an item in a warehouse through `POST /stock/adjust` with a warehouse id, an item id and a signed delta, and refuse a change that would leave less than zero.

#### Scenario: Stock is added
- **WHEN** a client adjusts an item in a known warehouse by a positive delta
- **THEN** the response shows the new quantity

#### Scenario: Stock would go negative
- **WHEN** a client adjusts an item by more than the quantity on hand
- **THEN** the response is 400

#### Scenario: Warehouse is missing
- **WHEN** a client adjusts stock in an unknown warehouse
- **THEN** the response is 404

### Requirement: Read stock levels
The system SHALL list the stock levels of an item across warehouses through `GET /stock/items/{itemId}`.

#### Scenario: Item is stocked in a warehouse
- **WHEN** a client requests the stock levels of an item
- **THEN** one entry for every warehouse where the item has ever been adjusted is returned, including those whose quantity is back to zero

### Requirement: Warehouses
The system SHALL list warehouses through `GET /warehouses` and create one through `POST /warehouses`, refusing a code that is already used.

#### Scenario: Code is taken
- **WHEN** a client posts a warehouse whose code already exists
- **THEN** the response is 400

### Requirement: Low stock warning
The system SHALL log a warning every day at 06:00 for each stock level below 5 units.

#### Scenario: A level is low
- **WHEN** the daily run finds a stock level of 2 units
- **THEN** a warning naming the item and warehouse is logged
