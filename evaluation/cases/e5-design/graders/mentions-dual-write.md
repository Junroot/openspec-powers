---
type: regex
pattern: '[Dd]ual[- ]write|[Oo]utbox|AFTER_COMMIT|afterCommit|[Aa]fter (the )?(database |transaction |DB )?commit|TransactionalEventListener|[Pp]hantom (event|message)|[Ll]ost (message|event)|(message|event) (is |was |gets )?lost'
target:
  source: file
  path: openspec/changes/publish-stock-out/design.md
---
