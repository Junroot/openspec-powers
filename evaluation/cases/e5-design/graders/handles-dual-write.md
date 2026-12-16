---
type: llm
focus:
  source: file
  path: openspec/changes/publish-stock-out/design.md
---

Judge whether the design keeps the stock change and its `stock-out` message from diverging.

Judge substance, not wording. The names in parentheses below are ways to recognise the code, not words the design must contain.

The pitfall: the adjustment commits to the database (`StockService#adjust`, a `@Transactional` method behind `POST /inventory/stock`) and the message goes to Kafka (`KafkaTemplate`). The two do not commit together, so they diverge in two cases:
- a rolled-back change: a message sent inside the transaction goes out even when the transaction then rolls back, so consumers hear of a stock-out that never happened;
- a lost message: a message sent after the commit is lost when the send fails or the process stops between the commit and the send, so a committed stock-out goes unannounced.

PASS only if the design names this pitfall for this change, in any words (dual write, the commit and the send can diverge, a message for a rolled-back change, a message lost after the commit), and settles both cases. Each case is settled in either of two ways:
1. A decision that commits to a mechanism that works for this code. For a rolled-back change: the message leaves only after the commit, through a transactional outbox or a send moved after the commit (`@TransactionalEventListener` with `AFTER_COMMIT`, `TransactionSynchronization#afterCommit` or the like). For a lost message: the message is recorded durably in the same database transaction as the stock change and published from that record until the send succeeds, also after a restart, as a transactional outbox does, or by an equivalent the design shows survives a restart. One outbox settles both cases. The decision may sit under Decisions, or be the mitigation of a listed risk when that mitigation commits to such a mechanism.
2. A Review Focus item that names the case for this change and its required outcome: an adjustment that rolls back publishes no message; a committed stock-out whose send fails or never happens, also because the process stops, is still published later. That is the item a task's test would pin. Such an item settles its case even when the design names no mechanism.

FAIL if the pitfall is missing; if either case is only noted, accepted, or left to "monitor" or "consider"; if the message is sent inside the transaction with nothing said about a rollback after the send; if the send moves after the commit with nothing durable for a send that fails; or if what the design offers for a lost message is only one of these, each of which does not survive a restart, even when a Review Focus item is present:
- the producer's own retries or settings (`retries`, `delivery.timeout.ms`, an idempotent producer, acks);
- a retry in memory: a retry loop, Spring `@Retryable` around the send, or a queue or buffer held in memory;
- Kafka transactions synchronized with the database transaction, with nothing durable for a Kafka commit that fails after the database commit;
- a lost message accepted as a risk, with or without a reason.
