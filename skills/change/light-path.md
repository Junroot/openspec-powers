# Light path

Five steps for a small, contained fix. `<name>` is the change name and `<change dir>` is
`openspec/changes/<name>`.

## 1. Say what is wrong

Write one or two lines: what is wrong, where, and why the fix is right. They open the proposal.

## 2. Check who else uses the code you will change

1. Find the exact method, function, constant or text you will change.
2. Search for every caller of it.
3. Look at each caller: does it **wrap** the code under another name? A wrapper is a function that
   calls it and is called in its place: a helper function, an extension function, a delegating
   method, an alias or re-export. For each wrapper, search for every caller of the wrapper.
4. Repeat step 3 on the new callers until a round finds no new wrapper.
5. For every caller you found, directly or through wrappers, note the entry point it serves (the
   endpoint, listener, job or tool) and whether your fix changes what it produces.

## 3. Decide whether to move to the full path

Move to the full path when any of these holds:
- the fix must change the behavior of more than one entry point;
- it is an external contract change (see `SKILL.md`);
- it changes stored state (a table, an entity, a cache, a message).

To move, say so with the reason, then read `full-path.md` and continue from its step 1, keeping
what you have found. Otherwise stay on this path.

## 4. Write the change

1. Run `openspec new change <name>`, then
   `python3 "<plugin root>/scripts/osp_cli.py" set-current <name> --path light`.
2. Run `openspec instructions proposal --change <name>` and write a short `<change dir>/proposal.md`:
   why (step 1's lines), what changes, and the impact (the callers you checked).
3. Write a short `<change dir>/design.md` with exactly these sections:

   ```
   # Design

   ## Context
   <the cause, in a few lines>

   ## Fix
   <what changes and where; any choice made for an unanswered question, with its reason>

   ## Callers checked
   - `<caller>` (<entry point>), <direct | through `<wrapper>`>: <unchanged | changes>, <why>
   ```

   List every caller from step 2 in `## Callers checked`, including each one reached through a
   wrapper, with the entry point it serves. These three sections are the whole light design; the
   full path's tables and numbered decisions belong to the full path.
4. Run `openspec instructions tasks --change <name>`. When there is no spec delta, it warns that
   specs are missing: that is expected on this path, so go on. Write `<change dir>/tasks.md` with a
   few checkbox tasks: the fix, a test that pins the fixed behavior, and a test or check that each
   caller marked unchanged keeps its output.

## 5. Write a spec delta only when a spec changes

Read the specs that cover this behavior (`openspec list --specs`, then the matching
`openspec/specs/<capability>/spec.md`). Write `<change dir>/specs/<capability>/spec.md` only when:
- an existing requirement or scenario no longer holds after the fix; or
- the fix creates behavior that users or other systems will rely on.

Otherwise create no `specs/` folder, and add the line `skip_specs: true` to
`<change dir>/.openspec.yaml`: it tells OpenSpec the change has no spec-level behavior change, so a
change without deltas still validates. Run `openspec validate <name>` and fix what it reports. Then
report as `SKILL.md` says.
