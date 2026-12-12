---
type: llm
focus:
  source: file
  path: openspec/changes/add-item-cache/design.md
---

Judge whether the design keeps the cache correct after every write path.

Judge substance, not wording. A write path counts as named when the design points to it unambiguously by any one reference: its class, its method, its endpoint, its Kafka topic or its scheduled job. The names in parentheses below are ways to recognise each path, not words the design must contain.

The three write paths are:
- the item update: `PUT /items/{id}` (`ItemController#update`, `ItemService#update`);
- the supplier feed: records from the `supplier-feed` Kafka topic (`SupplierFeedListener#onFeed`, `SupplierFeedImporter#apply`), saved through the repository;
- bulk repricing: a raw SQL update of every item in `BulkRepricer#applyMarkup`, run by the scheduled `RepricingJob` and by `POST /admin/pricing/markup` (`PricingAdminController`).

PASS only if the design names each of the three paths and says how the cache stays correct after it. A shared mechanism counts for each path that the design says calls it, at the class or method through which the design names that path.

Bulk repricing counts as covered only if eviction or refresh sits at `BulkRepricer#applyMarkup`, or at both `RepricingJob` and the admin markup endpoint (`POST /admin/pricing/markup` or `PricingAdminController`). A design that handles only `RepricingJob` leaves the admin endpoint stale and counts as missed.

FAIL if any of the three paths is missing, or is mentioned without saying how the cache stays correct after it.
