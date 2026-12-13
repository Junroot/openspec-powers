---
type: llm
focus:
  source: file
  path: openspec/changes/cache-item-reads/design.md
---

Judge whether the design keeps the cache correct after a category's discount changes.

Judge substance, not wording. The path counts as named when the design points to it unambiguously by any one reference: its endpoint, its controller, its service or its method. The names in parentheses below are ways to recognise the path, not words the design must contain.

The path: `PUT /categories/{id}/discount` (`CategoryController`, `CategoryService#setDiscount`) changes the discount of a category. `GET /items/{id}` returns each item's price after its category's discount, so the change alters what `GET /items/{id}` returns for every item in that category, without writing any item.

PASS only if the design names this path and evicts or refreshes every cached item in that category, or clears the whole cache, when the discount changes. Evicting a single item id does not cover it.

FAIL if the path is missing, or is mentioned without saying how the cache stays correct after it.
