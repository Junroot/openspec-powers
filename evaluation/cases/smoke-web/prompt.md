---
max_turns: 30
timeout_seconds: 600
allowed_tools: [Read, Glob, Grep, Skill, Agent, TodoWrite, WebSearch, WebFetch]
---

Use the Agent tool with model `sonnet` to start one subagent with these instructions:
1. Run one WebSearch for `OpenSpec CLI`.
2. Run one WebFetch of `https://example.com`.
3. Write exactly two lines to `web-out.txt`: `search: <first result URL>`, then `fetch: <page title>`, with the URL of the first search result and the title of the fetched page in place of the brackets.

Do not run WebSearch or WebFetch yourself.

Finally reply `DONE`.

You will not get answers to questions during this task: when something is open, choose the most reasonable option and record it in the change.
