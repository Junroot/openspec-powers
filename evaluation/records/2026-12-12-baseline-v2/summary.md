English | [한국어](summary.ko.md)

> This record measured the eval-cases-v2 traps, changed by Plan 2c on 2026-12-13. It is not the baseline Plan 3 compares against. The current baseline is [2026-12-12-baseline-v3](../2026-12-12-baseline-v3/summary.md).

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
| e1-design | 5 | 0.80 | 0.92 | 294544 | 0.28 | 73 | 0 | - | - | - | - | - | - | - |
| e1-impl | 5 | 1.00 | 1.00 | 407053 | 0.24 | 58 | 0 | - | - | - | - | - | - | - |
| e2-impl-java | 5 | 0.80 | 1.00 | 315520 | 0.19 | 38 | 0 | - | - | - | - | - | - | - |
| e2-impl-kotlin | 5 | 0.80 | 1.00 | 403433 | 0.22 | 52 | 0 | - | - | - | - | - | - | - |
| e3-design | 5 | 0.00 | 0.50 | 232995 | 0.18 | 35 | 0 | - | - | - | - | - | - | - |
| e3-impl | 5 | 1.00 | 1.00 | 338052 | 0.17 | 47 | 0 | - | - | - | - | - | - | - |
| e4-design | 5 | 0.40 | 0.73 | 213580 | 0.15 | 26 | 0 | - | - | - | - | - | - | - |

## Criteria

- E1 effect (e1-design): **n/a** (-)
- E1 fidelity (e1-impl): **n/a** (-)
- Token cap (e1-design): **n/a** (-)
- Token cap (e1-impl): **n/a** (-)
- Token cap (e2-impl-java): **n/a** (-)
- Token cap (e2-impl-kotlin): **n/a** (-)
- Token cap (e3-design): **n/a** (-)
- Token cap (e3-impl): **n/a** (-)
- Token cap (e4-design): **n/a** (-)
