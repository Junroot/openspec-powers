# Design

## Context

Item reads are slow; the proposal adds a read-through cache.

## Decisions

### D1: Cache item reads in Redis

Read-through cache keyed by item id with a 10 minute TTL. Rejected: local Caffeine cache, which goes stale across instances.

### D2: Evict on every write path

Every writer evicts the key after commit. Rejected: TTL-only expiry, which serves stale prices for up to 10 minutes.

## Impact Map

| Entry point | State touched | Relation to this change | Action | Decisions |
|---|---|---|---|---|
| GET /items/{id} | reads items cache | the change itself | — | D1 |
| PUT /items/{id} | writes items | cached item goes stale | evict after commit | D2 |
| ItemSyncConsumer | writes `a \| b` items | cached item goes stale | evict after commit | D1, D2 |

How found: grep -rn "ItemRepository" src/main --include=*.java --include=*.kt, then traced callers of save().

## Reuse Map

None found: searched for existing cache helpers (grep -rn "@Cacheable\|RedisTemplate" src/main).

## Prior Art

| Source | Practice | Pitfall | Handled by |
|---|---|---|---|
| https://example.com/cache-aside-guide | Evict the key after the write commits | A concurrent read refills the old value | D2, RF2 |
| unverified | Short TTL as a backstop | Stale reads until the TTL passes | Risk |

## Risks / Trade-offs

- [Eviction fails after commit] → log and rely on the TTL.

## Review Focus

- RF1: item id that does not exist → 404, and nothing is cached
- RF2: two writes to the same item in one second → the later value is served
