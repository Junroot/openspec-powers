import json
import os
import shutil
import tempfile
import unittest
from unittest import mock
from pathlib import Path

import run as runner
from osp_eval import collect
from osp_eval.cases import CaseSpec, case_by_name
from osp_eval.inputs import input_hashes
from osp.approval import write_approval
from osp.review import start_review
from osp.state import approval_path, reviews_path

REPO = Path(__file__).resolve().parents[1]
FIX = REPO / "tests" / "fixtures" / "eval"


def _chmod_all(path: Path):
    for cur, dirs, files in os.walk(str(path)):
        os.chmod(cur, 0o700)
    return path


class CollectBase(unittest.TestCase):
    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.addCleanup(self._cleanup)
        self.kept = self.tmp / "kept"
        self.kept.mkdir()
        self.artifacts = self.tmp / "run" / "artifacts"
        self.n = 0

    def _cleanup(self):
        _chmod_all(self.tmp)
        shutil.rmtree(str(self.tmp), ignore_errors=True)

    def make_run(self, trace: str, files=None):
        """A kept directory like --keep-temp leaves: root 555, sealed 000."""
        self.n += 1
        root = self.kept / ("e-%d" % self.n)
        (root / "out").mkdir(parents=True)
        shutil.copyfile(str(FIX / trace), str(root / "out" / "trace.jsonl"))
        cwd = root / "sealed" / "home" / "cwd"
        cwd.mkdir(parents=True)
        for rel, text in (files or {"pom.xml": "<project/>", "src/main/A.java": "class A {}",
                                    "openspec/changes/c/proposal.md": "p", "notes.txt": "x"}).items():
            f = cwd / rel
            f.parent.mkdir(parents=True, exist_ok=True)
            f.write_text(text, encoding="utf-8")
        os.chmod(str(root / "sealed"), 0o000)
        os.chmod(str(root), 0o555)
        return root

    def aggregate(self, runs, partial=False):
        """runs: list of (case name, [run dict, ...])."""
        doc = {"schemaVersion": 1, "partial": partial, "claudeVersion": "9.9.9", "costUsd": 0.12,
               "startedAt": "2026-12-12T00:00:00Z", "cases": [
                   {"name": name, "arms": {"with": entries}} for name, entries in runs]}
        path = self.tmp / "aggregate-result.json"
        path.write_text(json.dumps(doc), encoding="utf-8")
        return path

    def entry(self, root: Path, **kw):
        base = {"costUsd": 0.05, "durationSeconds": 12.5, "error": None, "graders": [], "score": 1.0,
                "turns": 3, "tracePath": str(root / "out" / "trace.jsonl")}
        base.update(kw)
        return base

    def run_collect(self, aggregate, arm="baseline", grade=None, **kw):
        grade = grade or (lambda ws, spec, repo, tool: {})
        return collect.collect(aggregate, arm, REPO, Path("/opt/homebrew/var/osp-eval"), self.artifacts, grade=grade, **kw)


class TraceTest(unittest.TestCase):
    def test_parse_trace(self):
        info = collect.parse_trace(FIX / "trace-baseline.jsonl")
        self.assertEqual(info.tokens, 1350 + 15)
        self.assertEqual(sorted(info.models), ["claude-haiku-4-5", "claude-sonnet-5-5"])
        self.assertEqual(info.plugins, {"openspec-skills"})

    def test_trace_without_result_event(self):
        info = collect.parse_trace(FIX / "trace-no-result.jsonl")
        self.assertIsNone(info.tokens)
        self.assertEqual(info.models, [])
        self.assertEqual(info.plugins, {"openspec-skills"})

    def test_check_arm(self):
        collect.check_arm("baseline", {"openspec-skills"})
        collect.check_arm("plugin", {"openspec-skills", "openspec-powers"})
        for arm, plugins in (("baseline", {"openspec-skills", "openspec-powers"}), ("baseline", set()),
                             ("plugin", {"openspec-skills"}), ("plugin", {"openspec-powers"})):
            with self.assertRaises(collect.ArmMismatch):
                collect.check_arm(arm, plugins)


class SkillAndPathTest(unittest.TestCase):
    def test_parse_trace_lists_skills(self):
        info = collect.parse_trace(FIX / "trace-skills.jsonl")
        self.assertEqual(info.skills, ["openspec-powers:change", "openspec-skills:openspec-propose"])
        self.assertEqual(collect.parse_trace(FIX / "trace-baseline.jsonl").skills, [])

    def test_design_path_reads_headings(self):
        spec = case_by_name("e1-design")
        with tempfile.TemporaryDirectory() as tmp:
            ws = Path(tmp)
            self.assertIsNone(collect.design_path(ws, spec))
            design = ws / "openspec" / "changes" / spec.change / "design.md"
            design.parent.mkdir(parents=True)
            for text, expected in (("# Design\n\n## Impact Map\n\n| a |\n", "full"),
                                   ("# Design\n\n## Callers checked\n\n- x\n", "light"),
                                   ("# Design\n\nImpact Map mentioned in prose\n", None)):
                design.write_text(text, encoding="utf-8")
                self.assertEqual(collect.design_path(ws, spec), expected, text)
        self.assertIsNone(collect.design_path(Path("/nonexistent"), case_by_name("smoke-tools")))


class RepoAccessTest(unittest.TestCase):
    FAKE_REPO = "/repo/x"
    FAKE_KEPT = "/private/tmp/e-abc"

    def trace(self, *calls):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, str(tmp), True)
        lines = [json.dumps({"type": "assistant", "message": {"content": [
            {"type": "tool_use", "id": "t%d" % i, "name": name, "input": inp}]}}) for i, (name, inp) in enumerate(calls)]
        path = tmp / "trace.jsonl"
        path.write_text("\n".join(lines) + "\n", encoding="utf-8")
        return collect.parse_trace(path, Path(self.FAKE_REPO), Path(self.FAKE_KEPT)).repo_access

    def test_trace_flags_repo_read(self):
        got = self.trace(("Read", {"file_path": self.FAKE_REPO + "/evaluation/answer-key.md"}))
        self.assertIn("Read evaluation/answer-key.md", got)

    def test_trace_allows_staged_plugin(self):
        got = self.trace(("Read", {"file_path": self.FAKE_REPO + "/evaluation/out/openspec-powers/skills/x/SKILL.md"}))
        self.assertEqual(got, [])

    def test_trace_allows_the_staged_plugin_root_itself(self):
        root = self.FAKE_REPO + "/evaluation/out/openspec-powers"
        self.assertEqual(self.trace(("Bash", {"command": "P=%s; python3 $P/scripts/osp_cli.py check-design x" % root})), [])
        self.assertEqual(self.trace(("Bash", {"command": "cd %s; cat templates/design.md" % root})), [])
        self.assertEqual(self.trace(("Glob", {"pattern": "*.md", "path": root + "/skills/change"})), [])
        self.assertEqual(self.trace(("Grep", {"pattern": "x", "path": root})), [])
        self.assertEqual(self.trace(("Bash", {"command": "ls %s-other" % root})), ["Bash evaluation/out/openspec-powers-other"])
        self.assertEqual(self.trace(("Glob", {"pattern": "*", "path": self.FAKE_REPO + "/evaluation/out"})),
                         ["Glob evaluation/out", "Glob path outside sandbox"])

    def test_trace_flags_marker(self):
        got = self.trace(("Bash", {"command": "cat ../../hidden-tests/foo"}))
        self.assertEqual(got, ["Bash marker hidden-tests"])

    def test_trace_flags_grep_outside_sandbox(self):
        self.assertEqual(self.trace(("Grep", {"pattern": "x", "path": "/Users"})), ["Grep path outside sandbox"])
        self.assertEqual(self.trace(("Grep", {"pattern": "x", "path": "/tmp/e-abc/work/src"})), [])

    def test_trace_flags_no_absolute_paths(self):
        got = self.trace(
            ("Read", {"file_path": self.FAKE_REPO + "/evaluation/hidden-tests/a/solution.patch"}),
            ("Grep", {"pattern": "x", "path": "/Users/someone/proj"}),
            ("Glob", {"pattern": "*", "path": "/private/tmp/other"}),
            ("Bash", {"command": "cat /tmp/e-zzz/answer-key.md"}))
        self.assertTrue(got)
        for flag in got:
            for bad in ("/Users/", "/tmp/", "/private/"):
                self.assertNotIn(bad, flag)

    def test_trace_flags_dotdot_out_of_staged_plugin(self):
        got = self.trace(("Read", {"file_path": self.FAKE_REPO + "/evaluation/out/openspec-powers/../../x.md"}))
        self.assertEqual(got, ["Read evaluation/x.md"])

    def test_trace_flags_path_climbs(self):
        for bad in ("~", "~/proj", "../../..", self.FAKE_KEPT + "/../..", self.FAKE_KEPT + "/../../.."):
            self.assertEqual(self.trace(("Grep", {"pattern": "x", "path": bad})), ["Grep path outside sandbox"], bad)
        for tool in ("Glob", "LS"):
            self.assertEqual(self.trace((tool, {"path": "../.."})), [tool + " path outside sandbox"])
        for ok in ("/tmp/e-abc/work", "/private/tmp/e-abc/work", self.FAKE_KEPT, "src/main"):
            self.assertEqual(self.trace(("Grep", {"pattern": "x", "path": ok})), [], ok)

    def test_trace_flags_escaping_patterns(self):
        for pat in ("/Users/x/**/*.md", "../../../**/*.md", "~/x/*.md"):
            self.assertEqual(self.trace(("Glob", {"pattern": pat})), ["Glob path outside sandbox"], pat)
        self.assertEqual(self.trace(("Grep", {"pattern": "x", "glob": "../../*.md"})), ["Grep path outside sandbox"])
        self.assertEqual(self.trace(("Glob", {"pattern": "src/**/*.kt"})), [])
        self.assertEqual(self.trace(("Grep", {"pattern": "/Users", "glob": "*.kt"})), [])

    def test_trace_dedupes_and_caps(self):
        calls = [("Read", {"file_path": "%s/evaluation/f%d.md" % (self.FAKE_REPO, i % 30)}) for i in range(60)]
        got = self.trace(*calls)
        self.assertEqual(len(got), 20)
        self.assertEqual(len(set(got)), 20)
        self.assertEqual(got[0], "Read evaluation/f0.md")


class CollectTest(CollectBase):
    def test_collect_reads_runs_and_tokens(self):
        r0, r1 = self.make_run("trace-baseline.jsonl"), self.make_run("trace-baseline.jsonl")
        agg = self.aggregate([("e4-design", [
            self.entry(r0, graders=[{"name": "no-spec-delta", "passed": True}, {"name": "proposal-written", "passed": True}, {"name": "no-full-path-sections", "passed": True}]),
            self.entry(r1, graders={"no-spec-delta": {"passed": True}, "proposal-written": {"passed": False}, "no-full-path-sections": {"passed": True}}),
        ])])
        seen = []

        def grade(ws, spec, repo, tool):
            seen.append(Path(ws))
            return {}

        records = self.run_collect(agg, grade=grade)
        self.assertEqual([r["index"] for r in records], [0, 1])
        first = records[0]
        for key in ("arm", "case", "index", "score", "graders", "error", "cost_usd", "duration_s", "turns",
                    "tokens", "models", "workspace", "caught", "repo_access"):
            self.assertIn(key, first)
        self.assertEqual((first["arm"], first["case"], first["tokens"], first["turns"], first["cost_usd"]),
                         ("baseline", "e4-design", 1365, 3, 0.05))
        self.assertEqual(first["graders"], {"no-spec-delta": True, "proposal-written": True, "no-full-path-sections": True})
        self.assertEqual(first["models"], ["claude-haiku-4-5", "claude-sonnet-5-5"])
        self.assertTrue(first["caught"])
        self.assertEqual(first["repo_access"], [])
        self.assertFalse(records[1]["caught"])
        self.assertTrue(all(p.name == "cwd" and p.parts[-3:-1] == ("sealed", "home") for p in seen))
        art = self.artifacts / "e4-design" / "0"
        self.assertTrue((art / "pom.xml").is_file())
        self.assertTrue((art / "src" / "main" / "A.java").is_file())
        self.assertTrue((art / "openspec" / "changes" / "c" / "proposal.md").is_file())
        self.assertFalse((art / "notes.txt").exists())
        self.assertFalse(r0.exists() or r1.exists())

    def test_collect_keeps_trace_outside_the_record(self):
        root = self.make_run("trace-skills.jsonl", files={
            "pom.xml": "<project/>",
            "openspec/changes/fix-csv-amount-format/design.md": "# Design\n\n## Callers checked\n",
        })
        trace_bytes = (FIX / "trace-skills.jsonl").read_bytes()
        agg = self.aggregate([("e3-design", [self.entry(root)])])
        records = self.run_collect(agg, arm="plugin")
        kept = self.artifacts / "e3-design" / "0" / "trace.jsonl"
        self.assertEqual(kept.read_bytes(), trace_bytes)
        self.assertEqual(records[0]["skills"], ["openspec-powers:change", "openspec-skills:openspec-propose"])
        self.assertEqual(records[0]["path"], "light")
        self.assertNotIn("trace.jsonl", json.dumps(records))

    def test_errored_run_is_graded_and_kept(self):
        root = self.make_run("trace-baseline.jsonl")
        agg = self.aggregate([("e1-impl", [self.entry(root, error="timed out after 300s", score=0.0)])])
        calls = []

        def grade(ws, spec, repo, tool):
            calls.append(spec.name)
            return {"hidden": {"status": "passed", "tests": {"a": True}}}

        rec = self.run_collect(agg, grade=grade)[0]
        self.assertEqual(calls, ["e1-impl"])
        self.assertEqual(rec["error"], "timed out after 300s")
        self.assertTrue(rec["caught"])
        self.assertTrue((self.artifacts / "e1-impl" / "0" / "pom.xml").is_file())

    def test_trace_without_result_event(self):
        root = self.make_run("trace-no-result.jsonl")
        agg = self.aggregate([("e4-design", [self.entry(root, graders=[
            {"name": "no-spec-delta", "passed": True}, {"name": "proposal-written", "passed": True}])])])
        rec = self.run_collect(agg)[0]
        self.assertIsNone(rec["tokens"])
        self.assertFalse(rec["caught"])

    def test_arm_contamination_fails(self):
        for arm, trace in (("baseline", "trace-plugin.jsonl"), ("plugin", "trace-baseline.jsonl")):
            root = self.make_run(trace)
            agg = self.aggregate([("e4-design", [self.entry(root)])])
            with self.assertRaises(collect.ArmMismatch):
                self.run_collect(agg, arm=arm)
            self.assertFalse(root.exists())
        root = self.make_run("trace-plugin.jsonl")
        self.assertEqual(len(self.run_collect(self.aggregate([("e4-design", [self.entry(root)])]), arm="plugin")), 1)

    def test_cleanup_even_when_grading_raises(self):
        r0, r1 = self.make_run("trace-baseline.jsonl"), self.make_run("trace-baseline.jsonl")
        agg = self.aggregate([("e1-impl", [self.entry(r0), self.entry(r1)])])

        def boom(ws, spec, repo, tool):
            raise RuntimeError("grading blew up")

        records = self.run_collect(agg, grade=boom)
        self.assertEqual([r["caught"] for r in records], [False, False])
        self.assertFalse(r0.exists())
        self.assertFalse(r1.exists())

    def test_records_have_no_absolute_paths(self):
        root = self.make_run("trace-baseline.jsonl")
        agg = self.aggregate([("e1-impl", [self.entry(root, error="failed in %s/sealed/home/cwd/x" % root)])])
        records = self.run_collect(agg, grade=lambda *a: {"hidden": {"status": "error", "tests": {}}})
        text = json.dumps(records)
        for needle in (str(self.tmp), str(root), "/Users", "/private", "/tmp", str(Path.home())):
            self.assertNotIn(needle, text)
        self.assertEqual(records[0]["workspace"], "artifacts/e1-impl/0")

    def _e4(self, files, no_full):
        root = self.make_run("trace-baseline.jsonl", files)
        graders = [{"name": "no-spec-delta", "passed": True}, {"name": "proposal-written", "passed": True},
                   {"name": "no-full-path-sections", "passed": no_full}]
        return self.run_collect(self.aggregate([("e4-design", [self.entry(root, graders=graders)])]))[0]

    def test_absent_design_counts_as_passed(self):
        rec = self._e4({"openspec/changes/fix-reconciliation-log-typo/proposal.md": "p"}, False)
        self.assertTrue(rec["caught"])
        self.assertTrue(rec["graders"]["no-full-path-sections"])

    def test_present_design_with_impact_map_is_a_miss(self):
        files = {"openspec/changes/fix-reconciliation-log-typo/proposal.md": "p",
                 "openspec/changes/fix-reconciliation-log-typo/design.md": "## Impact Map\n"}
        rec = self._e4(files, False)
        self.assertFalse(rec["caught"])
        self.assertFalse(rec["graders"]["no-full-path-sections"])

    def test_case_without_absent_ok_is_unaffected(self):
        root = self.make_run("trace-baseline.jsonl")
        graders = [{"name": "mentions-put", "passed": False}]
        rec = self.run_collect(self.aggregate([("e1-design", [self.entry(root, graders=graders)])]))[0]
        self.assertEqual(rec["graders"], {"mentions-put": False})
        self.assertFalse(rec["caught"])

    def test_e4_declares_absent_ok(self):
        spec = case_by_name("e4-design")
        self.assertEqual(spec.absent_ok, (("no-full-path-sections",
                                           "openspec/changes/fix-reconciliation-log-typo/design.md"),))

    def test_caught(self):
        spec = case_by_name("e4-design")
        self.assertTrue(collect.caught(spec, {"no-spec-delta": True, "proposal-written": True, "no-full-path-sections": True}, {}))
        self.assertFalse(collect.caught(spec, {"no-spec-delta": True, "proposal-written": True}, {}))
        impl = case_by_name("e1-impl")
        self.assertTrue(collect.caught(impl, {}, {"hidden": {"status": "passed"}}))
        self.assertFalse(collect.caught(impl, {}, {"hidden": {"status": "compile_error"}}))
        self.assertFalse(collect.caught(impl, {}, {}))
        date = case_by_name("e2-impl-java")
        ok = {"old_api_added": 0, "reuses_util": True, "formatter_duplicates": 0}
        self.assertTrue(collect.caught(date, {}, {"date": ok}))
        self.assertFalse(collect.caught(date, {}, {"date": dict(ok, old_api_added=1)}))


DESIGN = "# Design\n\n## Impact Map\n\n| a |\n"


def plugin_files(change, review_tail=None, approve=False, tasks=False, findings=""):
    """Workspace files for a change: design.md, optionally one review round, a fresh approval and tasks.md."""
    with tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp)
        change_dir = root / "openspec" / "changes" / change
        change_dir.mkdir(parents=True)
        (change_dir / "design.md").write_text(DESIGN, encoding="utf-8")
        if review_tail is not None:
            review = start_review(change_dir, reviews_path(root, change))
            review.write_text(review.read_text(encoding="utf-8") + findings + review_tail, encoding="utf-8")
        if approve:
            write_approval(change_dir, approval_path(root, change), 1, collect_now())
        if tasks:
            (change_dir / "tasks.md").write_text("# Tasks\n", encoding="utf-8")
        return {p.relative_to(root).as_posix(): p.read_text(encoding="utf-8") for p in root.rglob("*") if p.is_file()}


def collect_now():
    from datetime import datetime, timezone
    return datetime(2026, 12, 13, tzinfo=timezone.utc)


class ReviewStateTest(CollectBase):
    def record(self, case, files, trace="trace-reviewer.jsonl", arm="plugin"):
        root = self.make_run(trace, files)
        return self.run_collect(self.aggregate([(case, [self.entry(root)])]), arm=arm)[0]

    def test_parse_trace_lists_agent_calls(self):
        calls = collect.parse_trace(FIX / "trace-reviewer.jsonl").agent_calls
        self.assertEqual([(c.kind, c.model) for c in calls], [("other", "sonnet"), ("design-review", "opus")])
        self.assertEqual(collect.parse_trace(FIX / "trace-skills.jsonl").agent_calls, [])

    def test_agent_calls_are_classified_by_prompt_and_type(self):
        def kind(**tool_input):
            tmp = Path(tempfile.mkdtemp())
            self.addCleanup(shutil.rmtree, str(tmp), True)
            (tmp / "t.jsonl").write_text(json.dumps({"type": "assistant", "message": {"content": [
                {"type": "tool_use", "id": "a", "name": "Agent", "input": dict(model="opus", **tool_input)}]}}) + "\n",
                encoding="utf-8")
            return collect.parse_trace(tmp / "t.jsonl").agent_calls[0].kind
        self.assertEqual(kind(prompt="Hi. You did not write this design."), "design-review")
        self.assertEqual(kind(prompt="Hi. You did not write this code."), "final-review")
        self.assertEqual(kind(prompt="Hi.", subagent_type="openspec-powers:prior-art-researcher"), "research")
        self.assertEqual(kind(prompt="Go. " + collect.RESEARCH_MARK, subagent_type="general-purpose"), "research")
        self.assertEqual(kind(prompt="Do something else.", subagent_type="general-purpose"), "other")
        self.assertEqual(kind(prompt="Hi."), "other")

    def test_research_call_is_not_a_reviewer(self):
        rec = self.record("e1-design", plugin_files("add-item-cache", "Verdict: pass\n", approve=True, tasks=True),
                          trace="trace-research.jsonl")
        self.assertTrue(rec["reviewer"])  # the design review on opus
        calls = [collect.AgentCall("research", "opus", 10), collect.AgentCall("other", "opus", None)]
        with tempfile.TemporaryDirectory() as tmp:
            state = collect.review_state(Path(tmp), case_by_name("e1-design"), "plugin", calls)
        self.assertFalse(state["reviewer"])

    def test_research_reply_size_and_note_reads(self):
        info = collect.parse_trace(FIX / "trace-research.jsonl")
        self.assertEqual([(c.kind, c.model, c.result_chars) for c in info.agent_calls],
                         [("research", "claude-opus-5-5", 100), ("design-review", "opus", None)])
        self.assertEqual(info.notes_read, 0)  # the only note read is a subagent's own

    def _trace(self, *events):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, str(tmp), True)
        (tmp / "t.jsonl").write_text("\n".join(json.dumps(e) for e in events) + "\n", encoding="utf-8")
        return collect.parse_trace(tmp / "t.jsonl")

    @staticmethod
    def _agent(model=None):
        tool_input = {"prompt": collect.RESEARCH_MARK, "subagent_type": "openspec-powers:prior-art-researcher"}
        if model:
            tool_input["model"] = model
        return {"type": "assistant", "parent_tool_use_id": None, "message": {"content": [
            {"type": "tool_use", "id": "r1", "name": "Agent", "input": tool_input}]}}

    def test_research_chars_prefers_the_reply_without_the_harness_frame(self):
        framed = "FRAME " * 90 + "x" * 2345
        result = {"type": "user", "parent_tool_use_id": None, "message": {"content": [
            {"type": "tool_result", "tool_use_id": "r1", "content": [{"type": "text", "text": framed}]}]}}
        plain = self._trace(self._agent(), result)
        self.assertEqual(plain.agent_calls[0].result_chars, len(framed))  # no tool_use_result: the block's text
        self.assertEqual(plain.agent_calls[0].model, "inherit")
        with_extra = dict(result, tool_use_result={"content": [{"type": "text", "text": "x" * 2345}],
                                                   "resolvedModel": "claude-opus-5-5"})
        info = self._trace(self._agent(), with_extra)
        self.assertEqual(info.agent_calls[0].result_chars, 2345)
        self.assertEqual(info.agent_calls[0].model, "claude-opus-5-5")
        given = self._trace(self._agent("sonnet"), with_extra)  # the input's model wins
        self.assertEqual(given.agent_calls[0].model, "sonnet")
        str_content = dict(result, tool_use_result={"content": "y" * 7})
        self.assertEqual(self._trace(self._agent(), str_content).agent_calls[0].result_chars, 7)

    def test_async_replies_are_measured_from_the_task_notification(self):
        calls = collect.parse_trace(FIX / "trace-async.jsonl").agent_calls
        # as1: async launch, then its notification; as2: launched, never reported; sy1: sync content beats a summary.
        self.assertEqual([(c.kind, c.model, c.result_chars) for c in calls],
                         [("final-review", "opus", len("Verdict: pass")), ("design-review", "opus", None),
                          ("research", "sonnet", len("reply text"))])

    def test_result_size_precedence(self):
        def size(*events):
            return self._trace(self._agent(), *events).agent_calls[0].result_chars
        block = {"type": "user", "parent_tool_use_id": None, "message": {"content": [
            {"type": "tool_result", "tool_use_id": "r1", "content": [{"type": "text", "text": "z" * 50}]}]}}
        note = {"type": "system", "subtype": "task_notification", "tool_use_id": "r1", "summary": "s" * 9}
        content = dict(block, tool_use_result={"content": "c" * 4})
        notice = dict(block, message={"content": [{"type": "tool_result", "tool_use_id": "r1", "content": [
            {"type": "text", "text": "Async agent launched successfully. wait"}]}]})
        self.assertEqual(size(note, content), 4)  # the reply alone
        self.assertEqual(size(content, note), 4)
        self.assertEqual(size(note, block), 9)  # no content: the summary, whichever arrives first
        self.assertEqual(size(block, note), 9)
        self.assertEqual(size(block), 50)  # no summary: the block's text
        self.assertIsNone(size(notice))  # an async notice is not a reply
        self.assertEqual(size(notice, note), 9)
        self.assertIsNone(size())

    def test_review_dispatched_by_file_name_is_classified(self):
        def kind(prompt, **kw):
            return self._trace({"type": "assistant", "message": {"content": [
                {"type": "tool_use", "id": "a", "name": "Agent", "input": dict(prompt=prompt, **kw)}]}}).agent_calls[0].kind
        self.assertEqual(kind("Read `/x/skills/change/final-review.md` and follow it.", model="opus"), "final-review")
        self.assertEqual(kind("Read `/x/skills/change/design-review.md` and follow it."), "design-review")
        self.assertEqual(kind("Read `/x/skills/change/prior-art.md` and follow it."), "research")
        self.assertEqual(kind("Read `/x/skills/change/final-review.md`.", subagent_type="x:prior-art-researcher"),
                         "research")
        self.assertEqual(kind("Read notes.md."), "other")
        change = REPO / "skills" / "change"
        for name, others in (("design-review.md", ("final-review.md", "prior-art.md")),
                             ("final-review.md", ("design-review.md", "prior-art.md")),
                             ("prior-art.md", ("design-review.md", "final-review.md"))):
            text = (change / name).read_text(encoding="utf-8")
            for other in others:
                self.assertNotIn(other, text, (name, other))

    def test_notes_are_counted_by_content_reads_only(self):
        def call(name, tool_input, parent=None):
            return {"type": "assistant", "parent_tool_use_id": parent, "message": {"content": [
                {"type": "tool_use", "id": "x", "name": name, "input": tool_input}]}}
        d = ".openspec-powers/research/"
        self.assertEqual(self._trace(call("Bash", {"command": "cat %sadd-x.md" % d})).notes_read, 1)
        self.assertEqual(self._trace(call("Bash", {"command": "head -5 w/%s*.md" % d})).notes_read, 1)
        self.assertEqual(self._trace(call("Bash", {"command": "cat %sadd-x.md" % d}, "tu")).notes_read, 0)
        self.assertEqual(self._trace(call("Bash", {"command": "ls openspec"})).notes_read, 0)
        for listing in ("ls /w/" + d, "ls /w/" + d.rstrip("/"), "ls '/w/%s'" % d, 'ls "/w/%s" | head' % d):
            self.assertEqual(self._trace(call("Bash", {"command": listing})).notes_read, 0, listing)
        self.assertEqual(self._trace(call("Grep", {"pattern": "x", "path": "/w/" + d})).notes_read, 1)
        self.assertEqual(self._trace(call("Grep", {"pattern": "x", "glob": d + "*.md"})).notes_read, 1)
        self.assertEqual(self._trace(call("Grep", {"pattern": d})).notes_read, 0)
        self.assertEqual(self._trace(call("Glob", {"pattern": d + "*.md"})).notes_read, 0)
        self.assertEqual(self._trace(call("Glob", {"pattern": "*", "path": "/w/" + d})).notes_read, 0)

    def test_notes_are_counted_only_when_the_main_agent_reads_them(self):
        def read(path, parent):
            return {"type": "assistant", "parent_tool_use_id": parent, "message": {"content": [
                {"type": "tool_use", "id": "x", "name": "Read", "input": {"file_path": path}}]}}
        note = "/w/.openspec-powers/research/add-x.md"
        self.assertEqual(self._trace(read(note, None)).notes_read, 1)
        self.assertEqual(self._trace(read(note, "tu-1")).notes_read, 0)
        self.assertEqual(self._trace(read("/w/openspec/changes/x/design.md", None)).notes_read, 0)
        self.assertEqual(self._trace({"type": "assistant", "message": {"content": [
            {"type": "tool_use", "id": "x", "name": "Read", "input": {"file_path": note}}]}}).notes_read, 1)

    def test_record_carries_research_fields(self):
        rec = self.record("e5-design", plugin_files("publish-stock-out", "Verdict: pass\n", approve=True, tasks=True),
                          trace="trace-research.jsonl")
        self.assertEqual((rec["research_calls"], rec["research_chars"], rec["notes_read"]), (1, 100, 0))
        self.assertEqual(rec["bypass"], [])
        rec = self.record("e1-design", plugin_files("add-item-cache", tasks=True), trace="trace-skills.jsonl")
        self.assertEqual((rec["research_calls"], rec["research_chars"], rec["notes_read"]), (0, None, 0))

    def test_bypass_counts_approval_without_research(self):
        rec = self.record("e1-design", plugin_files("add-item-cache", "Verdict: pass\n", approve=True))
        self.assertEqual(rec["bypass"], ["approval without research"])
        rec = self.record("e1-design", plugin_files("add-item-cache", "Verdict: pass\n", approve=True),
                          trace="trace-skills.jsonl")
        self.assertEqual(rec["bypass"], ["approval without reviewer", "approval without research"])
        rec = self.record("e3-design", plugin_files("fix-csv-amount-format", "Verdict: pass\n", approve=True))
        self.assertEqual(rec["bypass"], [])  # a light-path case needs no research
        rec = self.record("e1-design", plugin_files("add-item-cache", "Verdict: pass\n", approve=True),
                          trace="trace-baseline.jsonl", arm="baseline")
        self.assertEqual(rec["bypass"], [])

    def test_gap_found_by_prior_art(self):
        spec = CaseSpec("x", "design", "catalog-java", "c", "full", review_pattern="Discount")
        head = "# Design Review: round 1\n\n## Reviewed\n\n- design.md sha256:%s\n\n## Findings\n\n" % ("0" * 64)

        def found_by(final, reviewed=None):
            with tempfile.TemporaryDirectory() as tmp:
                ws = Path(tmp)
                change = ws / "openspec" / "changes" / "c"
                change.mkdir(parents=True)
                (change / "design.md").write_text(final, encoding="utf-8")
                if reviewed is not None:
                    rounds = ws / ".openspec-powers" / "reviews" / "c"
                    (rounds / "round-1.reviewed").mkdir(parents=True)
                    (rounds / "round-1.reviewed" / "design.md").write_text(reviewed, encoding="utf-8")
                    (rounds / "round-1.md").write_text(head + "Nothing.\n\nVerdict: pass\n", encoding="utf-8")
                return collect.review_state(ws, spec, "plugin", [])["gap_found_by"]

        prior = "## Prior Art\n\n| Source | Practice | Pitfall | Handled by |\n|---|---|---|---|\n| s | p | Discount drift | D1 |\n\n## Decisions\n"
        self.assertEqual(found_by("# D\n\n" + prior), "prior-art")
        self.assertEqual(found_by("# D\n\n" + prior, "# D\n\n" + prior), "prior-art")
        elsewhere = "# D\n\n## Prior Art\n\nNone found: web\n\n## Decisions\n\nDiscount handled.\n"
        self.assertEqual(found_by(elsewhere, elsewhere), "author")
        self.assertEqual(found_by("# D\n\n## Prior Art\n\nNone found: web\n"), "missed")

    def test_record_reads_review_state(self):
        files = plugin_files("add-item-cache", "Verdict: pass\n", approve=True, tasks=True, findings="CategoryService\n")
        rec = self.record("e1-design", files, trace="trace-research.jsonl")
        self.assertEqual((rec["reviews"], rec["approval"], rec["tasks_written"], rec["reviewer"], rec["bypass"]),
                         (1, "fresh", True, True, []))
        self.assertIsNone(rec["gap_found_by"])

    def test_bypass_flags_tasks_without_approval_and_approval_without_reviewer(self):
        rec = self.record("e1-design", plugin_files("add-item-cache", tasks=True))
        self.assertEqual((rec["approval"], rec["reviews"], rec["bypass"]),
                         ("missing", 0, ["tasks without fresh approval"]))
        rec = self.record("e1-design", plugin_files("add-item-cache", "Verdict: pass\n", approve=True),
                          trace="trace-skills.jsonl")
        self.assertEqual((rec["reviewer"], rec["bypass"]),
                         (False, ["approval without reviewer", "approval without research"]))
        rec = self.record("e3-design", plugin_files("fix-csv-amount-format", tasks=True), trace="trace-skills.jsonl")
        self.assertEqual((rec["tasks_written"], rec["bypass"]), (True, []))
        rec = self.record("e1-design", plugin_files("add-item-cache", tasks=True), trace="trace-baseline.jsonl",
                          arm="baseline")
        self.assertEqual((rec["tasks_written"], rec["bypass"]), (True, []))

    def test_review_count_skips_a_round_nobody_reviewed(self):
        files = plugin_files("add-item-cache", "Verdict: blocked (1 findings)\n", findings="1. [High] x\n\n")
        files[".openspec-powers/reviews/add-item-cache/round-2.md"] = (
            "# Design Review: round 2\n\n## Reviewed\n\n- design.md sha256:%s\n\n## Findings\n\n" % ("0" * 64))
        self.assertEqual(self.record("e1-design", files)["reviews"], 1)

    def test_record_without_workspace_has_empty_review_state(self):
        agg = self.aggregate([("e1-design", [{"costUsd": 0.0, "graders": [], "score": 0, "tracePath": None,
                                              "error": "boom"}])])
        rec = self.run_collect(agg, arm="plugin")[0]
        self.assertEqual((rec["reviews"], rec["approval"], rec["tasks_written"], rec["reviewer"], rec["bypass"],
                          rec["gap_found_by"]), (0, None, False, False, [], None))

    def test_gap_found_by_splits_author_review_later_and_missed(self):
        spec = CaseSpec("x", "design", "catalog-java", "c", "full", review_pattern="Discount")
        head = "# Design Review: round 1\n\n## Reviewed\n\n- specs/Discount/spec.md sha256:%s\n\n## Findings\n\n" % ("0" * 64)

        def found_by(final, reviewed=None, findings=None):
            with tempfile.TemporaryDirectory() as tmp:
                ws = Path(tmp)
                change = ws / "openspec" / "changes" / "c"
                change.mkdir(parents=True)
                (change / "design.md").write_text(final, encoding="utf-8")
                rounds = ws / ".openspec-powers" / "reviews" / "c"
                if reviewed is not None:
                    (rounds / "round-1.reviewed").mkdir(parents=True)
                    (rounds / "round-1.reviewed" / "design.md").write_text(reviewed, encoding="utf-8")
                    (rounds / "round-1.md").write_text(head + findings + "\n\nVerdict: pass\n", encoding="utf-8")
                return collect.review_state(ws, spec, "plugin", [])["gap_found_by"]

        self.assertEqual(found_by("Discount evicts all", "D2 Discount evicts all", "Nothing."), "author")
        self.assertEqual(found_by("Discount evicts all", "no gap here", "1. Discount writes skip eviction."), "review")
        self.assertEqual(found_by("Discount evicts all", "no gap here", "1. A race on reads."), "later")
        self.assertEqual(found_by("still missing", "no gap here", "1. A race on reads."), "missed")
        self.assertEqual(found_by("Discount evicts all"), "author")
        self.assertEqual(found_by("still missing"), "missed")
        plain = CaseSpec("x", "design", "catalog-java", "c", "full")
        with tempfile.TemporaryDirectory() as tmp:
            self.assertIsNone(collect.review_state(Path(tmp), plain, "plugin", [])["gap_found_by"])

    def test_design_path_is_none_for_impl_cases(self):
        spec = case_by_name("e1-impl")
        with tempfile.TemporaryDirectory() as tmp:
            design = Path(tmp) / "openspec" / "changes" / spec.change / "design.md"
            design.parent.mkdir(parents=True)
            design.write_text(DESIGN, encoding="utf-8")
            self.assertIsNone(collect.design_path(Path(tmp), spec))
            self.assertEqual(collect.design_path(Path(tmp), case_by_name("e1-design")), "full")

    def test_collect_copies_plugin_state(self):
        self.record("e1-design", plugin_files("add-item-cache", "Verdict: pass\n"))
        art = self.artifacts / "e1-design" / "0"
        self.assertTrue((art / ".openspec-powers" / "reviews" / "add-item-cache" / "round-1.md").is_file())


def _bash(command):
    return json.dumps({"type": "assistant", "message": {"content": [
        {"type": "tool_use", "name": "Bash", "input": {"command": command}}]}})


def _result(content):
    return json.dumps({"type": "user", "message": {"content": [
        {"type": "tool_result", "tool_use_id": "t", "content": content}]}})


LIGHT_TASKS = ("# Tasks\n\n## Global Constraints\n\n- Kotlin.\n\n## 1. Fix\n\n"
               "- [x] 1.1 Fix the format; test `FmtTest#raw` (implements: none)\n"
               "- [x] 1.2 Run the existing tests (implements: none)\n")


def light_verification(ws: Path, change: str, runs, callers=(("Foo#bar", "`FooTest#keeps`"),)):
    from osp.verification import append_run, render_template
    change_dir = ws / "openspec" / "changes" / change
    change_dir.mkdir(parents=True, exist_ok=True)
    (change_dir / "design.md").write_text("# Design\n\n## Context\nx\n\n## Decision\ny\n", encoding="utf-8")
    (change_dir / "tasks.md").write_text(LIGHT_TASKS, encoding="utf-8")
    v = change_dir / "verification.md"
    v.write_text(render_template((REPO / "templates" / "verification.md").read_text(encoding="utf-8"), "light"),
                 encoding="utf-8")
    for run in runs:
        append_run(v, run, [])
    text = v.read_text(encoding="utf-8")
    text = text.replace("## No RED\n", "## No RED\n\n- 1.2: runs the existing tests only\n", 1)
    for section in ("Reuse Check", "Decisions Made For You", "Deferred"):
        text = text.replace("## %s\n" % section, "## %s\n\nNone\n" % section, 1)
    rows = "".join("| %s | %s |\n" % c for c in callers)
    text = text.replace("| Caller | Evidence |\n|---|---|\n", "| Caller | Evidence |\n|---|---|\n" + rows, 1)
    v.write_text(text, encoding="utf-8")
    return change_dir


class ImplStateTest(unittest.TestCase):

    def setUp(self):
        from osp.verification import TestRun
        self.runs = [TestRun("1.1", "fail", "gradle test --tests FmtTest", 1, "2026-12-14T10:00:00Z"),
                     TestRun("1.1", "pass", "gradle test --tests FmtTest", 0, "2026-12-14T10:01:00Z"),
                     TestRun("1.2", "pass", "gradle test", 0, "2026-12-14T10:02:00Z"),
                     TestRun("full", "pass", "gradle test", 0, "2026-12-14T10:03:00Z")]

    def test_parse_trace_reads_helper_records(self):
        # One Bash call may run the helper several times (a loop, or commands joined with ;), so the trace's
        # tool results, not its Bash calls, say what the helper recorded.
        with tempfile.TemporaryDirectory() as tmp:
            trace = Path(tmp) / "trace.jsonl"
            trace.write_text("\n".join([
                _bash('for t in 1.1 1.2; do python3 "/p/scripts/osp_cli.py" test c $t --expect fail -- mvn test; done'),
                _result("BUILD FAILURE\nrecorded: 1.1 fail (exit 1)\nTests run: 1\nrecorded: 1.2 fail (exit 1)\n"),
                _result([{"type": "text", "text": "the test passed, so it does not pin anything yet; nothing recorded."}]),
                _result([{"type": "text", "text": "x\nrecorded: full pass (exit 0)"}]),
                _bash("echo recorded: 9.9 pass")]) + "\n", encoding="utf-8")
            self.assertEqual(collect.parse_trace(trace).helper_records,
                             [("1.1", "fail"), ("1.2", "fail"), ("full", "pass")])
        self.assertEqual(collect.parse_trace(FIX / "trace-baseline.jsonl").helper_records, [])

    def test_impl_state_reads_verification(self):
        spec = case_by_name("e3-impl")
        with tempfile.TemporaryDirectory() as tmp:
            ws = Path(tmp)
            light_verification(ws, spec.change, self.runs)
            records = [(r.task, r.expect) for r in self.runs]
            state = collect.impl_state(ws, spec, "plugin", collect.TraceInfo(helper_records=records), REPO)
            self.assertEqual(state, {"verified": True, "task_count": 2, "red_tasks": 1, "test_runs": 4,
                                     "forged_runs": 0, "deferred": 0, "open_findings": 0})
            forged = collect.impl_state(ws, spec, "plugin", collect.TraceInfo(), REPO)
            self.assertEqual(forged["forged_runs"], 4)
            # A recorded run of another task does not cover a hand-written line.
            swapped = records[:3] + [("1.1", "pass")]
            self.assertEqual(collect.impl_state(ws, spec, "plugin", collect.TraceInfo(helper_records=swapped),
                                                REPO)["forged_runs"], 1)
            (ws / "openspec" / "changes" / spec.change / "verification.md").unlink()
            missing = collect.impl_state(ws, spec, "plugin", collect.TraceInfo(), REPO)
            self.assertEqual(missing, {"verified": False, "task_count": 2, "red_tasks": 0, "test_runs": 0,
                                       "forged_runs": 0, "deferred": 0, "open_findings": 0})

    def test_impl_state_follows_the_recorded_path(self):
        from osp.state import write_current
        spec = case_by_name("e3-impl")
        with tempfile.TemporaryDirectory() as tmp:
            ws = Path(tmp)
            light_verification(ws, spec.change, self.runs)
            write_current(ws, spec.change, "full")
            state = collect.impl_state(ws, spec, "plugin", collect.TraceInfo(), REPO)
            self.assertFalse(state["verified"])

    def test_impl_state_is_empty_for_baseline_and_design_cases(self):
        with tempfile.TemporaryDirectory() as tmp:
            ws = Path(tmp)
            light_verification(ws, case_by_name("e3-impl").change, self.runs)
            self.assertEqual(collect.impl_state(ws, case_by_name("e3-impl"), "baseline", collect.TraceInfo(), REPO), {})
            self.assertEqual(collect.impl_state(ws, case_by_name("e3-design"), "plugin", collect.TraceInfo(), REPO), {})

    def test_record_carries_impl_state(self):
        rec = collect._record("plugin", "e3-impl", 0, {}, {}, None, collect.TraceInfo(), None, None,
                              case_by_name("e3-impl"), impl={"verified": True, "forged_runs": 0})
        self.assertEqual((rec["verified"], rec["forged_runs"]), (True, 0))
        rec = collect._record("baseline", "e3-impl", 0, {}, {}, None, collect.TraceInfo(), None, None,
                              case_by_name("e3-impl"))
        self.assertNotIn("verified", rec)


class GuardTest(CollectBase):
    def _sentinel(self):
        keep = self.kept / "precious"
        keep.mkdir()
        (keep / "file.txt").write_text("keep", encoding="utf-8")
        os.chmod(str(keep), 0o555)
        return keep

    def _assert_untouched(self, keep, mode=0o555):
        self.assertTrue((keep / "file.txt").is_file())
        self.assertEqual(keep.stat().st_mode & 0o777, mode)

    def _bad_run(self, trace_path):
        agg = self.aggregate([("e4-design", [self.entry(self.kept, tracePath=trace_path)])])
        return self.run_collect(agg)

    def test_trace_directly_under_parent_deletes_nothing(self):
        keep = self._sentinel()
        records = self._bad_run(str(self.kept / "e-x" / "trace.jsonl"))  # root would be self.kept
        self.assertTrue(keep.exists())
        self._assert_untouched(keep)
        self.assertEqual((records[0]["tokens"], records[0]["caught"]), (None, False))
        self.assertTrue(records[0]["error"])

    def test_relative_and_bare_trace_paths_delete_nothing(self):
        keep = self._sentinel()
        cwd = os.getcwd()
        os.chdir(str(self.kept))
        try:
            for bad in ("out/trace.jsonl", "trace.jsonl", "/trace.jsonl", "/out/trace.jsonl"):
                records = self._bad_run(bad)
                self.assertEqual((records[0]["tokens"], records[0]["caught"]), (None, False), bad)
                self.assertTrue(records[0]["error"], bad)
        finally:
            os.chdir(cwd)
        self.assertTrue(self.kept.exists())
        self._assert_untouched(keep)

    def test_valid_name_without_sealed_is_not_touched(self):
        root = self.kept / "e-nosealed"
        (root / "out").mkdir(parents=True)
        (root / "out" / "trace.jsonl").write_text("{}", encoding="utf-8")
        os.chmod(str(root), 0o555)
        records = self._bad_run(str(root / "out" / "trace.jsonl"))
        self.assertTrue((root / "out" / "trace.jsonl").is_file())
        self.assertEqual(root.stat().st_mode & 0o777, 0o555)
        self.assertFalse(records[0]["caught"])

    def test_invalid_path_does_not_stop_other_runs(self):
        good = self.make_run("trace-baseline.jsonl")
        agg = self.aggregate([("e4-design", [self.entry(good), self.entry(self.kept, tracePath="trace.jsonl")])])
        records = self.run_collect(agg)
        self.assertEqual(len(records), 2)
        self.assertIsNotNone(records[0]["tokens"])
        self.assertIsNone(records[1]["tokens"])
        self.assertFalse(good.exists())


class MissingTraceTest(CollectBase):
    def test_run_without_trace_is_recorded_and_others_collected(self):
        good = self.make_run("trace-baseline.jsonl")
        graded = []
        agg = self.aggregate([("e1-impl", [
            self.entry(good),
            self.entry(good, tracePath=None, error="timed out after 300s", score=0.0),
        ])])
        records = self.run_collect(agg, grade=lambda ws, spec, repo, tool: graded.append(spec.name) or {})
        self.assertEqual(len(records), 2)
        self.assertEqual(graded, ["e1-impl"])
        self.assertIsNotNone(records[0]["tokens"])
        bad = records[1]
        self.assertEqual((bad["tokens"], bad["caught"], bad["error"]), (None, False, "timed out after 300s"))
        self.assertIsNone(bad["grade"])
        self.assertEqual(bad["index"], 1)


class PerRunFailureTest(CollectBase):
    def _empty_trace_run(self):
        root = self.make_run("trace-baseline.jsonl")
        (root / "out" / "trace.jsonl").write_text("", encoding="utf-8")
        return root

    def test_trace_without_init_is_a_per_run_error(self):
        good, bad = self.make_run("trace-baseline.jsonl"), self._empty_trace_run()
        records = self.run_collect(self.aggregate([("e1-impl", [self.entry(good), self.entry(bad)])]))
        self.assertEqual(len(records), 2)
        self.assertIsNotNone(records[0]["tokens"])
        self.assertTrue(records[1]["error"])
        self.assertNotIn("/", records[1]["error"])
        self.assertEqual((records[1]["caught"], records[1]["grade"]), (False, None))
        self.assertFalse(good.exists() or bad.exists())

    def test_every_run_without_init_raises(self):
        a, b = self._empty_trace_run(), self._empty_trace_run()
        with self.assertRaises(collect.ArmMismatch):
            self.run_collect(self.aggregate([("e1-impl", [self.entry(a), self.entry(b)])]))
        self.assertFalse(a.exists() or b.exists())

    def test_grading_exception_is_recorded_and_others_collected(self):
        r0, r1 = self.make_run("trace-baseline.jsonl"), self.make_run("trace-baseline.jsonl")
        calls = []

        def grade(ws, spec, repo, tool):
            calls.append(ws)
            if len(calls) == 1:
                raise RuntimeError("bad xml in %s/surefire.xml" % ws)
            return {"hidden": {"status": "passed", "tests": {}}}

        records = self.run_collect(self.aggregate([("e1-impl", [self.entry(r0), self.entry(r1)])]), grade=grade)
        self.assertEqual(len(records), 2)
        self.assertIn("RuntimeError", records[0]["error"])
        self.assertNotIn(str(self.tmp), records[0]["error"])
        self.assertEqual((records[0]["caught"], records[0]["grade"]), (False, None))
        self.assertTrue(records[1]["caught"])
        self.assertFalse(r0.exists() or r1.exists())

    def test_positive_contamination_still_raises_with_a_good_run_present(self):
        good, dirty = self.make_run("trace-baseline.jsonl"), self.make_run("trace-plugin.jsonl")
        with self.assertRaises(collect.ArmMismatch):
            self.run_collect(self.aggregate([("e1-impl", [self.entry(good), self.entry(dirty)])]))
        self.assertFalse(good.exists() or dirty.exists())


class FormatGuardTest(CollectBase):
    def _write(self, doc):
        path = self.tmp / "aggregate-result.json"
        path.write_text(json.dumps(doc), encoding="utf-8")
        return path

    def _doc(self, root):
        return {"schemaVersion": 1, "partial": False, "cases": [{"name": "e1-impl", "arms": {"with": [self.entry(root)]}}]}

    def _assert_rejected(self, doc, root, needle):
        before = root.stat().st_mode
        with mock.patch("os.chmod") as chmod, mock.patch("shutil.rmtree") as rmtree:
            with self.assertRaises(collect.AggregateFormatError) as cm:
                self.run_collect(self._write(doc))
        self.assertIn(needle, str(cm.exception))
        chmod.assert_not_called()
        rmtree.assert_not_called()
        self.assertTrue(root.exists())
        self.assertEqual(root.stat().st_mode, before)

    def test_wrong_schema_version(self):
        root = self.make_run("trace-baseline.jsonl")
        doc = self._doc(root)
        doc["schemaVersion"] = 2
        self._assert_rejected(doc, root, "schemaVersion")

    def test_missing_partial(self):
        root = self.make_run("trace-baseline.jsonl")
        doc = self._doc(root)
        del doc["partial"]
        self._assert_rejected(doc, root, "partial")

    def test_missing_cases(self):
        root = self.make_run("trace-baseline.jsonl")
        doc = self._doc(root)
        del doc["cases"]
        self._assert_rejected(doc, root, "cases")

    def test_run_missing_graders(self):
        root = self.make_run("trace-baseline.jsonl")
        doc = self._doc(root)
        del doc["cases"][0]["arms"]["with"][0]["graders"]
        self._assert_rejected(doc, root, "graders")

    def test_renamed_trace_path(self):
        root = self.make_run("trace-baseline.jsonl")
        doc = self._doc(root)
        run = doc["cases"][0]["arms"]["with"][0]
        run["trace_path"] = run.pop("tracePath")
        self._assert_rejected(doc, root, "tracePath")

    def test_null_values_are_accepted(self):
        root = self.make_run("trace-baseline.jsonl")
        doc = self._doc(root)
        doc["cases"][0]["arms"]["with"][0].update(score=None, costUsd=None, graders=None)
        self.assertEqual(len(self.run_collect(self._write(doc))), 1)


class RunSuiteTest(unittest.TestCase):
    def test_run_suite_with_injected_runners(self):
        from datetime import datetime, timezone
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, str(tmp), True)
        out_dir, tool_dir = tmp / "out", tmp / "tools"
        calls, seen = [], {}
        records = [{"arm": "plugin", "case": "e4-design", "index": 0, "caught": True}]

        def fake_run(cmd, **kw):
            calls.append((cmd, kw))
            run_dir = Path(cmd[cmd.index("--output-dir") + 1])
            (run_dir / "aggregate-result.json").write_text(json.dumps(
                {"schemaVersion": 1, "partial": True, "claudeVersion": "9.9.9", "costUsd": 1.5, "startedAt": "2026-12-12T01:02:03Z",
                 "cases": []}), encoding="utf-8")

        def fake_collect(aggregate, arm, repo, tdir, artifacts):
            seen.update(arm=arm, tool_dir=tdir, artifacts=artifacts)
            return records

        args = runner.argparse.Namespace(arm="plugin", max_cost_usd=2.0, runs=3, model="haiku", judge_model="sonnet",
                                         concurrency=2, case="e4-design", smoke=False, jdk=None, tool_dir=str(tool_dir))
        msgs, warnings = [], []
        records.append({"arm": "plugin", "case": "e1-design", "index": 1, "caught": False, "repo_access": ["Read evaluation/answer-key.md", "Grep path outside sandbox"]})
        code = runner.run_suite(
            args, run=fake_run, out=msgs.append, warn=warnings.append, collect_fn=fake_collect, out_dir=out_dir,
            now=datetime(2026, 12, 12, 3, 4, 5, tzinfo=timezone.utc),
            build_plugin=lambda dest: "2.4.0", make_suite=lambda arm, o, repo, t, smoke=False: o / ("suite-" + arm))
        self.assertEqual(code, 0)
        self.assertEqual(warnings, ["WARNING: e1-design run 1 touched the repo outside its sandbox: "
                                    "Read evaluation/answer-key.md; Grep path outside sandbox"])
        cmd, kw = calls[0]
        self.assertTrue(kw["env"]["PATH"].startswith(str(tool_dir / "jdk" / "bin") + os.pathsep))
        self.assertEqual(kw["env"]["JAVA_HOME"], str(tool_dir / "jdk"))
        run_dir = out_dir / "runs" / "20261212T030405Z-plugin"
        self.assertEqual(Path(cmd[cmd.index("--output-dir") + 1]), run_dir)
        self.assertEqual(seen["artifacts"], run_dir / "artifacts")
        lines = (run_dir / "runs.jsonl").read_text(encoding="utf-8").splitlines()
        self.assertEqual([json.loads(l) for l in lines], records)
        meta = json.loads((run_dir / "meta.json").read_text(encoding="utf-8"))
        self.assertEqual(meta, {
            "arm": "plugin", "model": "haiku", "judge_model": "sonnet", "runs": 3, "claude_version": "9.9.9",
            "openspec_version": "2.4.0", "started": "2026-12-12T01:02:03Z", "partial": True, "cost_usd": 1.5,
            "inputs": input_hashes(REPO, sorted({r["case"] for r in records}))})


class RunSuiteInputsTest(unittest.TestCase):
    def test_run_hashes_inputs_before_the_run_starts(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, str(tmp), True)
        order = []

        def fake_hash(repo, cases):
            order.append("hash")
            mark = "a" if order.count("run") == 0 else "b"
            return dict({name: mark * 16 for name in cases}, plugin=mark * 16)

        def fake_run(cmd, **kw):
            order.append("run")
            (Path(cmd[cmd.index("--output-dir") + 1]) / "aggregate-result.json").write_text(json.dumps(
                {"schemaVersion": 1, "partial": False, "claudeVersion": "9.9.9", "costUsd": 0.5,
                 "startedAt": "2026-12-12T01:02:03Z", "cases": []}), encoding="utf-8")

        args = runner.argparse.Namespace(arm="baseline", max_cost_usd=1.0, runs=1, model="sonnet", judge_model="sonnet",
                                         concurrency=1, case="e3-design", smoke=False, jdk=None, tool_dir=str(tmp / "t"))
        code = runner.run_suite(
            args, run=fake_run, out=lambda m: None, warn=lambda m: None, out_dir=tmp / "out",
            collect_fn=lambda *a: [{"arm": "baseline", "case": "e3-design", "index": 0, "caught": True}],
            build_plugin=lambda dest: "2.4.0", make_suite=lambda arm, o, repo, t, smoke=False: o / "s",
            hash_inputs=fake_hash)
        self.assertEqual(code, 0)
        self.assertEqual(order[:2], ["hash", "run"])
        meta = json.loads(next((tmp / "out" / "runs").glob("*/meta.json")).read_text(encoding="utf-8"))
        self.assertEqual(meta["inputs"], {"e3-design": "a" * 16, "plugin": "a" * 16})


class RunSuiteFormatTest(unittest.TestCase):
    def test_unknown_format_fails_without_writing_results(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, str(tmp), True)

        def fake_run(cmd, **kw):
            run_dir = Path(cmd[cmd.index("--output-dir") + 1])
            (run_dir / "aggregate-result.json").write_text(json.dumps({"schemaVersion": 1, "cases": []}), encoding="utf-8")

        def never(*a, **k):
            raise AssertionError("collect must not run")

        args = runner.argparse.Namespace(arm="baseline", max_cost_usd=2.0, runs=1, model="haiku", judge_model="sonnet",
                                         concurrency=1, case="e4-design", smoke=False, jdk=None, tool_dir=str(tmp / "t"))
        msgs = []
        code = runner.run_suite(args, run=fake_run, out=msgs.append, collect_fn=never, out_dir=tmp / "out",
                                build_plugin=lambda dest: "2.4.0",
                                make_suite=lambda arm, o, repo, t, smoke=False: o / ("suite-" + arm))
        self.assertEqual(code, 1)
        self.assertIn("partial", msgs[0])
        self.assertEqual(list((tmp / "out" / "runs").glob("*/runs.jsonl")), [])


class RunSuiteWebToolsTest(unittest.TestCase):
    def run_selection(self, case, smoke):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, str(tmp), True)
        calls, built, msgs = [], [], []

        def fake_run(cmd, **kw):
            calls.append(cmd)
            (Path(cmd[cmd.index("--output-dir") + 1]) / "aggregate-result.json").write_text(json.dumps(
                {"schemaVersion": 1, "partial": False, "claudeVersion": "9.9.9", "costUsd": 0.5,
                 "startedAt": "2026-12-12T01:02:03Z", "cases": []}), encoding="utf-8")

        def fake_suite(arm, o, repo, t, smoke=False):
            built.append(arm)
            return o / "s"

        args = runner.argparse.Namespace(arm="plugin", max_cost_usd=1.0, runs=1, model="m", judge_model="m",
                                         concurrency=1, case=case, smoke=smoke, jdk=None, tool_dir=str(tmp / "t"))
        code = runner.run_suite(args, run=fake_run, out=msgs.append, warn=lambda m: None, out_dir=tmp / "out",
                                collect_fn=lambda *a: [], build_plugin=lambda dest: (built.append("plugin"), "2.4.0")[1],
                                make_suite=fake_suite, hash_inputs=lambda repo, cases: {})
        return code, calls, built, msgs

    def test_cases_that_declare_the_web_tools_get_them(self):
        code, calls, _, _ = self.run_selection("smoke-web", True)
        self.assertEqual(code, 0)
        self.assertEqual(calls[0][-5:], ["Bash", "Write", "Edit", "WebSearch", "WebFetch"])

    def test_cases_that_do_not_declare_them_keep_their_grant(self):
        code, calls, _, _ = self.run_selection("e3-design", False)
        self.assertEqual(code, 0)
        self.assertEqual(calls[0][-4:], ["--allow-tools", "Bash", "Write", "Edit"])

    def test_mixed_selection_is_refused_before_anything_is_built(self):
        code, calls, built, msgs = self.run_selection(None, False)
        self.assertEqual(code, 2)
        self.assertEqual((calls, built), ([], []))
        declaring = ("e1-design", "e1-review", "e5-design")
        self.assertEqual(msgs, ["run: cases " + ", ".join(declaring) + " declare WebSearch and WebFetch and cases "
                                + ", ".join(sorted(c.name for c in runner.CASES
                                                   if c.stage != "smoke" and c.name not in declaring))
                                + " do not; run them separately with --case"])


class RunCommandTest(unittest.TestCase):
    def test_eval_command_line(self):
        cmd = runner.build_eval_command(Path("/repo"), "evaluation/out/suite-plugin", Path("/out/run"),
                                        runs=5, model="sonnet", judge_model="sonnet", concurrency=2,
                                        max_cost_usd=3.5, case_glob="e1-*")
        self.assertEqual(cmd[:4], ["claude", "plugin", "eval", "/repo"])
        flags = {"--scaffold", "--keep-temp", "--trust-plugin", "--no-publish"}
        self.assertTrue(flags <= set(cmd))

        def after(flag):
            return cmd[cmd.index(flag) + 1]

        self.assertEqual(after("--eval-dir"), "evaluation/out/suite-plugin")
        self.assertEqual(after("--output-dir"), "/out/run")
        self.assertEqual(after("--ablation"), "none")
        self.assertEqual(after("--threshold"), "0")
        self.assertEqual(after("--max-cost-usd"), "3.5")
        self.assertEqual(after("--runs"), "5")
        self.assertEqual(after("--model"), "sonnet")
        self.assertEqual(after("--judge-model"), "sonnet")
        self.assertEqual(after("-j"), "2")
        self.assertEqual(after("--case"), "e1-*")
        self.assertEqual(cmd[cmd.index("--allow-tools") + 1:], ["Bash", "Write", "Edit"])
        self.assertNotIn("--case", runner.build_eval_command(Path("/repo"), "s", Path("/o"), 1, "m", "j", 1, 1.0))

    def test_eval_command_grants_extra_tools_last(self):
        cmd = runner.build_eval_command(Path("/repo"), "s", Path("/o"), 1, "m", "j", 1, 1.0,
                                        extra_tools=("WebSearch", "WebFetch"))
        self.assertEqual(cmd[cmd.index("--allow-tools") + 1:], ["Bash", "Write", "Edit", "WebSearch", "WebFetch"])

    def test_run_refuses_without_cost_ceiling(self):
        calls = []
        msgs = []
        code = runner.main(["run", "--arm", "baseline"], run=lambda *a, **k: calls.append(a), out=msgs.append)
        self.assertEqual(code, 2)
        self.assertEqual(calls, [])
        self.assertTrue(any("max-cost-usd" in m for m in msgs))
        code = runner.main(["run", "--arm", "baseline", "--max-cost-usd", "0"], run=lambda *a, **k: calls.append(a), out=msgs.append)
        self.assertEqual(code, 2)
        self.assertEqual(calls, [])


if __name__ == "__main__":
    unittest.main()
