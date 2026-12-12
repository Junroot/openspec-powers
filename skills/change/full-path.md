# Full path

Six steps. Each one says what to produce and where. `<name>` is the change name and `<change dir>`
is `openspec/changes/<name>`. `<plugin root>` and the helper are found as `SKILL.md` describes.

## 1. Interview

Read before you ask: the request, the specs in `openspec/specs/` (`openspec list --specs`), and the
code the request points at. Find that code by searching its content
(`grep -rln '<type, table or path>' src`) and read the files the hits name; a listing of every
file in a large project fills the context and does not show who uses what. Then ask only what the
request, the specs and the code do not answer, one question at a time, and wait for each answer.

If the request says no answers will come, skip the questions: choose the most reasonable option for
each and keep a list; each one becomes a decision in step 3.

## 2. Create the change, the proposal and the specs

1. Run `openspec new change <name>`.
2. Run `openspec instructions proposal --change <name>` and write `<change dir>/proposal.md` the way
   it says.
3. Run `openspec instructions specs --change <name>` and write the delta specs it asks for under
   `<change dir>/specs/<capability>/spec.md`. Write each requirement with at least one scenario.

## 3. Write design.md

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

Every choice you made for an unanswered question is a decision (`### D<n>`) with its reason.

## 4. Check the format

Write design.md and run `python3 "<plugin root>/scripts/osp_cli.py" check-design <change dir>` in
the same Bash command. Fix every problem it reports and run it again until it passes. Make fixes
with the Edit tool or a short script: `sed -i` takes different arguments on macOS and Linux.

## 5. Check for missing information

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

## 6. Write tasks.md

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
