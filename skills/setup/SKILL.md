---
name: setup
description: Use when setting up openspec-powers in a project, when the user asks to install or check openspec-powers, or when another openspec-powers skill reports missing schemas, an old OpenSpec CLI, or no openspec/ directory.
---

# openspec-powers setup

Installs the openspec-powers schemas into the current project and checks the tools they need. The
schemas are copied into `openspec/schemas/` and used per change with `--schema`, so the project's
default OpenSpec schema stays `spec-driven` and teammates without the plugin are unaffected.

## Find the helper

When this skill loads, Claude Code prints its base directory (`.../skills/setup`). The plugin root
is two directories above it. Every command below runs the helper as:

```
python3 "<plugin root>/scripts/osp_cli.py" <command>
```

Run commands from the project root (the directory that holds, or will hold, `openspec/`).

## Steps

1. **Check the environment.** Run `doctor --root .` and read its JSON.
2. **OpenSpec CLI.** If `openspec_version` is null or `openspec_ok` is false, stop here. Tell the
   user openspec-powers needs OpenSpec 2.4 or newer and show both install options, without running
   either:
   - `curl -fsSL https://openspec.dev/cli/install.sh | sh` (standalone binary in `~/.local/bin`)
   - `npm install -g @fission-ai/openspec@latest` (needs Node 22.20 or newer)
   Ask them to rerun setup afterwards.
3. **OpenSpec project.** If `openspec_root` is false, ask the user before running
   `openspec init --tools claude --scope project`. Run it only after a yes; on a no, stop.
4. **Install the schemas.** Run `install-schemas .`.
   - Exit 0: the schemas are installed and `.openspec-powers/` is in `.gitignore`.
   - Exit 3: an installed schema differs from the shipped one (an older version, or local edits).
     For each conflicting name, show the user
     `diff -r "<plugin root>/schemas/<name>" "openspec/schemas/<name>"`, explain that replacing it
     discards the differences, and ask. Run `install-schemas . --force` only after a yes.
   - Exit 2: read the error and fix its cause (usually a missing `openspec/` directory, step 3).
5. **Superpowers.** If `superpowers_installed` is true, tell the user that Superpowers'
   brainstorming and planning skills may fire alongside openspec-powers in this project. If they
   want only openspec-powers here, offer to turn Superpowers off for themselves in this project by
   adding each key from `superpowers_plugins` to `.claude/settings.local.json` (personal and not
   committed), for example `{"enabledPlugins": {"superpowers@claude-plugins-official": false}}`.
   Merge into the file if it exists. Change it only after a yes. Do not use the shared
   `.claude/settings.json`: committing it would turn Superpowers off for every teammate.
6. **Confirm.** Run `doctor --root .` again; both entries under `schemas` should show the plugin
   version.
7. **Finish.** Tell the user what was installed and to commit `openspec/schemas/openspec-powers`,
   `openspec/schemas/openspec-powers-light`, and `.gitignore`.

## Rules

- Ask before every action that changes the user's environment or overwrites their files:
  installing the OpenSpec CLI, `openspec init`, `--force`, and editing `.claude/settings.local.json`.
- Do not link the schemas as an OpenSpec preset or set them as the project default in
  `openspec/config.yaml`; per-change `--schema` keeps teammates unaffected.
