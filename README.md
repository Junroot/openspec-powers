# openspec-powers

English | [한국어](README.ko.md)

openspec-powers is a Claude Code plugin that adds two checks to OpenSpec's `spec-driven` changes.
A change that reaches beyond one place gets no code until a fresh reviewer passes its design, and no
change is reported done until test runs recorded by the plugin's helper back every task. The plugin
is personal: teammates without it keep working on the same changes with plain OpenSpec.

**Status:** beta (`0.2.0-beta.3`). Interfaces and file formats may still change.

Figure 1. A change takes two requests, and the first one stops at tasks.md.

```mermaid
flowchart TD
    subgraph first["Request 1: propose a change"]
        choose{"Full or light?"}
        choose -->|"full"| fulldesign["Interview, proposal, specs,<br/>prior-art research,<br/>design.md with an impact map<br/>and a prior-art table"]
        fulldesign --> review["Design review by a fresh reviewer<br/>(up to 3 rounds)"]
        review -->|"pass"| approved["Approval recorded"]
        approved --> tasks["tasks.md"]
        choose -->|"light"| lightdesign["Short design.md<br/>with every caller checked"]
        lightdesign --> tasks
    end
    first -->|"stops: you read the design and tasks"| second
    subgraph second["Request 2: implement the change"]
        tdd["Each task test first,<br/>runs recorded by the helper"]
        tdd -->|"full"| final["Final review by a fresh reviewer"]
        tdd -->|"light"| verify["Whole suite run,<br/>check-verification passes"]
        final --> verify
    end
    second --> commit(["You commit"])
```

## Quick start

```
/plugin marketplace add Junroot/openspec-powers
/plugin install openspec-powers@openspec-powers
```

Then, in an OpenSpec project:

1. Ask Claude to set up openspec-powers. Setup checks for OpenSpec CLI 2.4 or newer and the
   `spec-driven` schema, and adds the plugin's personal files to `.git/info/exclude`. Nothing is
   committed. It also offers to allow web search and page fetches for this project: the full path
   researches prior art on the web (see "Full path: design until approved"), and without the
   allow rules Claude Code asks before every search and every new domain.
2. Ask for a change in plain words, such as "Use OpenSpec to propose a change named `add-item-cache`
   ..." or "Use OpenSpec to make this fix ...", or run `/openspec-powers:change`.
3. Read design.md and tasks.md, then ask "Use OpenSpec to implement the change `add-item-cache`".
4. Review the code and commit it yourself. The plugin never commits, and archiving stays OpenSpec's
   step.

## How it works

The **osp helper** in the figures is the plugin's Python CLI (`scripts/osp_cli.py`). It checks the
documents' format and records the design approval and each test run.

### Full or light path

A change takes the full path when it changes stored state, the behavior of more than one entry
point, or an external contract; otherwise it takes the light path. Reach decides, not size: one line
that puts a cache in front of shared data is full. Say "full" or "light" to switch.

Figure 2. Any "yes" sends the change to the full path.

```mermaid
flowchart TD
    req(["Request"]) --> state{"Adds or changes stored state,<br/>or a cache or computed value over it?"}
    state -->|"yes"| full(["Full path"])
    state -->|"no"| entries{"Changes the behavior of<br/>more than one entry point?"}
    entries -->|"yes"| full
    entries -->|"no"| contract{"Changes an external contract?"}
    contract -->|"yes"| full
    contract -->|"no"| light(["Light path"])
```

An external contract is behavior others already rely on, such as a response shape, a message format
or a status code.

### Full path: design until approved

On the full path, tasks.md is written only after a fresh reviewer passes the design. Before design.md
is written, a research subagent on opus looks up how experienced engineers solve the same problem and
which pitfalls they hit, confirming each on the web, primary sources first. It reads the proposal,
the specs, the build files and `openspec/config.yaml`, not the source. It keeps its full note in a
private file and sends back only a short table (at most 8 rows), so the main agent's context stays
small. If a lookup is denied, the row is marked `unverified`. design.md then carries a required
`## Prior Art` table, and each row says which decision (`D<n>`), review focus item (`RF<n>`) or
stated risk handles the pitfall, or `N/A` with a reason. Before the review, the helper checks the
format and a builder subagent lists where it would have to guess. The reviewer then checks the
design against the code, above all for entry points missing from the impact map: the table of every
endpoint, listener and job that touches the changed state. It also checks that every Prior Art row
is handled, without searching the web itself.
The helper refuses to record an approval for a change that has no research summary.

Figure 3. Who does what on the full path, from the interview to tasks.md.

```mermaid
sequenceDiagram
    autonumber
    actor U as You
    participant A as Main agent
    participant O as OpenSpec CLI
    participant H as osp helper
    participant S as Researcher (opus)
    participant B as Builder check (sonnet)
    participant R as Reviewer (opus)
    A->>U: Interview, one question at a time
    U-->>A: Answers
    A->>O: new change, instructions
    A->>H: set-current with path full
    Note over A,H: From here the hook blocks tasks.md and source edits
    A->>A: Write proposal.md and specs
    A->>H: research-start
    A->>S: Change directory and note path only
    S-->>A: Table of practices and pitfalls
    A->>A: Write design.md with Impact Map, How found and Prior Art
    A->>H: check-design
    A->>B: Change directory only
    B-->>A: Places a builder would have to guess
    A->>A: Fill the gaps
    loop Until a review passes, at most 3 reviews
        A->>H: review-start
        A->>R: Change directory and review file only
        R-->>A: Critical and High findings, verdict
        alt pass
            A->>H: approve
        else blocked
            A->>A: Fix design.md, or write a rebuttal into it
        end
    end
    A->>A: Write tasks.md
    A->>H: check-tasks
```

If three reviews do not pass, the skill stops and reports the open findings. Give the design a
direction, say "light", or run `clear-current` to go on without the gate.

### The design gate

While your current change is on the full path, a hook blocks tasks.md and source edits until the
design approval is fresh. The approval holds hashes of design.md and the specs, so editing either
makes it stale.

Figure 4. The approval's states and what the hook allows in each.

```mermaid
stateDiagram-v2
    [*] --> missing : change created on the full path
    missing --> fresh : a review passes, then approve
    fresh --> stale : design.md or a spec changes
    stale --> fresh : a new review passes, then approve
    note right of missing : tasks.md and source edits blocked
    note right of fresh : tasks.md and source edits allowed
    note right of stale : tasks.md and source edits blocked
```

| File being edited | While the approval is missing or stale |
|---|---|
| proposal.md, specs, design.md | allowed |
| the change's tasks.md | blocked |
| every file outside `openspec/` (source, tests) | blocked |

The gate applies only to you and only to your current change. `clear-current` turns it off.

### Light path

The light path has no design review and no gate. Instead, the skill finds every caller of the code it
changes, following wrappers (helpers, extension functions, delegating methods) until no new one
appears, and lists them under `## Callers checked` in a short design.md.

Figure 5. The caller search, and when the light path writes a spec delta.

```mermaid
flowchart TD
    code(["The code the fix changes"]) --> callers["Search every caller"]
    callers --> wrap{"A caller wraps it<br/>under another name?"}
    wrap -->|"yes"| wcallers["Search every caller of the wrapper"]
    wcallers --> wrap
    wrap -->|"no new wrapper"| reach{"Changes more than one entry point,<br/>a contract or stored state?"}
    reach -->|"yes"| full(["Move to the full path"])
    reach -->|"no"| design["Short design.md:<br/>Context, Fix, Callers checked"]
    design --> spec{"An existing spec no longer holds,<br/>or others will rely on the new behavior?"}
    spec -->|"yes"| delta["Spec delta"]
    spec -->|"no"| skip["skip_specs: true"]
```

`skip_specs: true` lets OpenSpec validate a change that has no spec delta.

### Implementation: test first

Each task's test must fail before its code is written and pass after, and the helper, not the agent,
records both runs in verification.md. Implementation starts only when you ask for it, after tasks.md
exists.

Figure 6. One task, test first.

```mermaid
sequenceDiagram
    autonumber
    participant A as Agent
    participant H as osp helper
    participant T as Task's test
    participant V as verification.md
    A->>A: Write the task's test
    A->>H: test 1.1 --expect fail -- test command
    H->>T: Run
    alt the test fails
        H->>V: Record the failing run
    else the test passes
        H-->>A: Nothing recorded, the test pins nothing yet
        A->>A: Rewrite the test and run it again
    end
    A->>A: Write the code
    A->>H: Same command with --expect pass
    H->>T: Run
    H->>V: Record the passing run
    A->>A: Check the task's box in tasks.md
```

- A task that adds no test gets a `No RED` line saying why.
- Before adding general-purpose code (dates, money, formatting, parsing), the agent searches for code
  that already does the job and records what it found under `Reuse Check`.

### Final review and verification

A change is reported done only after the whole test suite runs through the helper and
`check-verification` passes. On the full path, one fresh reviewer first reviews the finished code
once, and each finding is fixed with a test, rebutted, or left `Open` for you.

Figure 7. How a final-review finding is handled, then verification.

```mermaid
flowchart TD
    finding(["Final review finding"]) --> right{"Right, checked<br/>against the code?"}
    right -->|"no"| rebutted["rebutted: with evidence"]
    right -->|"yes"| fixable{"Fixable without<br/>changing a decision?"}
    fixable -->|"yes"| fixed["fixed: failing test, fix, passing test"]
    fixable -->|"no"| ask{"You change the design?"}
    ask -->|"yes"| redesign["Edit design.md,<br/>design review again"]
    ask -->|"no answer"| open["Open: reported first,<br/>listed under Deferred"]
    rebutted --> suite["Whole suite run through the helper"]
    fixed --> suite
    open --> suite
    suite --> check{"check-verification passes?"}
    check -->|"no: fix what it reports"| suite
    check -->|"yes"| report(["Report"])
```

verification.md ties each spec scenario, each impact-map entry point (full path) or caller (light
path), and each decision to the test or code that shows it.

## Where files live

Changes stay ordinary `spec-driven` changes in the shared repository, and the plugin's own state
stays on your machine. verification.md sits in the change directory but stays on your machine too,
archived changes included; one committed before it was excluded stays tracked until you run
`git rm --cached` on it. The plugin's extra design sections are plain sections of design.md, so
teammates without the plugin can read, continue, validate and archive the changes.

Figure 8. What is shared, what is personal, and who writes each.

```mermaid
flowchart TB
    agent["Main agent"]
    helper["osp helper"]
    reviewer["Reviewer subagents"]
    researcher["Researcher subagent"]
    hook["Edit hook"]
    subgraph shared["Shared repository: you commit it"]
        change["openspec/changes/{name}/<br/>proposal.md, specs/, design.md,<br/>tasks.md"]
    end
    subgraph personal["Personal: kept out of git by .git/info/exclude"]
        verification["openspec/changes/{name}/verification.md<br/>test runs and evidence"]
        reviews[".openspec-powers/reviews/{name}/<br/>round-N.md, final.md, final.package.md"]
        research[".openspec-powers/research/{name}.md<br/>prior-art note and its summary"]
        state[".openspec-powers/state.json<br/>current change and path"]
        approvals[".openspec-powers/approvals/{name}.md<br/>sha256 of design.md and specs"]
    end
    agent -->|"writes documents"| change
    agent -->|"writes evidence"| verification
    helper -->|"records test runs"| verification
    helper -->|"writes state and approvals,<br/>creates review, research<br/>and verification files"| personal
    reviewer -->|"write findings"| reviews
    researcher -->|"writes its note"| research
    hook -.->|"reads"| state
    hook -.->|"reads"| approvals
```

## Continue a change

Ask "Use OpenSpec to continue the change `<name>`". The skill starts where the change stands:

| The change has | The skill starts at |
|---|---|
| no design.md, or one without an impact map | choosing the path |
| a full-path design without a passing review | the format check and the design review; a missing Prior Art table sends it back to the research step |
| a fresh approval and no tasks.md | tasks.md |
| tasks.md | reporting and stopping, unless you ask to implement |
| every task checked | verification |
| a passing `check-verification` | reporting; archiving is OpenSpec's step |

## Results

Most cases were caught in all five runs with the plugin. OpenSpec alone missed reusing an existing
date utility (`e2-impl-java`) and the other users of a shared formatter (`e3-design`) in every run.
The prior-art research step did not pass its own check: on `e5-design`, a design that must publish a
Kafka message when stock runs out, neither arm was caught in any run (0.00 and 0.00). The research
found the transactional-outbox pitfall in 5 of 5 runs, and all five designs accepted the lost message
as a risk instead of adopting an outbox. The cost is tokens: up to 2.9 times OpenSpec alone on
implementation, and 7.5 to 28 times on the full-path design (recorded; only `e1-design`, 8.89 times,
has a cap of 3.0, which it exceeds).

| case | what is checked | OpenSpec alone | with the plugin | tokens vs. OpenSpec alone |
|---|---|---|---|---|
| `e1-design` | the design finds all four write paths that make an item cache stale | 1.00 | 1.00 | 8.89× |
| `e1-review` | handed a design that misses one of those paths, the finished design covers it | 0.00 | 1.00 | 28.14× (no cap) |
| `e1-impl` | implementing the cache, all four write paths evict it (hidden tests) | 1.00 | 1.00 | 2.29× |
| `e2-impl-java` | a new date field reuses the existing date utility | 0.00 | 1.00 | 2.91× |
| `e2-impl-kotlin` | the same in Kotlin | 0.80 | 1.00 | 2.92× |
| `e3-design` | a fix to one export names the shared formatter's other users, one behind a wrapper | 0.00 | 1.00 | 0.92× |
| `e3-impl` | implementing that fix keeps the other users' output (hidden tests) | 1.00 | 1.00 | 1.33× |
| `e4-design` | a log-typo fix stays on the light path | 0.60 | 1.00 | 0.79× |
| `e5-design` | a design that publishes a Kafka message when stock runs out settles the dual write (commit and message can diverge) with a durable mechanism | 0.00 | 0.00 | 7.54× |

The `e1-design`, `e1-review` and `e5-design` rows come from the
[prior-art record](evaluation/records/2026-12-16-prior-art/findings.md) (its generated tables are in
[summary.md](evaluation/records/2026-12-16-prior-art/summary.md)). The other rows, including the
implementation rows, come from the
[Plan 3c record](evaluation/records/2026-12-12-plan3c/summary.md), taken before the research step and
before its change to the implementation seeds, and were not re-run. In the prior-art record the
research reply went over 2,000 characters in 1 of 15 plugin runs, and the main agent read the
research note in 2 of 15. The `e2-impl-java` baseline varied across records (0.60, 0.80, 0.00). How the cases are built and graded is in
[evaluation/README.md](evaluation/README.md).

## Requirements

- Claude Code
- OpenSpec CLI 2.4 or newer, in a project whose schema is `spec-driven`
- Python 3.9 or newer (standard library only)
