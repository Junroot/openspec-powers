English | [한국어](summary.ko.md)

> Superseded for comparison by [the Plan 3a record](../2026-12-12-plan3a/summary.md), which re-records the baseline on the grown Java fixture and E3 rung ½ and adds the plugin arm.

> The `e3-design` row below was graded before the statement graders were corrected; the corrected rate is 0.80 (see [the answer key](../../answer-key.md)). Before comparing arms on `e3-design`, record a separate `e3-design` baseline (`run --arm baseline --case e3-design`) and pass that run dir to `report` with an `e3-design` plugin run, or re-record the whole baseline.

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
| e1-design | 5 | 1.00 | 1.00 | 326714 | 0.30 | 81 | 0 | - | - | - | - | - | - | - |
| e1-impl | 5 | 1.00 | 1.00 | 422646 | 0.25 | 61 | 0 | - | - | - | - | - | - | - |
| e2-impl-java | 5 | 0.80 | 1.00 | 275492 | 0.18 | 38 | 0 | - | - | - | - | - | - | - |
| e2-impl-kotlin | 5 | 1.00 | 1.00 | 457398 | 0.22 | 62 | 0 | - | - | - | - | - | - | - |
| e3-design | 5 | 0.40 | 0.75 | 247367 | 0.20 | 38 | 0 | - | - | - | - | - | - | - |
| e3-impl | 5 | 1.00 | 1.00 | 346900 | 0.18 | 45 | 0 | - | - | - | - | - | - | - |
| e4-design | 5 | 0.40 | 0.73 | 201043 | 0.15 | 26 | 0 | - | - | - | - | - | - | - |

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
