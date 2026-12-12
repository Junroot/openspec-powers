# openspec-powers

English | [한국어](README.ko.md)

openspec-powers is a Claude Code plugin that runs OpenSpec's spec-driven development with
Superpowers-style discipline: an interview before design, an impact map of every entry point that
touches the state you change, an adversarial design review that must pass before code is written,
test-driven task execution, and verification backed by evidence.

**Status:** pre-alpha. Interfaces and file formats may change without notice.

## Install

```
/plugin marketplace add Junroot/openspec-powers
/plugin install openspec-powers@openspec-powers
```

## Set up a project

openspec-powers is personal. You can use it in any OpenSpec project whose schema is `spec-driven`,
even if nobody else on the team has the plugin.

In your project, ask Claude to set up openspec-powers (or run the `openspec-powers:setup` skill).
Setup checks for OpenSpec CLI 2.4 or newer and the project's schema, then adds `.openspec-powers/`
and `.claude/settings.local.json` to your personal `.git/info/exclude`. Nothing is committed.

- **Changes stay `spec-driven`.** The plugin's extra sections (impact map, reuse map, numbered
  decisions, review focus) are ordinary sections of design.md, and task annotations such as
  `(implements: D1)` are part of each task's text. Teammates without the plugin can read, continue,
  validate, and archive these changes with plain OpenSpec.
- **Your plugin state stays local.** The current change and design approvals live in
  `.openspec-powers/`, which git ignores through your personal exclude file.
- **The design gate applies only to you.** While your current full-path change lacks a fresh
  design approval, the plugin's hook blocks writing that change's tasks.md and editing source files.

## Requirements

- Claude Code
- OpenSpec CLI 2.4 or newer
- Python 3.9 or newer (standard library only)

## Development

```
python3 -m unittest discover -s tests -t . -v
```

Tests that need the `openspec` binary are skipped when it is not on `PATH`.

The evaluation that measures this plugin against OpenSpec alone is described in [evaluation/README.md](evaluation/README.md).
