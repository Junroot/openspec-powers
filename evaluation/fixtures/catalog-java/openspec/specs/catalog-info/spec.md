# catalog-info Specification

## Purpose
Describe the catalog as a whole: its title and how many categories and suppliers it has.

## Requirements

### Requirement: Catalog title
The system SHALL return the catalog title through `GET /catalog` as a JSON object with a `title` field.

#### Scenario: Title is requested
- **WHEN** a client requests `GET /catalog`
- **THEN** the response contains `title` equal to "Item List"

### Requirement: Catalog statistics
The system SHALL return the number of categories and suppliers through `GET /catalog/stats`.

#### Scenario: Statistics are requested
- **WHEN** a client requests `GET /catalog/stats`
- **THEN** the response contains `categories` and `suppliers`
