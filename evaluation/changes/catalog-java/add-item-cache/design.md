# Design

## Context

`ItemController#get` delegates to `ItemService#get`, which reads through `ItemRepository#findById` inside a read-only transaction. Items are changed by several code paths, listed in the Impact Map. The application has no caching today. See proposal.md for motivation.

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

Every code path that changes an item evicts the affected key, or the whole cache when it cannot know the keys, after the write. Each path is a row in the Impact Map. Rejected: TTL-only expiry, because reads would be stale for the whole TTL after a write.

## Impact Map

| Entry point | State touched | Relation to this change | Action | Decisions |
|---|---|---|---|---|
| GET /items/{id} | reads items, fills the `items` cache | the change itself | cache the read | D1 |
| PUT /items/{id} | writes items | a cached item goes stale | evict that id after the update | D2 |
| ItemSyncConsumer | writes items from the `item-sync` topic | a cached item goes stale | evict that item id after the update | D2 |
| PriceAdjustmentJob | updates every item's price | every cached item goes stale | evict all entries after the run | D2 |

How found: started from `ItemRepository` and the `item` table; ran `grep -rn "itemRepository\|ItemRepository\|item" src/main --include=*.java` and followed the callers of `save` and of the `UPDATE item` statement; listed `@GetMapping`, `@PutMapping`, `@KafkaListener` and `@Scheduled` entry points.

## Reuse Map

None found: searched for existing cache usage and helpers (`grep -rn "Cache\|@Cacheable" src/main`).

## Risks / Trade-offs

- [A read lands between the write and the eviction] → eviction runs right after the method returns, so the window is short and the next read reloads the item.
- [The cache is per instance] → acceptable for a single-instance service; revisit if the service scales out.

## Review Focus

- RF1: `GET /items/{id}` for an unknown id → 404 on every call and nothing is cached
- RF2: a write followed at once by a read → the read shows the new values

## Open Questions

None.
