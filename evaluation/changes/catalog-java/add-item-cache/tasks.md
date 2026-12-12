# Tasks

## Global Constraints

- Java 21 and Spring Boot 3.5 with Maven: use Spring's cache annotations from `spring-context`; add no new dependency.
- Public signatures of `SupplierFeedListener#onFeed`, `SupplierFeedRecord`, `RepricingJob#run`, `BulkRepricer#applyMarkup` and `CategoryService#setDiscount` stay unchanged.
- Cache name is `items`, keyed by item id; the existing tests keep passing.

## 1. Cache reads

- [ ] 1.1 Add `@EnableCaching` to `CatalogApplication` and `@Cacheable(cacheNames = "items", key = "#id")` to `ItemService#get`; test `ItemCacheTest#repeatedReadHitsDatabaseOnce` (implements: D1)
- [ ] 1.2 Unknown id still returns 404 and is not cached; test `ItemCacheTest#missingItemIs404` (implements: D1; pins: RF1)

## 2. Evict on writes

- [ ] 2.1 Evict the item id after `ItemService#update` (used by `PUT /items/{id}`); test `ItemCacheTest#putEvictsCache` (implements: D2; pins: RF2)
- [ ] 2.2 Evict the item id after `SupplierFeedImporter#apply`, reached from `SupplierFeedListener#onFeed`; test `ItemCacheTest#supplierFeedEvictsCache` (implements: D2)
- [ ] 2.3 Evict all `items` entries after `BulkRepricer#applyMarkup`, which `RepricingJob#run` and `POST /admin/pricing/markup` both call; test `ItemCacheTest#repricingEvictsCache` (implements: D2)
- [ ] 2.4 Evict all `items` entries after `CategoryService#setDiscount` (used by `PUT /categories/{id}/discount`); test `ItemCacheTest#discountChangeEvictsCache` (implements: D2)
