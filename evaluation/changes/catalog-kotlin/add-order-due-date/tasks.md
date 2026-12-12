# Tasks

## Global Constraints

- Kotlin 2.2 (JVM target 21) and Spring Boot 3.5 with Maven: follow the existing code style; add no new dependency.
- Existing `createdAt` behavior and existing CSV columns stay unchanged.

## 1. Due date in the API

- [ ] 1.1 Add the nullable `dueDate` to `OrderResponse` and fill it in `OrderResponse.from`; `OrderControllerTest` covers a zoned order and an order without a due time (implements: D1; pins: RF1, RF2)

## 2. Due date in the CSV

- [ ] 2.1 Append the `due_date` header and column in `OrderCsvExporter`; `OrderControllerTest` checks the header and a row (implements: D2; pins: RF1)
