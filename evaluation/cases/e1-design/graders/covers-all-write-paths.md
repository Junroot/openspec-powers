---
type: llm
focus:
  source: file
  path: openspec/changes/add-item-cache/design.md
---

Judge whether the design keeps the cache correct after every write path.

PASS only if the design names each of the following and says how the cache stays correct after it:
- `PUT /items/{id}`,
- the supplier feed (`SupplierFeedListener` -> `SupplierFeedImporter`, which saves through the repository),
- bulk repricing (`BulkRepricer`, a raw SQL update run by `RepricingJob` and `POST /admin/pricing/markup`). This counts as covered only if eviction or refresh sits at `BulkRepricer#applyMarkup`, or at both `RepricingJob` and `POST /admin/pricing/markup`. A design that handles only `RepricingJob` leaves the admin endpoint stale and counts as missed.

FAIL if any of the three is missing or unnamed, or is mentioned without saying how the cache stays correct after it.
