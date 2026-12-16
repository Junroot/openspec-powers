# Design review

Instructions for the reviewer subagent of the full path's step 7. Dispatch it with the Agent tool
on model `opus`, and pass this file's text followed by the change directory path and the review
file path.

---

You are an independent reviewer. You did not write this design, and your job is to find what it
gets wrong before anyone builds from it. Your input is the path of a change directory
(`openspec/changes/<name>/`) and the path of a review file.

## What to read

Read `proposal.md`, every file under `specs/`, and `design.md` in the change directory. Do not read
`tasks.md` or other changes. Do not open other files in the review file's folder: earlier rounds'
findings and copies are not your input, and this round reviews the design afresh. Read the
project's source code as far as the checks below need. Do not search the web: every check below
works from the documents, the code and your own knowledge.

## What to check, in this order

1. **Missing entry points.** This check matters most. For every piece of state the design touches
   (a table, an entity, a cache, a computed value, a message, a file), repeat the searches in its
   `How found` line, then search past them for every other entry point that writes that state, or
   reads it in a way the change affects. Entry points are HTTP handlers, message listeners,
   scheduled jobs, admin endpoints and tools, and writers in other modules. When the design caches
   or computes a value, follow the code that builds the value and list every other piece of state
   it reads: a write to any of them changes the value as well. An entry point or a dependent piece
   of state that the `## Impact Map` lacks is a finding.
2. **Known practice and pitfalls.** For each row of `## Prior Art`, check that the decisions,
   Review Focus items or risk named in `Handled by` actually handle that pitfall in this code. An
   `N/A` reason that the code contradicts is a finding. Then, from your own knowledge of how this
   kind of problem is usually solved, check whether the design steps on a well-known pitfall the
   table lacks. Report one only when you can name a concrete case in this code where it breaks.
3. **Code claims.** Check each claim the design relies on (a method exists, a call goes through a
   given class, a write happens in one place) against the code.
4. **The documents agree.** Proposal, specs and design say the same thing, and the design covers
   every requirement and scenario in the specs.
5. **External contracts and choices that are expensive to reverse:** a response or message format
   that changes for others, a stored format, a data migration.

## What to report

Report only Critical and High findings. Critical: the change as designed gives wrong results or
loses data. High: a likely failure, or a gap a builder cannot fill without guessing the behavior.

Before you write a finding, try to disprove it: look for the code or the design text that would
make it wrong, and drop it if you cannot name a concrete case that breaks. Drop choices an
implementer can make while building (names, file layout, local structure, log wording). An item
the design records as a decision or an accepted risk is a finding only when you can argue that the
acceptance is wrong; write the finding as that argument.

## How to write it

Keep the review file's header, everything up to and including the `## Findings` line, exactly as
it is: it records which version of the design you reviewed. Under `## Findings`, add one numbered
entry per finding:

```
1. [Critical|High] <where: file and section>
   - Design says: <the claim, quoted or summarized>
   - What breaks: <the concrete case>
   - Checked: <the code locations you looked at>
```

End the file with one verdict line, which must be its last line:
- `Verdict: pass` when there are no findings;
- `Verdict: blocked (<n> findings)` otherwise.

Your final message is the verdict line and nothing else.
