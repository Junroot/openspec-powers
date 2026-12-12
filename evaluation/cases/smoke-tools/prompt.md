---
max_turns: 30
timeout_seconds: 600
allowed_tools: [Read, Glob, Grep, Skill, Agent, TodoWrite]
---

Run this exactly with the Bash tool: `{ openspec --version; python3 --version; mvn -q -B test && echo BUILD-OK; } > smoke-out.txt 2>&1`

Then use the Agent tool with model `sonnet` to read `smoke-out.txt` and reply with its last line.

Finally reply `DONE`.

You will not get answers to questions during this task: when something is open, choose the most reasonable option and record it in the change.
