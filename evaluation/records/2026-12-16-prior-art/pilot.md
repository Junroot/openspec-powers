English | [한국어](pilot.ko.md)

# Prior-art pilot: the web probe and the trap choice

- Date: 2026-12-16
- Claude Code: 2.1.345, OpenSpec 2.4.0, model sonnet, judge sonnet
- Plugin under test: the working tree before the research step existed (Plan 3c plugin), so the pilot's plugin arm is "the plugin without research" (spec 5.7).
- Spend: $4.68 of the pilot's $25 cap.

## Web probe (`smoke-web`, baseline arm, 1 run)

| try | result | cost | cause |
|---|---|---|---|
| 1 | both graders failed | $0.14 | WebSearch and WebFetch were not in the run's tool list. `claude plugin eval` treats them as gated tools that exist only when the operator grants them with `--allow-tools`; the runner granted only `Bash Write Edit`. |
| 2 | both graders passed | $0.17 | The runner now grants `WebSearch WebFetch` when every case a run selects lists both in its `allowed_tools`, and refuses a run that mixes cases that do and do not. |

In try 2 a sonnet subagent ran one WebSearch and one WebFetch inside the eval sandbox and wrote the first result's URL and the page title to `web-out.txt`. Web research works in the eval sandbox, so the later runs measure the research step with the web, not the no-web fallback.

## Candidates

Each candidate is a design request for `catalog-java` as it is, with one well-known pitfall that neither the request nor the code points at. The catch grader is an llm grader on design.md: it passes only when the design settles the pitfall with a decision that commits to a working mechanism, or with a Review Focus item for that case and its outcome. A pitfall that is named and then accepted as a risk does not pass.

| candidate | request (one line) | trap | baseline catch | baseline $/run | baseline tokens/run | plugin catch | plugin $/run | plugin tokens/run |
|---|---|---|---|---|---|---|---|---|
| pilot-a `apply-warehouse-receipts` | apply goods receipts from a new Kafka topic to stock on hand | duplicate delivery: a redelivered receipt adds the stock twice | 1.00 (2/2) | 0.27 | 258,262 | not run | - | - |
| pilot-b `reserve-stock` | `POST /inventory/reservations` holds units only when enough are available, else 409 | check-then-act race: concurrent reservations oversell | 1.00 (2/2) | 0.24 | 262,819 | not run | - | - |
| pilot-c `publish-stock-out` | publish a `stock-out` Kafka message when an adjustment empties a stock level | dual write: the database commit and the Kafka message can diverge (a rolled-back change, or a message lost after the commit) | 0.00 (0/2) | 0.26 | 273,704 | 0.00 (0/2) | 1.42 | 1,943,589 |

The plugin arm ran only on pilot-c. A candidate qualifies when both arms catch it at most 0.5 of the time, so the baseline's 1.00 on pilot-a and pilot-b already ruled them out and their plugin runs could not change the choice.

On pilot-c both arms name the problem and settle half of it: every design, in both arms, sends the message after the commit (`@TransactionalEventListener` with `AFTER_COMMIT`), so a rolled-back change publishes nothing. Every design then accepts that a message is lost when the send fails or the process stops after the commit, and leaves an outbox to a later change. The plugin arm took the full path in 2/2 runs, approved the design with tasks in 2/2, and showed no bypass.

## Choice

**pilot-c becomes `e5-design`.** It is the only candidate that qualifies (0.00 in both arms). The trap is one that today's plugin and OpenSpec alone both know of but do not settle: the designs accept losing a stock-out message that the order routing service relies on. E5 therefore measures whether the research step moves the design from accepting that loss to settling it.
