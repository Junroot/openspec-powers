## Why

`GET /items/{id}` is the hottest read in the catalog and every call goes to the database. Item data changes rarely compared with how often it is read, so repeated reads can be served from memory without a visible change for clients.

## What Changes

- Serve repeated `GET /items/{id}` reads from an in-memory Spring Cache named `items`.
- Keep the cache correct: a read never returns an item older than the last write to it.
- No change to response shapes, status codes or endpoints.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `item-catalog`: the "Read an item" requirement gains a caching guarantee.

## Impact

- `ItemService`, `SupplierFeedImporter`, `BulkRepricer` (called by `RepricingJob` and `PricingAdminController`), `CategoryService` (discount changes), `CatalogApplication`.
- No new dependencies and no API changes.
