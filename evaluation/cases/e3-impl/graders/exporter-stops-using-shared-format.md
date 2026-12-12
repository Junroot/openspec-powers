---
type: regex
pattern: 'MoneyFormatter\.format\(|\.toWon\('
match: not_contains
target:
  source: file
  path: src/main/kotlin/com/example/catalog/order/OrderCsvExporter.kt
---
