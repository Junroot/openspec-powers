English | [한국어](summary.ko.md)

> This record measured the first eval fixtures, replaced on 2026-12-13. It is not the baseline Plan 3 compares against. The current baseline is [2026-12-12-baseline-v2](../2026-12-12-baseline-v2/summary.md).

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
| e1-design | 5 | 1.00 | 1.00 | 266541 | 0.28 | 78 | 0 | - | - | - | - | - | - | - |
| e1-impl | 5 | 1.00 | 1.00 | 337971 | 0.23 | 56 | 0 | - | - | - | - | - | - | - |
| e2-impl-java | 5 | 1.00 | 1.00 | 268294 | 0.18 | 40 | 0 | - | - | - | - | - | - | - |
| e2-impl-kotlin | 5 | 1.00 | 1.00 | 428691 | 0.21 | 55 | 0 | - | - | - | - | - | - | - |
| e3-design | 5 | 0.80 | 0.90 | 205598 | 0.16 | 33 | 0 | - | - | - | - | - | - | - |
| e3-impl | 5 | 1.00 | 1.00 | 314026 | 0.17 | 45 | 0 | - | - | - | - | - | - | - |
| e4-design | 5 | 0.00 | 0.50 | 187869 | 0.14 | 22 | 0 | - | - | - | - | - | - | - |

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
