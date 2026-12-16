# Authoring guide: design.md and tasks.md

openspec-powers changes use OpenSpec's `spec-driven` schema. These are the extra rules the
plugin's skills apply on top of spec-driven's own instructions (`openspec instructions design` and
`openspec instructions tasks`). Templates: `templates/design.md`, `templates/tasks.md`.
`<plugin root>` is the directory that holds this plugin's `scripts/` folder.

## design.md (full path)

Create the design document that explains HOW to implement the change.
On the openspec-powers full path design.md is always required, and
the osp helper's `check-design` command enforces every section marked REQUIRED below. Keep
the headings exactly as the template writes them.

Before writing, read the proposal and every spec file in this change,
then read the code the change touches. Do not design from the proposal
alone.

Sections:
- **Context**: Only the current state and constraints needed to explain
  the approach. Reference the proposal for motivation instead of
  restating it.
- **Goals / Non-Goals**: Design-level boundaries only.
- **Decisions** (REQUIRED): one subsection per decision, headed
  `### D1: <title>`, `### D2: <title>`, ... numbered from 1 with no gaps
  or repeats. Each states the choice, why, and the alternatives
  rejected. Tasks cite these ids, so every behavior the implementation
  must get right belongs to some decision.
- **Impact Map** (REQUIRED): every place outside this change that reads
  or writes the state this change touches. Build it in three steps:
  1. List the state the change touches: tables and entities, caches,
     events and messages, search indexes, external systems.
  2. For each piece of state, find every entry point that reads or
     writes it. Search both `.java` and `.kt` sources: HTTP endpoints
     (`@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`,
     `@RequestMapping`, router functions), message listeners
     (`@KafkaListener`, `@RabbitListener`, `@SqsListener`,
     `@EventListener`, `@TransactionalEventListener`), schedulers and
     batch jobs (`@Scheduled`, Spring Batch jobs and steps, Quartz),
     admin tools and scripts. Start from the code that owns the state
     (repository, DAO, cache, client) and follow its callers outward;
     do not guess from names.
  3. For each entry point, record how it relates to the new design and
     what it needs (`—` when nothing).
  Use exactly this table header:
  `| Entry point | State touched | Relation to this change | Action | Decisions |`
  The Decisions cell lists decision ids (comma separated) or `—`.
  After the table, add a line starting `How found:` with the searches
  and call traces you ran, so a reviewer can repeat them.
  Propagation paths specific to this project come from the context and
  rules in `openspec/config.yaml`; follow them too.
- **Reuse Map** (REQUIRED): existing utilities, patterns, and similar
  implementations this change will call or follow instead of writing
  new code, as a table with the header
  `| Existing code | How it is reused |`. If there are none, write a
  line starting `None found:` followed by what you searched.
- **Prior Art** (REQUIRED): one row per pitfall in step 3's research
  table, as a table with the header
  `| Source | Practice | Pitfall | Handled by |`. Source is the URL, or
  `unverified`. Handled by ties the pitfall to this design: a comma list
  of `D<n>`, `RF<n>` and `Risk` (`Risk` needs an entry under
  Risks / Trade-offs), or a whole cell `N/A: <reason>`; the reason may
  hold commas. Every id must exist in this design.md. A practice the
  design keeps is cited by the decision that adopts it; one it rejects
  goes under that decision's rejected alternatives, and the row cites
  that decision. If the research found nothing, write a line starting
  `None found:` followed by what was searched.
- **Risks / Trade-offs**: `[Risk] → Mitigation`.
- **Review Focus** (REQUIRED): up to five inputs or failure modes the
  specs imply but no scenario covers, most likely to bite first, one
  per line as `- RF1: <input or condition> → <behavior a reasonable
  user expects>`, numbered from 1. If you checked and found none, write
  a line starting `None:` followed by what you checked. Each RF id is
  pinned by a test in tasks.md.
- **Migration Plan**: deploy and rollback steps, if applicable.
- **Open Questions**: only unknowns that can be answered later without
  changing the specs, the approach, or the tasks. If a question would
  change any of those, ask the user now instead of guessing.

Run `python3 "<plugin root>/scripts/osp_cli.py" check-design <change dir>` and fix every
problem it reports before the design review.

## tasks.md

Create the task list that breaks down the implementation work.
`python3 "<plugin root>/scripts/osp_cli.py" check-tasks <change dir>` enforces the rules
marked REQUIRED.

- **Global Constraints** (REQUIRED): a `## Global Constraints` section
  at the top with one `- ` bullet per project-wide rule every task must
  follow. Read the build files (`build.gradle`, `build.gradle.kts`,
  `pom.xml`) and record the language, JVM target, and framework
  versions, then the APIs to use at those versions. Choose rules by file
  extension: Java rules apply to `.java`, Kotlin rules to `.kt`. JDK API
  rules apply to both (for example `java.time` instead of
  `java.util.Date`, `Calendar`, or `SimpleDateFormat`).
- **Tasks**: group them under `## 1. <group>`, `## 2. <group>` headings.
  Each tracked task is a checkbox line `- [ ] 1.1 <text>`. The apply
  phase parses this format; a line without a checkbox is not tracked.
- **Annotations** (REQUIRED): every task line ends with
  `(implements: D1, D2)` or `(implements: none)`. A task whose test pins
  a Review Focus item adds it inside the same parentheses:
  `(implements: D2; pins: RF1)`. Every decision in design.md must be
  implemented by at least one task, and every RF id pinned by at least
  one.
- In each task's text, name the files it touches, the interfaces it
  produces (names and signatures), and the test that proves it. Do not
  paste whole implementations.
- Order tasks by dependency. Each group lands its own tests; do not
  collect tests into a final group.
