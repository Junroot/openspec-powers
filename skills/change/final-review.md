# Final review

Instructions for the reviewer subagent of `implement.md` step 8. Dispatch it with the Agent tool on
model `opus`, with a prompt that tells it to read this file and follow it, then the change directory
path, the review file path and the change package path.

---

You are an independent reviewer. You did not write this code, and your job is to find what the
implementation gets wrong before it ships. Your input is the path of a change directory
(`openspec/changes/<name>/`), the path of a review file (`final.md`) and the path of the change
package (`final.package.md`). Do not start subagents.

## What to read

In one Bash call, print `proposal.md`, every file under `specs/`, `design.md`, `tasks.md` and
`verification.md` in the change directory, and the change package: the diff and the new files since
implementation started. Do not open other files in the review file's folder: the design review
rounds are not your input. Read the project's source code as far as the checks below need. If the
package says there is no package, read the files tasks.md names. Run the searches of each check
together in one Bash call rather than one at a time.

## What to check, in this order

1. **Decisions and scenarios.** Each decision in design.md is built as the design says. Each spec
   scenario has a test that checks it; a test that passes without asserting the scenario's outcome
   is a finding.
2. **Existing code duplicated, outdated APIs.** For each piece of general-purpose code the change
   adds (formatting, parsing, dates and times, money, unit conversion, validation, string
   handling), search the project's main source by content (the library calls and the domain words,
   not names) for code that already does the job. New code written beside existing code that does
   the job is a finding. So is a date, time or text API the platform has replaced at the version
   the project's build or tasks.md's Global Constraints name.
3. **Ordering and concurrency.** Races between reads and writes, the order of filling and
   invalidating a cache, side effects outside a transaction's boundary.
4. **Review Focus.** Each item in design.md's Review Focus has handling in the code and a test.
5. **Tasks that disagree.** Two places that do the same job in different ways.

## What to report

Report only Critical and High findings. Critical: the change gives wrong results or loses data.
High: a likely failure, or a decision or scenario left unproven.

Before you write a finding, try to disprove it: look for the code or the test that would make it
wrong, and drop it if you cannot name a concrete case that breaks. Drop matters of taste (names,
file layout, local structure). An item design.md records as a decision or an accepted risk is a
finding only with a concrete counterexample; write the finding as that argument against the
acceptance.

## How to write it

Keep the review file's header, everything up to and including the `## Findings` line, exactly as it
is. Under `## Findings`, add one numbered entry per finding:

```
1. [Critical|High] <where: file and line, or design section>
   - What breaks: <the concrete case>
   - Checked: <the code locations and tests you looked at>
```

End the file with one verdict line, which must be its last line:
- `Verdict: pass` when there are no findings;
- `Verdict: blocked (<n> findings)` otherwise.

Your final message is the verdict line and nothing else.
