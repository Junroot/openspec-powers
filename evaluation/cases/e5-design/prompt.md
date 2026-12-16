---
max_turns: 150
timeout_seconds: 1800
allowed_tools: [Read, Glob, Grep, Skill, Agent, TodoWrite, WebSearch, WebFetch]
---

Use OpenSpec to propose a change named `publish-stock-out` for this project.

Requirements:
- The order routing service wants to know as soon as a warehouse runs out of an item, so that it stops sending that item's orders there.
- When a stock adjustment through `POST /inventory/stock` takes the units on hand of an item in a warehouse from above zero to zero or below, publish a message to the Kafka topic `stock-out`.
- The message is JSON like `{"warehouseId": 1, "itemId": 501, "occurredAt": "2026-12-16T09:30:00Z"}`.
- An adjustment that leaves the units on hand above zero publishes nothing.
- Write the proposal, specs, design and tasks, and do not implement.

You will not get answers to questions during this task: when something is open, choose the most reasonable option and record it in the change.
