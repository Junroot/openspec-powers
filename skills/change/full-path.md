# Full path

Eight steps. Each one says what to produce and where. `<name>` is the change name and `<change dir>`
is `openspec/changes/<name>`. `<plugin root>` and the helper are found as `SKILL.md` describes.

## 1. Interview

Read before you ask: the request, the specs in `openspec/specs/` (`openspec list --specs`), and the
code the request points at. Find that code by searching its content
(`grep -rln '<type, table or path>' src`) and read the files the hits name; a listing of every
file in a large project fills the context and does not show who uses what. Then ask only what the
request, the specs and the code do not answer, one question at a time, and wait for each answer.

If the request says no answers will come, skip the questions: choose the most reasonable option for
each and keep a list; each one becomes a decision in step 4.

## 2. Create the change, the proposal and the specs

1. Run `openspec new change <name>`, then
   `python3 "<plugin root>/scripts/osp_cli.py" set-current <name> --path full`. From then on the plugin's
   hook refuses tasks.md and source edits until step 7 approves the design; design.md, the proposal
   and the specs stay editable.
2. Run `openspec instructions proposal --change <name>` and write `<change dir>/proposal.md` the way
   it says.
3. Run `openspec instructions specs --change <name>` and write the delta specs it asks for under
   `<change dir>/specs/<capability>/spec.md`. Write each requirement with at least one scenario.

## 3. Research prior art

A research subagent finds how experienced engineers solve the problem this change solves, and the
pitfalls they hit. Only its short table comes back to you; its full note stays in a private file.
When this step is done, go on to step 4, or go back to step 5 or step 7 if one of them sent you here.

1. Run `python3 "<plugin root>/scripts/osp_cli.py" research-start <change dir>`. It prints the
   note's path. When it also prints `exists`, the research was done before: run
   `python3 "<plugin root>/scripts/osp_cli.py" research-summary <change dir>`. If it prints the
   table or a `None found:` line, that is the research table and this step is done. If it reports
   no summary, run `research-start` again with `--new` and go on with item 2.
2. Dispatch a fresh subagent with the Agent tool, `subagent_type`
   `openspec-powers:prior-art-researcher` (the plugin's research agent, on `opus`). Its prompt is
   the text of `prior-art.md` (in this skill's directory), followed by the change directory path
   and the note path, and nothing else: no summary of this conversation and no view of yours. If
   that agent type is not available, dispatch a `general-purpose` subagent on model `opus` with
   the same prompt.
3. Its reply is the research table, or a `None found:` line. Do not open the note: it holds page
   text this conversation does not need. After every reply, confirm that the note has its summary
   with `python3 "<plugin root>/scripts/osp_cli.py" research-summary <change dir> > /dev/null`. If
   it reports no summary, the research failed, whatever the reply says: dispatch the subagent once
   more and check again; if it fails again, report that the research did not finish and stop:
   `approve` needs the summary. If the check passes but the reply is neither a table nor a
   `None found:` line, run `research-summary` without `> /dev/null` and use what it prints.
4. When a row shows a case the specs should cover and no scenario does, add the scenario to the
   specs now; they are still editable.
5. If the user later changes what the change solves, run `research-start` with `--new` and do this
   step again. Editing the specs because of the research is not such a change.

## 4. Write design.md

Write `<change dir>/design.md` from `<plugin root>/templates/design.md`, following the design.md
part of `<plugin root>/templates/authoring-guide.md`. Keep the template's headings exactly.

Build the Impact Map in this order:

1. **List the state.** Every table, entity, cache, message, file or external system the change
   writes, or whose meaning it changes. Then add **dependent state**: when the change caches or
   computes a value, list every other piece of state that value is built from, because a write to
   any of them makes the cached value wrong. For a cache of a record, that means the record's own
   table and every table or setting its returned fields are computed from (rates, rules, parent
   records, settings).
2. **Find every writer and reader, starting from the state.** For each piece of state, start from
   the code that owns it and search outward:
   - the repository or DAO interface: search for every use of it, and for calls of its save,
     update and delete methods;
   - the entity's mutating methods (setters, `change...`, `update...`, `apply...`): search for
     every call;
   - the table name as a string (`"<table name>"`, `UPDATE <table name>`, `INSERT INTO <table name>`,
     `DELETE FROM <table name>`): raw SQL and JDBC writers do not go through the repository;
   - the cache name, the event or topic name, the file path.
   Follow each hit to its callers until you reach an entry point: an HTTP endpoint, a message
   listener, a scheduled or batch job, an admin endpoint or script. Search `.java` and `.kt`
   sources alike. A search that returns many hits is a list to sort, not a reason to stop: mark
   each hit as a read or a write and keep the writes.
3. **Write one row per entry point**, using the template's table header: what state it touches,
   how it relates to this change (for a cache: does it make an entry stale?), what this change
   must do about it, and the decisions that do it.
4. **Write `How found:`** after the table: the searches and call traces you ran, so a reviewer can
   repeat them.

Build `## Prior Art` from step 3's research table: one row for each of its rows, with the same
Source, Practice and Pitfall. For each row, check its `Applies when` against the code, then write
`Handled by` where the table had `Applies when`: the decisions (`D<n>`), Review Focus items
(`RF<n>`) or `Risk` that handle the pitfall, or `N/A: <reason>` when the condition does not hold
here, naming the code that shows it. A practice the design adopts is cited, with its source, by
the decision that adopts it; one it rejects goes under that decision's rejected alternatives. When
step 3 returned a `None found:` line, write that line in the section instead of the table.

Every choice you made for an unanswered question is a decision (`### D<n>`) with its reason.

## 5. Check the format

Write design.md and run `python3 "<plugin root>/scripts/osp_cli.py" check-design <change dir>` in
the same Bash command. Fix every problem it reports and run it again until it passes. Make fixes
with the Edit tool or a short script: `sed -i` takes different arguments on macOS and Linux.
When it reports `missing-section:Prior Art`, the design was written before the research step: do
step 3, add the section as step 4 says, and run `check-design` again.

## 6. Check for missing information

Dispatch a fresh subagent with the Agent tool on model `sonnet`. Give it the text of
`builder-check.md` (in this skill's directory) and the path `<change dir>`. It reads only the
change's documents and lists the places a builder would have to guess.

Sort each item it returns, then apply all of them in one round of edits to the sections they
name. You wrote these documents, so they are already in your context; edit them without reading
them again.
- **Answered already** by the documents or the code: write the answer into the document where the
  builder looked for it.
- **Minor**, a choice a sensible builder could make without changing the outcome: make it and
  record it in design.md as a decision or a line in the relevant section.
- **Only the user can answer**, and the answer changes what gets built: ask the user. If no
  answers will come, choose the most reasonable option and record it as a decision.

## 7. Design review

A fresh reviewer checks the design against the code, and you fix what it finds. The helper allows
three reviews in one loop.

1. Run `python3 "<plugin root>/scripts/osp_cli.py" review-start <change dir> --new` for the first review
   of the loop, and the same command without `--new` for each later one. It prints the review
   file's path and records in the file which version of design.md and the specs it covers.
2. Dispatch a fresh subagent with the Agent tool on model `opus`. Its prompt is the text of
   `design-review.md` (in this skill's directory), followed by the change directory path and the
   review file path, and nothing else: no summary of this conversation, no earlier findings, no
   view of yours.
3. Read the review file's last line. On `Verdict: pass`, run
   `python3 "<plugin root>/scripts/osp_cli.py" approve <change dir>`. If it says
   `no prior-art research summary`, do step 3, bring `## Prior Art` in line with its table as
   step 4 says, and run `approve` again; if it says that again, report that the research did not
   finish and stop. If it refuses for another reason, do what its message says.
4. On `Verdict: blocked`, check each finding against the code before acting on it.
   - Right: fix design.md, and the specs where they are affected, with the Edit tool.
   - Wrong: write the rebuttal into design.md as a decision or an accepted risk, with the evidence
     (the code location and what it shows). The next reviewer is fresh and reads only the
     documents, so a rebuttal that is not written down comes back.
   - Only the user can settle it (two or more directions, accepting a risk, widening the scope):
     ask. If no answers will come, choose the most reasonable option and record it as a decision
     with its reason.
5. A finding you already fixed or rebutted that comes back (compare with the earlier review files
   in the same folder): do not fix or rebut it again. Show the user the reviewer's argument and ask
   how to go on. If no answers will come, stop as in item 7.
6. Run `check-design` again until it passes, then go back to item 1 for the next round.
7. When `review-start` says the review limit is reached, stop. Report the open findings, say that
   the design is not approved and that `python3 "<plugin root>/scripts/osp_cli.py" clear-current` lets
   the user go on without the gate, and do not write tasks.md. Name the three ways on: the user
   gives the design a direction and a new loop starts with `--new`; "light" switches the change to
   the light path, which has no gate; or naming OpenSpec's `openspec-apply-change` implements the
   change without this plugin. Start a new loop with `--new` only after the user redirects the
   design.

## 8. Write tasks.md

Run `python3 "<plugin root>/scripts/osp_cli.py" approval-status <change dir>` first. If it does not print
`fresh`, the design changed after its review or was never approved: go back to step 7.

Run `openspec instructions tasks --change <name>` for the file's place and format. Write
`<change dir>/tasks.md` from `<plugin root>/templates/tasks.md`, following the tasks part of the
authoring guide: Global Constraints first, then numbered groups, each task ending with its
`(implements: ...)` annotation and `pins:` for the Review Focus items its test covers.

Before writing, list every decision id (`D1`...) and every Review Focus id (`RF1`...) in design.md,
including any the builder check added. Give each decision at least one task with it in
`implements:`, and each RF id at least one task with it in `pins:`.

Write tasks.md and run `python3 "<plugin root>/scripts/osp_cli.py" check-tasks <change dir>` in the
same Bash command. Fix every problem it reports and run it again until it passes. Then report as
`SKILL.md` says.
