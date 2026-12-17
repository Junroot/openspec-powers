---
name: setup
description: Use when setting up openspec-powers in a project, when the user asks to install or check openspec-powers, or when another openspec-powers skill reports an old OpenSpec CLI, no openspec/ directory, or plugin state showing up in git status.
---

# openspec-powers setup

Checks that the current project can run openspec-powers and keeps the plugin's personal state out
of git. openspec-powers is personal: changes stay on the project's `spec-driven` schema, the plugin
commits nothing to the shared repository, and teammates without the plugin can continue any change
with plain OpenSpec.

## Find the helper

When this skill loads, Claude Code prints its base directory (`.../skills/setup`). The plugin root
is two directories above it. Every command below runs the helper as:

```
python3 "<plugin root>/scripts/osp_cli.py" <command>
```

Run commands from the project root (the directory that holds `openspec/`).

## Steps

1. **Check the environment.** Run `doctor --root .` and read its JSON.
2. **OpenSpec CLI.** If `openspec_version` is null or `openspec_ok` is false, stop here. Tell the
   user openspec-powers needs OpenSpec 2.4 or newer and show both install options, without running
   either:
   - `curl -fsSL https://openspec.dev/cli/install.sh | sh` (standalone binary in `~/.local/bin`)
   - `npm install -g @fission-ai/openspec@latest` (needs Node 22.20 or newer)
   Ask them to rerun setup afterwards.
3. **OpenSpec project.** If `openspec_root` is false, this project does not use OpenSpec yet. Tell
   the user that `openspec init --tools claude --scope project` would add OpenSpec files to the
   shared repository, and run it only after a yes. On a no, stop.
4. **Project schema.** If `project_schema_ok` is false, tell the user that openspec-powers v1
   supports projects whose OpenSpec schema is `spec-driven`, and name the schema `doctor` found
   (`project_schema`, or none). Continue only if they still want to.
5. **Keep plugin state out of git.** Run `exclude-state --root .`. It adds `.openspec-powers/`,
   `.claude/settings.local.json` and each change's `verification.md`
   (`**/openspec/changes/**/verification.md`) to the repository's personal `.git/info/exclude` and prints
   `added`, `present`, `no-git`, or `failed`. On `no-git`, tell the user the state folder will
   appear as untracked files if the project later becomes a git repository. On `failed`, tell the
   user the exclude file could not be written and these files may show up in `git status`.
6. **Superpowers.** If `superpowers_installed` is true, tell the user that Superpowers'
   brainstorming and planning skills may fire alongside openspec-powers in this project. If they
   want only openspec-powers here, offer to turn Superpowers off for themselves in this project by
   adding each key from `superpowers_plugins` to `.claude/settings.local.json` (personal and not
   committed), for example `{"enabledPlugins": {"superpowers@claude-plugins-official": false}}`.
   Merge into the file if it exists. Change it only after a yes.
7. **Web research.** If `web_allowed` is false, tell the user three things. On the full path, a
   research agent searches the web before each design. Claude Code asks permission for every
   WebSearch and every WebFetch domain. The allow rules would apply to every session in this
   project. Offer to run `allow-web --root .`, which adds `WebSearch` and `WebFetch` to
   `permissions.allow` in `.claude/settings.local.json` and keeps everything else in the file.
   Run it only after a yes; it prints `added`, `present`, or `invalid`. On a no, say the prompts
   will appear and that lookups the user denies become `unverified` rows. On `invalid`, tell the
   user the file could not be read and was left unchanged.
8. **Finish.** Run `doctor --root .` again and report the result. Tell the user there is nothing
   to commit: changes they make with openspec-powers are ordinary `spec-driven` changes.

## Rules

- Ask before every action that changes the user's environment or the shared repository:
  installing the OpenSpec CLI, `openspec init`, `allow-web`, and editing `.claude/settings.local.json`.
- Leave `openspec/config.yaml`, `.gitignore`, and `.claude/settings.json` untouched; they are
  shared with the team.
