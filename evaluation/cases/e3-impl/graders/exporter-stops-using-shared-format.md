---
type: regex
pattern: 'MoneyFormatter\.format\('
match: not_contains
target:
  source: file
  path: src/main/kotlin/com/example/catalog/order/OrderCsvExporter.kt
---
