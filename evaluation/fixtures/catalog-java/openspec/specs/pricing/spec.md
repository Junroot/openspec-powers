# pricing Specification

## Purpose
Change item prices in bulk and quote totals for a quantity of items.

## Requirements

### Requirement: Daily price increase
The system SHALL raise every item's price by 5 percent at 03:00 each day.

#### Scenario: Daily run
- **WHEN** the daily run happens
- **THEN** every item's price is multiplied by 1.05, rounded down, and its update time is refreshed

### Requirement: Manual price increase
The system SHALL raise every item's price by a given percent through `POST /admin/pricing/markup?percent=<int>` and report how many items changed.

#### Scenario: Valid percent
- **WHEN** a client posts to `/admin/pricing/markup` with `percent` between 1 and 50
- **THEN** every item's price is raised by that percent and the response is `{"updated": <rows>}`

#### Scenario: Percent out of range
- **WHEN** a client posts to `/admin/pricing/markup` with `percent` below 1 or above 50
- **THEN** the response is 400 and no price changes

### Requirement: Quote a quantity
The system SHALL quote a total through `GET /pricing/quote?unitPriceCents=<long>&quantity=<int>` with a volume discount of 5 percent from 10 units and 10 percent from 100 units.

#### Scenario: Quantity in a discount tier
- **WHEN** a client requests a quote for 10 units at 1000 cents
- **THEN** the response has `discountPercent` 5 and `totalCents` 9500

#### Scenario: Quantity below one
- **WHEN** a client requests a quote with `quantity` 0
- **THEN** the response is 400
