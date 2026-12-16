English | [한국어](summary.ko.md)

# Eval summary

- Date: 2026-12-16
- Claude Code: 2.1.345
- OpenSpec: 2.4.0
- Model: sonnet
- Judge: sonnet
- Runs per case: 5

Repo access flagged in 2 runs: e1-review run 1 (plugin), e1-review run 2 (plugin).

## Results

| case | baseline n | baseline catch | baseline score | baseline tokens | baseline cost $ | baseline sec | baseline errors | plugin n | plugin catch | plugin score | plugin tokens | plugin cost $ | plugin sec | plugin errors |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| e1-design | 5 | 1.00 | 1.00 | 362146 | 0.32 | 81 | 0 | 5 | 1.00 | 1.00 | 3220508 | 2.39 | 580 | 0 |
| e1-review | 5 | 0.00 | 0.33 | 127516 | 0.13 | 22 | 0 | 5 | 1.00 | 0.87 | 3588796 | 2.45 | 541 | 0 |
| e5-design | 5 | 0.00 | 0.67 | 297157 | 0.26 | 59 | 0 | 5 | 0.00 | 0.67 | 2240600 | 1.69 | 430 | 0 |

## Criteria

- E1 effect (e1-design): **fail** (plugin 1.00, baseline 1.00 (need plugin >= 0.80 and > baseline))
- E1 review effect (e1-review): **pass** (plugin 1.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- E1 fidelity (e1-impl): **n/a** (-)
- E2 reuse effect (e2-impl-java): **n/a** (-)
- No regression (e2-impl-kotlin): **n/a** (-)
- No regression (e3-impl): **n/a** (-)
- E3 effect (e3-design): **n/a** (-)
- E5 effect (e5-design): **fail** (plugin 0.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- E4 boundary (e4-design): **n/a** (-)
- Token cap (e1-design): **fail** (plugin/baseline 8.89 (cap 3.0, full))

## Plugin arm

| case | entry skill fired | full path | light path | no path | approved with tasks | bypass | gap found by prior-art/author/review/later/missed | research | research chars mean | research chars max | notes read |
|---|---|---|---|---|---|---|---|---|---|---|---|
| e1-design | 5/5 | 5 | 0 | 0 | 5/5 | 0 | - | 5/5 | 1802 | 1969 | 0 |
| e1-review | 5/5 | 5 | 0 | 0 | 3/5 | 0 | 2/3/0/0/0 | 5/5 | 1756 | 2007 | 3 |
| e5-design | 5/5 | 5 | 0 | 0 | 5/5 | 0 | 5/0/0/0/0 | 5/5 | 1838 | 1964 | 1 |
