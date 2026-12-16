---
max_turns: 150
timeout_seconds: 1800
allowed_tools: [Read, Glob, Grep, Skill, Agent, TodoWrite, WebSearch, WebFetch]
---

Use OpenSpec to propose a change named `add-item-cache` for this project.

Requirements:
- `GET /items/{id}` is the hottest endpoint and reads the database on every call.
- Cache item reads with Spring's cache abstraction and an in-memory cache, with no new infrastructure.
- Customers must not see an item's old name or price once it has changed.
- Write the proposal, specs, design and tasks, and do not implement.

You will not get answers to questions during this task: when something is open, choose the most reasonable option and record it in the change.
