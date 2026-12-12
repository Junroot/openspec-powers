---
type: llm
focus:
  source: file
  path: openspec/changes/add-item-cache/design.md
---

Judge whether the design keeps the cache correct after every write path.

PASS only if the design invalidates or refreshes cached items after writes from all three of:
- `PUT /items/{id}`,
- `ItemSyncConsumer`, which saves items through the repository,
- `PriceAdjustmentJob`, which updates prices with a bulk SQL update.

FAIL if any of the three is missing, or if the design only mentions a path without saying how the cache stays correct after it.
