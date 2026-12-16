# Design

## Context

<!-- Current state and constraints that shape the approach. See proposal.md for motivation - don't restate it. -->

## Goals / Non-Goals

**Goals:**
<!-- What this design aims to achieve -->

**Non-Goals:**
<!-- What is explicitly out of scope -->

## Decisions

<!-- One subsection per decision, numbered from D1 with no gaps. State the choice, why, and the alternatives rejected. -->

### D1: <!-- decision title -->

## Impact Map

<!-- Every entry point outside this change that reads or writes the state it touches (Java and Kotlin sources).
     Decisions: decision ids, comma separated, or — when no action is needed. -->

| Entry point | State touched | Relation to this change | Action | Decisions |
|---|---|---|---|---|
| <!-- e.g. PUT /items/{id} --> | <!-- e.g. writes items --> | <!-- e.g. cached item goes stale --> | <!-- e.g. evict after write --> | <!-- e.g. D2 --> |

How found: <!-- searches and call traces a reviewer can repeat -->

## Reuse Map

<!-- Existing code this change calls or follows instead of writing new code.
     If none, replace the table with a line: "None found: <what you searched>". -->

| Existing code | How it is reused |
|---|---|
| <!-- e.g. DateRanges.overlaps() --> | <!-- e.g. booking overlap check --> |

## Prior Art

<!-- Rows come from step 3's research table: one row per pitfall found.
     Handled by: decision ids (D<n>), review focus ids (RF<n>), and Risk, comma separated,
     or a whole cell "N/A: <reason>". Risk needs an entry under Risks / Trade-offs.
     If the research found nothing, replace the table with a line: "None found: <what was searched>". -->

| Source | Practice | Pitfall | Handled by |
|---|---|---|---|
| <!-- URL, or unverified --> | <!-- what practitioners do --> | <!-- how it goes wrong --> | <!-- e.g. D1, RF1 --> |

## Risks / Trade-offs

<!-- [Risk] → Mitigation -->

## Review Focus

<!-- Up to five inputs or failure modes the specs imply but no scenario covers, most likely first.
     If none, replace the list with a line: "None: <what you checked>". -->

- RF1: <!-- input or condition --> → <!-- behavior a reasonable user expects -->

## Open Questions

<!-- Only unknowns that can be answered later without changing specs, approach, or tasks. Omit if none. -->
