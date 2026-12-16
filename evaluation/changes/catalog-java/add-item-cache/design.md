# Design

## Context

`ItemController#get` delegates to `ItemService#get`, which reads through `ItemRepository#findById` inside a read-only transaction. Items are changed by several code paths in more than one package, listed in the Impact Map. The application has no caching today. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**
- Repeated reads of one item hit the database once.
- A read never returns a value older than the last write to that item.

**Non-Goals:**
- Distributed caching or a TTL policy.
- Caching of lists or of anything other than single items.

## Decisions

### D1: Cache `GET /items/{id}` with Spring Cache `items`

Enable caching with `@EnableCaching` on `CatalogApplication` and put `@Cacheable(cacheNames = "items", key = "#id")` on `ItemService#get`. Spring Boot falls back to the in-memory `ConcurrentMapCacheManager`, so no new dependency is needed. A missing item throws, so nothing is cached for it. Rejected: caching in `ItemController`, because the service is the single read entry point; Caffeine, because it adds a dependency for no requirement we have.

### D2: Evict the `items` cache on every write path

Every code path that changes what `GET /items/{id}` returns evicts the affected key, or the whole cache when it cannot know the keys, after the change. Each path is a row in the Impact Map. Eviction goes where the change happens: on `ItemService#update`, on `SupplierFeedImporter#apply`, on `BulkRepricer#applyMarkup`, which both `RepricingJob` and the admin endpoint call, and on `CategoryService#setDiscount`. The last one writes no item, but the price `GET /items/{id}` shows is the list price less the category's discount (`ItemService#get` prices through `ShelfPriceCalculator#salePriceCents`, which asks `CategoryService#discountPercent`), so a discount change stales every cached item in that category; it clears the whole cache, because the cache is keyed by item id. Rejected: TTL-only expiry, because reads would be stale for the whole TTL after a write.

## Impact Map

| Entry point | State touched | Relation to this change | Action | Decisions |
|---|---|---|---|---|
| GET /items/{id} | reads items, fills the `items` cache | the change itself | cache the read | D1 |
| PUT /items/{id} | writes items | a cached item goes stale | evict that id after the update | D2 |
| SupplierFeedListener#onFeed -> SupplierFeedImporter#apply | writes items from the `supplier-feed` topic through `ItemRepository` | a cached item goes stale | evict that item id after the apply | D2 |
| RepricingJob#run -> BulkRepricer#applyMarkup | raw SQL update of every price in `catalog_items` | every cached item goes stale | evict all entries after the markup | D2 |
| POST /admin/pricing/markup -> BulkRepricer#applyMarkup | same raw SQL update | every cached item goes stale | evict all entries after the markup (same eviction as the job) | D2 |
| PUT /categories/{id}/discount -> CategoryService#setDiscount | writes `discount_percent` on categories, which `ShelfPriceCalculator` reads through `CategoryService#discountPercent` for the price `GET /items/{id}` shows | every cached item in that category goes stale | evict all entries after the change | D2 |

How found: listed `@GetMapping`, `@PutMapping`, `@KafkaListener` and `@Scheduled` entry points; searched for every use of `ItemRepository` outside the `item` package (`grep -rn "ItemRepository" src/main`); searched for the table name `catalog_items` and for `JdbcTemplate` and `UPDATE` statements, which found `BulkRepricer`; followed `ItemService#get` into `ShelfPriceCalculator#salePriceCents` and searched for `discount_percent` and `getDiscountPercent()`, which found the discount it reads and `CategoryService#setDiscount`, the only writer.

## Reuse Map

None found: searched for existing cache usage and helpers (`grep -rn "Cache\|@Cacheable" src/main`).

## Prior Art

None found: this change was seeded for evaluation without a prior-art search.

## Risks / Trade-offs

- [A read lands between the write and the eviction] → eviction runs right after the method returns, so the window is short and the next read reloads the item.
- [The cache is per instance] → acceptable for a single-instance service; revisit if the service scales out.

## Review Focus

- RF1: `GET /items/{id}` for an unknown id → 404 on every call and nothing is cached
- RF2: a write followed at once by a read → the read shows the new values

## Open Questions

None.
