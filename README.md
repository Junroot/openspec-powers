# openspec-powers

openspec-powers is a Claude Code plugin that runs OpenSpec's spec-driven development with
Superpowers-style discipline: an interview before design, an impact map of every entry point that
touches the state you change, an adversarial design review that must pass before code is written,
test-driven task execution, and verification backed by evidence.

**Status:** pre-alpha. Interfaces and file formats may change without notice.

## Install

```
/plugin marketplace add OWNER/openspec-powers
/plugin install openspec-powers@openspec-powers
```

## Set up a project

In your project, ask Claude to set up openspec-powers (or run the `openspec-powers:setup` skill).
Setup checks for OpenSpec CLI 2.4 or newer, copies the `openspec-powers` and
`openspec-powers-light` schemas into `openspec/schemas/`, and adds `.openspec-powers/` to
`.gitignore`. Commit the two schema directories and `.gitignore`.

The schemas are chosen per change (`openspec new change <name> --schema openspec-powers`), so the
project's default schema stays `spec-driven` and teammates without the plugin are not affected.
Teams that want openspec-powers as their default can link `presets/openspec-powers.yaml` with
`openspec preset add` instead.

## Requirements

- Claude Code
- OpenSpec CLI 2.4 or newer
- Python 3.9 or newer (standard library only)

## Development

```
python3 -m unittest discover -s tests -t . -v
```

Tests that need the `openspec` binary are skipped when it is not on `PATH`.
