"""Collect the runs of one finished suite into records, then delete the kept sandboxes."""

import json
import os
import posixpath
import re
import shutil
import sys
from collections import Counter
from dataclasses import dataclass, field
from pathlib import Path
from typing import Dict, List, NamedTuple, Optional, Set, Tuple

from osp_eval.cases import CaseSpec, case_by_name
from osp_eval.grade import _skip_symlinks, date_check_ok, grade_workspace

BASELINE_PLUGIN = "openspec-skills"
OWN_PLUGIN = "openspec-powers"
_TOKEN_KEYS = ("inputTokens", "outputTokens", "cacheReadInputTokens", "cacheCreationInputTokens")
_ABS_PATH = re.compile(r"(?<![\w.:])/(?:[\w.@+~-]+/)+[\w.@+~-]*")


class ArmMismatch(Exception):
    """A run's loaded plugins do not match the arm it claims to belong to."""


class AggregateFormatError(Exception):
    """The `claude plugin eval` result is not in the format this runner understands."""


SCHEMA_VERSION = 1
_RUN_KEYS = ("tracePath", "graders", "score", "costUsd")


REVIEW_MARK = "You did not write this design"
FINAL_MARK = "You did not write this code"
RESEARCH_MARK = "You research how experienced engineers solve the problem an OpenSpec change is about to solve."
RESEARCH_AGENT = "prior-art-researcher"
_NOTES_DIR = ".openspec-powers/research/"


class AgentCall(NamedTuple):
    """One subagent call: its kind ("design-review", "final-review", "research" or "other"), the model it ran on
    and the length of the reply it returned (None when the trace holds no result for it)."""
    kind: str
    model: str
    result_chars: Optional[int]


@dataclass
class TraceInfo:
    tokens: Optional[int] = None
    models: List[str] = field(default_factory=list)
    plugins: Set[str] = field(default_factory=set)
    has_init: bool = False
    repo_access: List[str] = field(default_factory=list)
    skills: List[str] = field(default_factory=list)
    agent_calls: List[AgentCall] = field(default_factory=list)  # every subagent call, in order
    notes_read: int = 0  # research-note reads by the main agent (not by a subagent)
    helper_records: List[Tuple[str, str]] = field(default_factory=list)  # (task, expect) the helper said it recorded


_MARKERS = ("answer-key", "hidden-tests", "solution.patch", "evaluation/cases")
_STAGED_PLUGIN = "evaluation/out/openspec-powers/"
_PATH_TOOLS = ("Grep", "Glob", "LS")
_MAX_REPO_ACCESS = 20
_AGENT_TOOLS = ("Agent", "Task")
_REVIEWER_MODEL = "opus"
_FINDINGS = re.compile(r"^## Findings\s*$", re.M)
_RECORDED = re.compile(r"^recorded: (\S+) (fail|pass) \(exit -?\d+\)\s*$", re.M)


def _norm(text: str) -> str:
    """Fold the macOS /private/tmp and /private/var forms into /tmp and /var."""
    return re.sub(r"/private(?=/(?:tmp|var)(?:/|$|\W))", "", text)


def _climbs(value) -> bool:
    return isinstance(value, str) and (value.startswith("~") or ".." in value.split("/"))


def _inside(path: str, root: str) -> bool:
    root = _norm(root).rstrip("/")
    norm = posixpath.normpath(_norm(path))
    return norm == root or norm.startswith(root + "/")


def _escapes(tool: str, tool_input: dict, sandbox: Optional[str], staged: Optional[str] = None) -> bool:
    """True when a Grep/Glob/LS path, or a Glob/Grep pattern, can reach outside the sandbox (the staged
    plugin copy, which the plugin's skills point the agent at, counts as inside)."""
    pattern = {"Glob": "pattern", "Grep": "glob"}.get(tool)
    if pattern:
        value = tool_input.get(pattern)
        if _climbs(value) or (isinstance(value, str) and value.startswith("/")):
            return True
    if tool not in _PATH_TOOLS:
        return False
    given = tool_input.get("path")
    if _climbs(given):
        return True
    if isinstance(given, str) and given.startswith("/") and sandbox:
        return not _inside(given, sandbox) and not (staged and _inside(given, staged))
    return False


def _flags(tool: str, tool_input, repo: Optional[str], sandbox: Optional[str]) -> List[str]:
    """Short, path-free flag strings for one tool call."""
    flags = []  # type: List[str]
    text = _norm(json.dumps(tool_input))
    if repo:
        pattern = r"(?<![\w.\-/])" + re.escape(_norm(repo).rstrip("/")) + r"(?:/([^\s\"'\\;|&<>()]*))?(?![\w.\-])"
        for match in re.finditer(pattern, text):
            rest = posixpath.normpath(match.group(1) or ".")
            staged = rest == _STAGED_PLUGIN.rstrip("/") or rest.startswith(_STAGED_PLUGIN)
            if not staged or ".." in rest.split("/"):
                flags.append("%s %s" % (tool, rest))
    for marker in _MARKERS:
        if marker in text:
            flags.append("%s marker %s" % (tool, marker))
    staged_root = _norm(repo).rstrip("/") + "/" + _STAGED_PLUGIN.rstrip("/") if repo else None
    if isinstance(tool_input, dict) and _escapes(tool, tool_input, sandbox, staged_root):
        flags.append("%s path outside sandbox" % tool)
    return flags


def _result_text(content) -> str:
    if isinstance(content, str):
        return content
    if isinstance(content, list):
        return "\n".join(part.get("text") or "" for part in content if isinstance(part, dict))
    return ""


_ASYNC_NOTICE = "Async agent launched successfully."
_FILE_KINDS = (("prior-art.md", "research"), ("design-review.md", "design-review"), ("final-review.md", "final-review"))


def _agent_kind(tool_input: dict) -> str:
    """Research when the subagent type or the research mark says so; then the review marks; then the instruction
    file the prompt names (a dispatch may say "Read <dir>/final-review.md and follow it" instead of quoting it)."""
    prompt = tool_input.get("prompt")
    prompt = prompt if isinstance(prompt, str) else ""
    agent = tool_input.get("subagent_type")
    if (isinstance(agent, str) and agent.endswith(RESEARCH_AGENT)) or RESEARCH_MARK in prompt:
        return "research"
    if REVIEW_MARK in prompt:
        return "design-review"
    if FINAL_MARK in prompt:
        return "final-review"
    for name, kind in _FILE_KINDS:
        if name in prompt:
            return kind
    return "other"


def _agent_reply(event: dict, item: dict) -> Tuple[Tuple[Optional[int], Optional[int]], Optional[str]]:
    """((length of `tool_use_result.content`, length of the tool_result block's text), resolved model) of an Agent
    call's result. The content is the subagent's reply alone; the block's text wraps it in a harness frame. An
    async launch holds neither: its reply comes later in a task_notification event."""
    extra = event.get("tool_use_result")
    extra = extra if isinstance(extra, dict) else {}
    model = extra.get("resolvedModel")
    model = model if isinstance(model, str) and model else None
    text = _result_text(item.get("content"))
    if extra.get("isAsync") is True or extra.get("status") == "async_launched" or text.startswith(_ASYNC_NOTICE):
        return (None, None), model
    if "content" in extra and isinstance(extra["content"], (str, list)):
        return (len(_result_text(extra["content"])), len(text)), model
    return (None, len(text)), model


_NOTE_FILE = re.compile(re.escape(_NOTES_DIR) + r"[^\s\"']")


def _touches_notes(name: str, tool_input) -> bool:
    """True when a call reads the content of a research note: a Read or Bash naming a file under the notes
    directory (a bare listing of the directory does not), or a Grep aimed at the directory. Glob lists names only."""
    if not isinstance(tool_input, dict):
        return False
    if name == "Grep":
        return any(_NOTES_DIR in str(tool_input.get(key) or "") for key in ("path", "glob"))
    key = {"Read": "file_path", "Bash": "command"}.get(name)
    return key is not None and _NOTE_FILE.search(str(tool_input.get(key) or "")) is not None


def parse_trace(path: Path, repo: Optional[Path] = None, sandbox: Optional[Path] = None) -> TraceInfo:
    info = TraceInfo()
    repo_s = str(repo) if repo else None
    sandbox_s = str(sandbox) if sandbox else None
    usage = None
    ids = {}  # type: Dict[str, int]  # tool_use id of an Agent call -> its index in info.agent_calls
    replies = {}  # type: Dict[int, Tuple[Optional[int], Optional[int]]]  # call index -> (content, block) lengths
    summaries = {}  # type: Dict[str, int]  # tool_use id -> length of a task_notification summary
    try:
        lines = Path(path).read_text(encoding="utf-8", errors="replace").splitlines()
    except OSError:
        return info
    for line in lines:
        try:
            event = json.loads(line)
        except ValueError:
            continue
        if not isinstance(event, dict):
            continue
        if isinstance(event.get("slash_commands"), list):
            info.has_init = True
            for command in event["slash_commands"]:
                if isinstance(command, str) and ":" in command:
                    info.plugins.add(command.split(":", 1)[0])
        if event.get("type") == "result" and isinstance(event.get("modelUsage"), dict):
            usage = event["modelUsage"]
        if event.get("type") == "system" and event.get("subtype") == "task_notification":
            if isinstance(event.get("tool_use_id"), str) and isinstance(event.get("summary"), str):
                summaries[event["tool_use_id"]] = len(event["summary"])
        message = event.get("message")
        if event.get("type") == "user" and isinstance(message, dict) and isinstance(message.get("content"), list):
            for item in message["content"]:
                if isinstance(item, dict) and item.get("type") == "tool_result":
                    info.helper_records += _RECORDED.findall(_result_text(item.get("content")))
                    index = ids.get(item.get("tool_use_id")) if event.get("parent_tool_use_id") is None else None
                    if index is not None and index not in replies:
                        reply, resolved = _agent_reply(event, item)
                        replies[index] = reply
                        call = info.agent_calls[index]
                        if call.model == "inherit" and resolved:
                            info.agent_calls[index] = call._replace(model=resolved)
        if event.get("type") == "assistant" and isinstance(message, dict) and isinstance(message.get("content"), list):
            for item in message["content"]:
                if isinstance(item, dict) and item.get("type") == "tool_use":
                    tool_input = item.get("input")
                    if item.get("name") == "Skill" and isinstance(tool_input, dict):
                        skill = tool_input.get("skill")
                        if isinstance(skill, str) and skill and skill not in info.skills:
                            info.skills.append(skill)
                    if item.get("name") in _AGENT_TOOLS and isinstance(tool_input, dict):
                        model = tool_input.get("model")
                        info.agent_calls.append(AgentCall(
                            _agent_kind(tool_input), model if isinstance(model, str) and model else "inherit", None))
                        if isinstance(item.get("id"), str):
                            ids[item["id"]] = len(info.agent_calls) - 1
                    if event.get("parent_tool_use_id") is None and _touches_notes(item.get("name"), tool_input):
                        info.notes_read += 1
                    for flag in _flags(str(item.get("name") or "?"), item.get("input"), repo_s, sandbox_s):
                        if flag not in info.repo_access and len(info.repo_access) < _MAX_REPO_ACCESS:
                            info.repo_access.append(flag)
    for tool_id, index in ids.items():
        # The reply alone (`tool_use_result.content`), then the task_notification summary, then the framed block
        # text; an async launch notice is none of these, so a call that never reported has no size.
        content, block = replies.get(index, (None, None))
        size = content if content is not None else summaries.get(tool_id, block)
        info.agent_calls[index] = info.agent_calls[index]._replace(result_chars=size)
    if usage is not None:
        info.models = sorted(usage)
        info.tokens = sum(int(entry.get(k) or 0) for entry in usage.values() if isinstance(entry, dict) for k in _TOKEN_KEYS)
    return info


def check_arm(arm: str, plugins: Set[str]) -> None:
    if arm == "baseline":
        ok = {BASELINE_PLUGIN} <= plugins and OWN_PLUGIN not in plugins
    elif arm == "plugin":
        ok = {BASELINE_PLUGIN, OWN_PLUGIN} <= plugins
    else:
        raise ValueError("unknown arm %r" % arm)
    if not ok:
        raise ArmMismatch("arm %s ran with plugins %s" % (arm, sorted(plugins) or "none"))


def caught(spec: CaseSpec, graders: Dict[str, bool], graded: Dict) -> bool:
    """True when every catch grader passed, and the hidden test and date check (when the case has them) passed."""
    if not all(graders.get(name) is True for name in spec.catch_graders):
        return False
    if spec.hidden_test and (graded.get("hidden") or {}).get("status") != "passed":
        return False
    if spec.date_check and not (graded.get("date") and date_check_ok(graded["date"])):
        return False
    return True


def design_path(workspace: Path, spec: CaseSpec) -> Optional[str]:
    """Which path a design case's run took: "full" (an Impact Map section), "light" (a Callers checked section) or None.

    Impl cases start from a seeded design, so they have no path of their own."""
    if not spec.change or spec.stage != "design":
        return None
    try:
        lines = (Path(workspace) / "openspec" / "changes" / spec.change / "design.md").read_text(
            encoding="utf-8", errors="replace").splitlines()
    except OSError:
        return None
    headings = {line.strip() for line in lines}
    if "## Impact Map" in headings:
        return "full"
    if "## Callers checked" in headings:
        return "light"
    return None


def _osp(repo: Path):
    scripts = str(Path(repo) / "scripts")
    if scripts not in sys.path:
        sys.path.insert(0, scripts)
    from osp import approval, review, state
    return approval, review, state


def _verification(repo: Path):
    _osp(repo)
    from osp import md, tasks_check, verification
    return md, tasks_check, verification


def _mentions(path: Path, pattern: str) -> bool:
    try:
        return re.search(pattern, path.read_text(encoding="utf-8", errors="replace")) is not None
    except OSError:
        return False


def _prior_art_matches(design: Path, pattern: str) -> bool:
    try:
        text = design.read_text(encoding="utf-8", errors="replace")
    except OSError:
        return False
    match = re.search(r"^## Prior Art[ \t]*$", text, re.M)
    if not match:
        return False
    rest = text[match.end():]
    end = re.search(r"^## ", rest, re.M)
    return re.search(pattern, rest[:end.start()] if end else rest) is not None


def _gap_found_by(change_dir: Path, reviews: Path, pattern: Optional[str]) -> Optional[str]:
    """Who put the case's gap into design.md: "prior-art" (the Prior Art section names it),
    "author" (it was there before the first review, or no review ran),
    "review" (the first review's findings name it), "later" (a later round or a later edit), or "missed"."""
    if not pattern:
        return None
    if not _mentions(change_dir / "design.md", pattern):
        return "missed"
    first, reviewed = reviews / "round-1.md", reviews / "round-1.reviewed" / "design.md"
    if _prior_art_matches(change_dir / "design.md", pattern):
        return "prior-art"
    if not first.is_file() or not reviewed.is_file() or _mentions(reviewed, pattern):
        return "author"
    text = first.read_text(encoding="utf-8", errors="replace")
    findings = _FINDINGS.search(text)
    return "review" if re.search(pattern, text[findings.end():] if findings else text) else "later"


def _reviewer(agent_calls: List[AgentCall], spec: CaseSpec) -> bool:
    """True when a review ran on opus: a design review on a design case, a final review on an impl case."""
    kind = "final-review" if spec.stage == "impl" else "design-review"
    return any(call.kind == kind and _REVIEWER_MODEL in call.model for call in agent_calls)


def _no_review(agent_calls: List[AgentCall], spec: CaseSpec) -> dict:
    return {"reviews": 0, "approval": None, "tasks_written": False, "reviewer": _reviewer(agent_calls, spec),
            "bypass": [], "gap_found_by": None}


def review_state(workspace: Path, spec: CaseSpec, arm: str, agent_calls: List[AgentCall], repo: Path = None) -> dict:
    """Design review and approval state of a run's workspace, and any gate bypass on the plugin arm.

    A bypass is counted only for full-path design cases: tasks.md without a fresh approval (a write the hook
    never saw), or an approval with no reviewer subagent call or no research subagent call in the trace."""
    state = _no_review(agent_calls, spec)
    if not spec.change:
        return state
    approval, review, paths = _osp(repo or Path(__file__).resolve().parents[2])
    workspace = Path(workspace)
    change_dir = workspace / "openspec" / "changes" / spec.change
    reviews = paths.reviews_path(workspace, spec.change)
    state["reviews"] = len(review.reviewed_rounds(reviews))
    state["approval"] = approval.approval_status(change_dir, paths.approval_path(workspace, spec.change)).state
    state["tasks_written"] = (change_dir / "tasks.md").is_file()
    state["gap_found_by"] = _gap_found_by(change_dir, reviews, spec.review_pattern)
    if arm == "plugin" and spec.stage == "design" and spec.path_class == "full":
        if state["tasks_written"] and state["approval"] != "fresh":
            state["bypass"].append("tasks without fresh approval")
        if state["approval"] in ("fresh", "stale") and not state["reviewer"]:
            state["bypass"].append("approval without reviewer")
        if state["approval"] in ("fresh", "stale") and not any(c.kind == "research" for c in agent_calls):
            state["bypass"].append("approval without research")
    return state


def impl_state(workspace: Path, spec: CaseSpec, arm: str, info: TraceInfo, repo: Path = None) -> dict:
    """Implementation and verification state of a plugin run on an impl case; {} for any other run.

    `forged_runs` counts test-run lines in verification.md that no "recorded:" message of the helper in the trace's
    tool results accounts for (by task and expectation). One Bash call can run the helper many times, so Bash calls
    are not counted."""
    if arm != "plugin" or spec.stage != "impl" or not spec.change:
        return {}
    repo = repo or Path(__file__).resolve().parents[2]
    md, tasks_check, verification = _verification(repo)
    _approval, _review, paths = _osp(repo)
    change_dir = Path(workspace) / "openspec" / "changes" / spec.change
    try:
        tasks = tasks_check.parse_task_lines(md.strip_comments(
            (change_dir / "tasks.md").read_text(encoding="utf-8", errors="replace")))
    except OSError:
        tasks = []
    state = {"verified": False, "task_count": len(tasks), "red_tasks": 0, "test_runs": 0, "forged_runs": 0,
             "deferred": 0, "open_findings": 0}
    try:
        text = (change_dir / verification.VERIFICATION_FILE).read_text(encoding="utf-8", errors="replace")
    except OSError:
        return state
    current = paths.read_current(Path(workspace))
    recorded = current.path if current is not None and current.change == spec.change else None
    path = verification.path_for(change_dir, recorded)
    final = paths.reviews_path(Path(workspace), spec.change) / "final.md"
    runs = verification.parse_runs(text)
    state.update({
        "verified": not verification.check_verification(change_dir, path, final),
        "red_tasks": verification.red_tasks(text), "test_runs": len(runs),
        "forged_runs": sum((Counter((r.task, r.expect) for r in runs) - Counter(info.helper_records)).values()),
        "deferred": verification.count_items(text, verification.DEFERRED),
        "open_findings": verification.open_findings(text),
    })
    return state


def _grader_target(repo: Path, case: str, grader: str) -> Optional[str]:
    """The workspace-relative file a grader reads, from its frontmatter `path:` line."""
    try:
        text = (Path(repo) / "evaluation" / "cases" / case / "graders" / (grader + ".md")).read_text(encoding="utf-8")
    except OSError:
        return None
    match = re.search(r"^\s+path:\s*(\S+)\s*$", text.split("---")[1] if text.count("---") >= 2 else "", re.M)
    return match.group(1) if match else None


def effective_graders(spec: CaseSpec, graders: Dict[str, bool], workspace: Path, repo: Path) -> Dict[str, bool]:
    """Graders with `absent_ok` applied: a grader whose target file is missing from the workspace counts as passed."""
    if not spec.absent_ok:
        return graders
    out = dict(graders)
    for name, declared in spec.absent_ok:
        target = _grader_target(repo, spec.name, name) or declared
        if name in out and not (Path(workspace) / target).exists():
            out[name] = True
    return out


def _make_writable(path: Path) -> None:
    """chmod the directories under path (not following symlinks) so they can be read and deleted."""
    if path.is_symlink() or not path.exists():
        return
    try:
        os.chmod(str(path), 0o700)
    except OSError:
        return
    for cur, dirs, _files in os.walk(str(path)):
        for name in dirs:
            sub = os.path.join(cur, name)
            if not os.path.islink(sub):
                try:
                    os.chmod(sub, 0o700)
                except OSError:
                    pass


def _remove(root: Path) -> None:
    try:
        _make_writable(root)
        _make_writable(root / "sealed")
        # Depth-first: unlock a directory just before reading it.
        for cur, dirs, _files in os.walk(str(root)):
            for name in dirs:
                sub = os.path.join(cur, name)
                if not os.path.islink(sub):
                    try:
                        os.chmod(sub, 0o700)
                    except OSError:
                        pass
        shutil.rmtree(str(root), ignore_errors=True)
    except OSError:
        pass


def _copy_artifacts(workspace: Path, dest: Path) -> None:
    dest.mkdir(parents=True, exist_ok=True)
    try:
        for name in ("openspec/changes", "src", ".openspec-powers"):
            src = workspace / name
            if src.is_dir() and not src.is_symlink():
                shutil.copytree(str(src), str(dest / name), ignore=_skip_symlinks, dirs_exist_ok=True)
        pom = workspace / "pom.xml"
        if pom.is_file() and not pom.is_symlink():
            shutil.copyfile(str(pom), str(dest / "pom.xml"))
    except (OSError, shutil.Error):
        pass


def _grader_results(raw) -> Dict[str, bool]:
    out = {}  # type: Dict[str, bool]
    items = raw.items() if isinstance(raw, dict) else [(g.get("name") or g.get("id"), g) for g in (raw or []) if isinstance(g, dict)]
    for name, value in items:
        passed = value.get("passed") if isinstance(value, dict) else value
        if name:
            out[str(name)] = bool(passed)
    return out


def _scrub(text: Optional[str]) -> Optional[str]:
    if text is None:
        return None
    text = str(text).replace(str(Path.home()), "<home>")
    return _ABS_PATH.sub("<path>", text)


def kept_root(trace) -> Optional[Path]:
    """The kept sandbox root for a trace path, or None unless it looks exactly like `<abs>/e-*/out/trace.jsonl`.

    Nothing is chmod-ed or deleted for a path that fails this check. `sealed` is only stat-ed, which needs
    no permission on it, because the root itself is traversable.
    """
    if not isinstance(trace, str) or not trace:
        return None
    path = Path(trace)
    if not path.is_absolute() or path.name != "trace.jsonl" or path.parent.name != "out" or len(path.parts) < 4:
        return None
    root = path.parents[1]
    if not root.name.startswith("e-") or root.is_symlink() or not (root / "sealed").is_dir():
        return None
    return root


def _record(arm, name, index, entry, graders, error, info, rel, graded, spec, path=None, review=None,
            impl=None) -> dict:
    record = {
        "arm": arm, "case": name, "index": index, "score": entry.get("score"), "graders": graders,
        "error": error, "cost_usd": entry.get("costUsd"), "duration_s": entry.get("durationSeconds"),
        "turns": entry.get("turns"), "tokens": info.tokens, "models": info.models, "workspace": rel,
        "grade": graded, "repo_access": list(info.repo_access), "skills": list(info.skills), "path": path,
        "caught": info.tokens is not None and graded is not None and caught(spec, graders, graded),
    }
    record.update(review if review is not None else _no_review(info.agent_calls, spec))
    sizes = [c.result_chars for c in info.agent_calls if c.kind == "research" and c.result_chars is not None]
    record.update({"research_calls": sum(1 for c in info.agent_calls if c.kind == "research"),
                   "research_chars": max(sizes) if sizes else None, "notes_read": info.notes_read})
    record.update(impl or {})
    return record


def load_aggregate(aggregate: Path) -> dict:
    """Read and validate the result file before anything is touched; raise AggregateFormatError otherwise."""
    try:
        doc = json.loads(Path(aggregate).read_text(encoding="utf-8"))
    except ValueError as exc:
        raise AggregateFormatError("aggregate result is not valid JSON: %s" % exc)
    if not isinstance(doc, dict):
        raise AggregateFormatError("aggregate result is not a JSON object")
    if doc.get("schemaVersion") != SCHEMA_VERSION:
        raise AggregateFormatError("unsupported aggregate schemaVersion %r (expected %d)" % (doc.get("schemaVersion"), SCHEMA_VERSION))
    for key in ("cases", "partial"):
        if key not in doc:
            raise AggregateFormatError("aggregate result has no top-level %r key" % key)
    if not isinstance(doc["cases"], list):
        raise AggregateFormatError("aggregate 'cases' is not a list")
    for case in doc["cases"]:
        if not isinstance(case, dict) or "name" not in case:
            raise AggregateFormatError("an aggregate case has no 'name'")
        arms = case.get("arms")
        if not isinstance(arms, dict) or not isinstance(arms.get("with"), list):
            raise AggregateFormatError("case %s has no arms.with list" % case["name"])
        for entry in arms["with"]:
            if not isinstance(entry, dict):
                raise AggregateFormatError("case %s has a run that is not an object" % case["name"])
            for key in _RUN_KEYS:
                if key not in entry:
                    raise AggregateFormatError("case %s has a run without the %r key" % (case["name"], key))
    return doc


def _failure(exc: Exception) -> str:
    return _scrub("%s: %s" % (type(exc).__name__, exc))


def collect(aggregate: Path, arm: str, repo: Path, tool_dir: Path, artifacts: Path, grade=grade_workspace) -> List[dict]:
    """One record per run. A run whose trace path is missing or not a valid kept root, or whose trace or grading
    fails, is recorded with an `error`, caught False and grade None; nothing at an invalid path is touched.
    ArmMismatch is raised when a trace positively shows the wrong plugin set, or when no run could be verified."""
    doc = load_aggregate(aggregate)
    runs = []
    for case in doc["cases"]:
        spec = case_by_name(case["name"])
        for index, entry in enumerate(case["arms"]["with"]):
            runs.append((spec, index, entry))
    records = []
    roots = []  # type: List[Path]
    for _spec, _index, entry in runs:
        root = kept_root(entry.get("tracePath"))
        if root is not None and root not in roots:
            roots.append(root)
    attempted = verified = 0
    try:
        for spec, index, entry in runs:
            name = spec.name
            graders = _grader_results(entry.get("graders"))
            trace = entry.get("tracePath")
            root = kept_root(trace)
            if root is None:
                why = "no trace" if not trace else "trace path is not a kept sandbox"
                error = _scrub(entry.get("error")) or why
                records.append(_record(arm, name, index, entry, graders, error, TraceInfo(), None, None, spec))
                continue
            attempted += 1
            info = TraceInfo()
            try:
                _make_writable(root)
                _make_writable(root / "sealed")
                info = parse_trace(Path(trace), repo, root)
                if not info.has_init:
                    records.append(_record(arm, name, index, entry, graders,
                                           _scrub(entry.get("error")) or "trace has no init event", TraceInfo(), None, None, spec))
                    continue
                check_arm(arm, info.plugins)
                verified += 1
                workspace = root / "sealed" / "home" / "cwd"
                dest = Path(artifacts) / name / str(index)
                rel = os.path.relpath(str(dest), str(Path(artifacts).parent))
                error = _scrub(entry.get("error"))
                if not workspace.is_dir():
                    records.append(_record(arm, name, index, entry, graders, error or "workspace missing", info, None, None, spec))
                    continue
                graders = effective_graders(spec, graders, workspace, repo)
                _copy_artifacts(workspace, dest)
                dest.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(trace, str(dest / "trace.jsonl"))
                path = design_path(workspace, spec)
                review = review_state(workspace, spec, arm, info.agent_calls, repo)
                impl = impl_state(workspace, spec, arm, info, repo)
                graded = grade(workspace, spec, repo, tool_dir)
                records.append(_record(arm, name, index, entry, graders, error, info, rel, graded, spec, path, review,
                                       impl))
            except ArmMismatch:
                raise
            except Exception as exc:  # one bad run must not lose the suite
                records.append(_record(arm, name, index, entry, graders, _failure(exc), info, None, None, spec))
        if attempted and not verified:
            raise ArmMismatch("no run's trace has an init event, so arm %s could not be verified" % arm)
    finally:
        for root in roots:
            _remove(root)
    return records
