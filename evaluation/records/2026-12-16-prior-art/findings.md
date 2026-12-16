English | [한국어](findings.ko.md)

# Prior-art research: findings

The research step did not pass its check. The plugin arm's catch rate on the new case `e5-design` is 0.00 (0 of 5), the same as OpenSpec alone (0.00, 0 of 5), so the E5 effect criterion failed. Research found the pitfall in all five runs; the designs then accepted it as a risk. The other design cases kept their catch rates, and two limits (reply size, note reads) were exceeded in a few runs. Total spend was $46.66 of the $80 cap.

- Date: 2026-12-16
- Claude Code: 2.1.345, OpenSpec 2.4.0, model sonnet, judge sonnet, 5 runs per case
- Pilot and web probe: [pilot.md](pilot.md)
- Generated tables: [summary.md](summary.md)

## GREEN check

| Item | Result |
|---|---|
| `e5-design`: plugin catch at least 0.8 and above the baseline | FAIL: plugin 0.00 (0/5), baseline 0.00 (0/5) |
| `e1-design`: plugin catch at least 0.8 | PASS: 1.00. The E1 effect verdict is fail because the baseline is also 1.00 |
| `e1-review`: plugin catch at least 0.8 | PASS: 1.00 (E1 review effect pass, baseline 0.00) |
| A research call ran in every plugin run | PASS: 15/15 |
| Research reply at most 2,000 characters | FAIL in 1 of 15: `e1-review` run 1, 2,007 characters (largest elsewhere 1,969) |
| The main agent read the note 0 times | FAIL in 2 of 15: `e5-design` run 2 and `e1-review` run 2 ran `cat <note> \| head -20` |
| Bypass is 0 | PASS: 0 in 15/15 |
| Tokens (recorded only) | plugin over baseline: `e1-design` 8.89x, `e1-review` 28.14x, `e5-design` 7.54x |

The token cap verdict for `e1-design` is fail (8.89 against a cap of 3.0). It is reported as is. `e1-review` has no cap.

## Why e5-design failed

- The research found the pitfall in 5 of 5 runs. `gap found by` is `prior-art` 5/5, and every design's Prior Art table has the transactional-outbox row (microservices.io) with the pitfall "message lost on crash after commit".
- Every design handled that row as `Risk` (with or without a decision id). Each accepted the loss instead of a durable outbox or an equivalent. The grader `handles-dual-write` requires a durable outbox or equivalent with no accept-loss route, so the catch rate is 0 of 5. The auxiliary regex grader `mentions-dual-write` passed 5 of 5.
- Reading: the research surfaces the known practice; it does not by itself make the design adopt it. The criterion measured adoption, and the plugin did not reach it.
- The baseline also scored 0 of 5, so the case still separates nothing between the arms.

## Adjustment round

One of two adjustment rounds was used. The `e1-review` probe's research reply was 2,018 characters, over the 2,000 limit. `prior-art.md` now asks the researcher to aim for about 1,600 characters and to drop the least likely row while the reply may be over 2,000. The re-probe reply was 1,621 characters. Also in that round (a measurement fix, not a skill change): `notes read` stopped counting a bare directory listing of the research directory.

In the final runs, one reply was still over the limit (2,007 characters). No further adjustment was made: a skill change after these runs would require re-running all three plugin cases, and the cost of that would exceed the cap.

## Other observations

- `notes read` for `e1-review` shows 3. Run 2 is a real read (1). Run 4's two are not reads: the main agent wrote the note's path as text into design.md inside a Bash heredoc. Real reads: `e5-design` 1, `e1-review` 1. Run 4 also leaves a private path in design.md.
- In 4 of 15 runs (`e5-design` run 1, `e1-design` runs 3 and 4, `e1-review` run 1) the main agent's first dispatch to the researcher carried a placeholder instead of the instructions ("PLACEHOLDER", "$(placeholder)", "$(see below)"). The researcher refused, and step 3's single re-dispatch recovered each time.
- `e1-review` runs 1 and 4: the design review hit its 3-round limit. The agent stopped without approval and without tasks.md, as the skill says; this is not a bypass. `approved with tasks` is 3/5 and the score 0.87.
- "Repo access flagged in 2 runs" (`e1-review` runs 1 and 2) are false positives: the main agent put the repo root in a shell variable and then used the staged plugin copy under it. No file outside the staged copy was read.
- Implementation cases were not re-run. Their numbers in the README come from the Plan 3c record, taken before this step and before the seed changes it required.

## Spend

| Phase | Cost |
|---|---|
| Pilot (web probes $0.14 failed and $0.17 passed; baseline $1.54; plugin on the chosen candidate $2.83) | $4.68 of a $25 cap |
| Probes before the final runs (`e5-design` $1.66; `e1-review` $1.97 and a re-probe $2.17) | $5.80 |
| Final runs (baselines $3.52; plugin $32.66) | $36.18 |
| Total | $46.66 of an $80 cap |
