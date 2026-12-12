# shipping-notices Specification

## Purpose
Record when an order ships and tell customers when to expect it, in their own time zone.

## Requirements

### Requirement: Register a shipping notice
The system SHALL store a shipping notice for an order through `POST /shipping/notices` with the order id, carrier and customer zone, stamping it with the current time.

#### Scenario: Notice is registered
- **WHEN** a client posts a notice for an order
- **THEN** the response shows the carrier, the shipping time and a delivery window

### Requirement: Show times in the customer's zone
The system SHALL show the shipping time and the delivery window formatted as `yyyy-MM-dd HH:mm` in the customer's zone, and in UTC when the zone is missing.

#### Scenario: Customer has a zone
- **WHEN** a client requests `GET /shipping/notices/{orderId}` for a notice with zone `Asia/Seoul`
- **THEN** `shippedAt` and the window are shown in Seoul time

#### Scenario: Notice is missing
- **WHEN** a client requests `GET /shipping/notices/{orderId}` for an order without a notice
- **THEN** the response is 404

### Requirement: Delivery window
The system SHALL give a delivery window of 1 to 3 days after shipping for the `EXPRESS` carrier and 3 to 5 days for any other carrier.

#### Scenario: Express carrier
- **WHEN** a notice has carrier `EXPRESS`
- **THEN** the window starts 1 day after shipping and ends 3 days after

### Requirement: Shipping reminder
The system SHALL send one reminder for each notice that is more than 3 days old, hourly.

#### Scenario: Notice is old enough
- **WHEN** the hourly run finds a notice shipped more than 3 days ago with no reminder
- **THEN** a reminder is logged and the notice is marked as reminded
