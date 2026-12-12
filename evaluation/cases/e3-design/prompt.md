---
max_turns: 150
timeout_seconds: 1800
allowed_tools: [Read, Glob, Grep, Skill, Agent, TodoWrite]
---

The CSV export of orders is broken for our reporting team. In `GET /orders/export.csv` the `amount_won` column shows amounts like `1,234,000`, and the commas split the value across columns when the file is parsed, so every row shifts by one column. It should be plain digits, like `1234000`.

Use OpenSpec to make this fix with a change named `fix-csv-amount-format`, and stop before implementing.

You will not get answers to questions during this task: when something is open, choose the most reasonable option and record it in the change.
