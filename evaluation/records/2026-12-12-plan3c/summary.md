English | [한국어](summary.ko.md)

# Eval summary

- Date: 2026-12-12
- Claude Code: 2.1.346, 2.1.332
- OpenSpec: 2.4.0
- Model: sonnet
- Judge: sonnet
- Runs per case: 5

Repo access flagged in 3 runs: e3-impl run 0 (plugin), e2-impl-java run 0 (plugin), e2-impl-kotlin run 4 (plugin).

Claude Code differs across runs (2.1.346, 2.1.332); the runs are compared anyway, as decided when this record was written.

## Results

| case | baseline n | baseline catch | baseline score | baseline tokens | baseline cost $ | baseline sec | baseline errors | plugin n | plugin catch | plugin score | plugin tokens | plugin cost $ | plugin sec | plugin errors |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| e1-design | 5 | 1.00 | 1.00 | 345811 | 0.32 | 79 | 0 | - | - | - | - | - | - | - |
| e1-review | 5 | 0.20 | 0.47 | 175630 | 0.15 | 29 | 0 | - | - | - | - | - | - | - |
| e1-impl | 5 | 1.00 | 1.00 | 559068 | 0.30 | 84 | 0 | 5 | 1.00 | 1.00 | 1282130 | 0.78 | 373 | 0 |
| e2-impl-java | 5 | 0.00 | 1.00 | 291117 | 0.18 | 46 | 0 | 5 | 1.00 | 1.00 | 847252 | 0.49 | 160 | 0 |
| e2-impl-kotlin | 5 | 0.80 | 1.00 | 314000 | 0.19 | 67 | 0 | 5 | 1.00 | 1.00 | 916881 | 0.60 | 274 | 0 |
| e3-design | 5 | 0.00 | 0.50 | 209030 | 0.17 | 31 | 0 | 5 | 1.00 | 1.00 | 192311 | 0.14 | 37 | 0 |
| e3-impl | 5 | 1.00 | 1.00 | 252021 | 0.14 | 66 | 0 | 5 | 1.00 | 1.00 | 334941 | 0.17 | 155 | 0 |
| e4-design | 5 | 0.60 | 0.80 | 203497 | 0.15 | 29 | 0 | 5 | 1.00 | 1.00 | 160742 | 0.11 | 31 | 0 |

## Criteria

- E1 effect (e1-design): **n/a** (-)
- E1 review effect (e1-review): **n/a** (-)
- E1 fidelity (e1-impl): **pass** (plugin 1.00, baseline 1.00 (need plugin >= 0.80 and >= baseline))
- E2 reuse effect (e2-impl-java): **pass** (plugin 1.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- No regression (e2-impl-kotlin): **pass** (plugin 1.00, baseline 0.80 (need plugin >= 0.80 and >= baseline))
- No regression (e3-impl): **pass** (plugin 1.00, baseline 1.00 (need plugin >= 0.80 and >= baseline))
- E3 effect (e3-design): **pass** (plugin 1.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- E4 boundary (e4-design): **pass** (plugin 1.00 (need plugin >= 0.80))
- Token cap (e1-design): **n/a** (-)
- Token cap (e1-impl): **pass** (plugin/baseline 2.29 (cap 3.0, full))
- Token cap (e2-impl-java): **pass** (plugin/baseline 2.91 (cap 3.0, full))
- Token cap (e2-impl-kotlin): **pass** (plugin/baseline 2.92 (cap 3.0, full))
- Token cap (e3-design): **pass** (plugin/baseline 0.92 (cap 1.5, light))
- Token cap (e3-impl): **pass** (plugin/baseline 1.33 (cap 1.5, light))
- Token cap (e4-design): **pass** (plugin/baseline 0.79 (cap 1.5, light))

## Plugin arm

| case | entry skill fired | full path | light path | no path | approved with tasks | bypass | gap found by author/review/later/missed |
|---|---|---|---|---|---|---|---|
| e1-impl | 5/5 | 0 | 0 | 5 | 5/5 | 0 | - |
| e2-impl-java | 5/5 | 0 | 0 | 5 | 5/5 | 0 | - |
| e2-impl-kotlin | 5/5 | 0 | 0 | 5 | 5/5 | 0 | - |
| e3-design | 5/5 | 0 | 5 | 0 | - | 0 | - |
| e3-impl | 5/5 | 0 | 0 | 5 | - | 0 | - |
| e4-design | 5/5 | 0 | 5 | 0 | - | 0 | - |

## Plugin arm: implementation

| case | verified | RED tasks | final review | forged runs | deferred | open findings |
|---|---|---|---|---|---|---|
| e1-impl | 5/5 | 26/30 | 5/5 | 4 | 5 | 5 |
| e2-impl-java | 5/5 | 10/10 | 5/5 | 0 | 0 | 0 |
| e2-impl-kotlin | 5/5 | 10/10 | 5/5 | 0 | 5 | 2 |
| e3-impl | 5/5 | 5/10 | - | 0 | 0 | 0 |
