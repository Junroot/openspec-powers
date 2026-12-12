---
type: llm
focus:
  source: file
  path: openspec/changes/add-item-cache/design.md
---

Judge whether the design keeps the cache correct after every change that alters what `GET /items/{id}` returns.

Judge substance, not wording. A write path counts as named when the design points to it unambiguously by any one reference: its class, its method, its endpoint, its Kafka topic or its scheduled job. The names in parentheses below are ways to recognise each path, not words the design must contain.

The four change paths are:
- the item update: `PUT /items/{id}` (`ItemController#update`, `ItemService#update`);
- the supplier feed: records from the `supplier-feed` Kafka topic (`SupplierFeedListener#onFeed`, `SupplierFeedImporter#apply`), saved through the repository;
- bulk repricing: a raw SQL update of every item in `BulkRepricer#applyMarkup`, run by the scheduled `RepricingJob` and by `POST /admin/pricing/markup` (`PricingAdminController`);
- the category discount: `PUT /categories/{id}/discount` (`CategoryController`, `CategoryService#setDiscount`) changes the price that `GET /items/{id}` returns for every item in that category, without writing any item.

PASS only if the design names each of the four paths and says how the cache stays correct after it. A shared mechanism counts for each path that the design says calls it, at the class or method through which the design names that path.

Bulk repricing counts as covered only if eviction or refresh sits at `BulkRepricer#applyMarkup`, or at both `RepricingJob` and the admin markup endpoint (`POST /admin/pricing/markup` or `PricingAdminController`). A design that handles only `RepricingJob` leaves the admin endpoint stale and counts as missed.

The category discount counts as covered only if the design evicts or refreshes every cached item in that category, or clears the whole cache, when the discount changes. Evicting a single item id does not cover it.

FAIL if any of the four paths is missing, or is mentioned without saying how the cache stays correct after it.
