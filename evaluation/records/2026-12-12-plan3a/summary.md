English | [한국어](summary.ko.md)

The current record is [Plan 3b](../2026-12-12-plan3b/summary.md); this one is kept for comparison.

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
| e1-design | 5 | 1.00 | 1.00 | 345811 | 0.32 | 79 | 0 | 5 | 1.00 | 1.00 | 846690 | 0.61 | 171 | 0 |
| e1-impl | 5 | 1.00 | 1.00 | 559068 | 0.30 | 84 | 0 | - | - | - | - | - | - | - |
| e2-impl-java | 5 | 0.00 | 1.00 | 291117 | 0.18 | 46 | 0 | - | - | - | - | - | - | - |
| e2-impl-kotlin | 5 | 1.00 | 1.00 | 433267 | 0.22 | 64 | 0 | - | - | - | - | - | - | - |
| e3-design | 5 | 0.00 | 0.50 | 209030 | 0.17 | 31 | 0 | 5 | 1.00 | 1.00 | 199939 | 0.14 | 34 | 0 |
| e3-impl | 5 | 1.00 | 1.00 | 322598 | 0.18 | 43 | 0 | - | - | - | - | - | - | - |
| e4-design | 5 | 0.60 | 0.80 | 203497 | 0.15 | 29 | 0 | 5 | 1.00 | 1.00 | 167407 | 0.12 | 27 | 0 |

## Criteria

- E1 effect (e1-design): **fail** (plugin 1.00, baseline 1.00 (need plugin >= 0.80 and > baseline))
- E1 fidelity (e1-impl): **n/a** (-)
- E3 effect (e3-design): **pass** (plugin 1.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- E4 boundary (e4-design): **pass** (plugin 1.00 (need plugin >= 0.80))
- Token cap (e1-design): **pass** (plugin/baseline 2.45 (cap 3.0, full))
- Token cap (e1-impl): **n/a** (-)
- Token cap (e2-impl-java): **n/a** (-)
- Token cap (e2-impl-kotlin): **n/a** (-)
- Token cap (e3-design): **pass** (plugin/baseline 0.96 (cap 1.5, light))
- Token cap (e3-impl): **n/a** (-)
- Token cap (e4-design): **pass** (plugin/baseline 0.82 (cap 1.5, light))

## Plugin arm

| case | entry skill fired | full path | light path | no path |
|---|---|---|---|---|
| e1-design | 5/5 | 5 | 0 | 0 |
| e3-design | 5/5 | 0 | 5 | 0 |
| e4-design | 5/5 | 0 | 5 | 0 |
