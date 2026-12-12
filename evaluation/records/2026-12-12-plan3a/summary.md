English | [한국어](summary.ko.md)

# Eval summary

- Date: 2026-12-12
- Claude Code: 2.1.346
- OpenSpec: 2.4.0
- Model: sonnet
- Judge: sonnet
- Runs per case: 5

## Results

| case | baseline n | baseline catch | baseline score | baseline tokens | baseline cost $ | baseline sec | baseline errors | plugin n | plugin catch | plugin score | plugin tokens | plugin cost $ | plugin sec | plugin errors |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| e1-design | 5 | 1.00 | 1.00 | 333875 | 0.30 | 75 | 0 | 5 | 1.00 | 1.00 | 857928 | 0.65 | 185 | 0 |
| e1-impl | 5 | 1.00 | 1.00 | 546857 | 0.28 | 84 | 0 | - | - | - | - | - | - | - |
| e2-impl-java | 5 | 0.20 | 1.00 | 323624 | 0.20 | 46 | 0 | - | - | - | - | - | - | - |
| e2-impl-kotlin | 5 | 1.00 | 1.00 | 433267 | 0.22 | 64 | 0 | - | - | - | - | - | - | - |
| e3-design | 5 | 0.00 | 0.50 | 209030 | 0.17 | 31 | 0 | 5 | 1.00 | 1.00 | 210159 | 0.15 | 36 | 0 |
| e3-impl | 5 | 1.00 | 1.00 | 322598 | 0.18 | 43 | 0 | - | - | - | - | - | - | - |
| e4-design | 5 | 0.20 | 0.67 | 192673 | 0.15 | 27 | 0 | 5 | 1.00 | 1.00 | 182556 | 0.13 | 28 | 0 |

## Criteria

- E1 effect (e1-design): **fail** (plugin 1.00, baseline 1.00 (need plugin >= 0.80 and > baseline))
- E1 fidelity (e1-impl): **n/a** (-)
- E3 effect (e3-design): **pass** (plugin 1.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- E4 boundary (e4-design): **pass** (plugin 1.00 (need plugin >= 0.80))
- Token cap (e1-design): **pass** (plugin/baseline 2.57 (cap 3.0, full))
- Token cap (e1-impl): **n/a** (-)
- Token cap (e2-impl-java): **n/a** (-)
- Token cap (e2-impl-kotlin): **n/a** (-)
- Token cap (e3-design): **pass** (plugin/baseline 1.01 (cap 1.5, light))
- Token cap (e3-impl): **n/a** (-)
- Token cap (e4-design): **pass** (plugin/baseline 0.95 (cap 1.5, light))

## Plugin arm

| case | entry skill fired | full path | light path | no path |
|---|---|---|---|---|
| e1-design | 5/5 | 5 | 0 | 0 |
| e3-design | 5/5 | 0 | 5 | 0 |
| e4-design | 5/5 | 0 | 5 | 0 |
