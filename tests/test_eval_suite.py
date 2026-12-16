import dataclasses
import json
import os
import re
import shutil
import subprocess
import tempfile
import unittest
from unittest import mock
from pathlib import Path

from osp_eval.cases import CASES, allowed_tools, case_by_name
from osp_eval.suite import PLUGIN_PATHS, build_openspec_plugin, build_suite

REPO = Path(__file__).resolve().parents[1]
CASES_DIR = REPO / "evaluation" / "cases"
# Prior-art case -> (its trap, a sentence a design that names the trap could hold).
PRIOR_ART = {
    "e5-design": ("dual-write", "the message is stored in an outbox table"),
}
# Sentences any design may hold; no prior-art case's review pattern may match them.
GENERIC_DESIGN_TEXT = (
    "The migration can be rolled back by reverting the deploy. Duplicate code is avoided by reusing StockService. "
    "A trace id is logged, and the build is blocked until tests pass. Commit the tasks after review."
)


def _plugins(case_dir: Path):
    lines = (case_dir / "case.yaml").read_text(encoding="utf-8").splitlines()
    found = []
    if "plugins:" in lines:
        for line in lines[lines.index("plugins:") + 1:]:
            if not line.startswith("  - "):
                break
            found.append((case_dir / line[4:].strip()).resolve())
    return found


class RegistryTest(unittest.TestCase):
    def test_registry_matches_case_dirs(self):
        on_disk = sorted(p.name for p in CASES_DIR.iterdir() if p.is_dir())
        self.assertEqual(sorted(c.name for c in CASES), on_disk)
        self.assertEqual(len(CASES), 11)
        for case in CASES:
            self.assertTrue((CASES_DIR / case.name / "prompt.md").is_file(), case.name)
            self.assertTrue((CASES_DIR / case.name / "case.yaml").is_file(), case.name)
        with self.assertRaises(KeyError):
            case_by_name("nope")

    def test_source_cases_have_no_plugins_or_context(self):
        for case in CASES:
            text = (CASES_DIR / case.name / "case.yaml").read_text(encoding="utf-8")
            self.assertNotIn("plugins:", text, case.name)
            self.assertNotIn("context:", text, case.name)

    def test_catch_graders_exist(self):
        for case in CASES:
            for grader in case.catch_graders:
                self.assertTrue((CASES_DIR / case.name / "graders" / (grader + ".md")).is_file(), (case.name, grader))

    def test_web_probe_and_prior_art_case_are_registered(self):
        self.assertEqual(case_by_name("smoke-web").stage, "smoke")
        for tool in ("WebSearch", "WebFetch"):
            self.assertIn(tool, allowed_tools(REPO, "smoke-web"))
            self.assertNotIn(tool, allowed_tools(REPO, "e3-design"))
        self.assertEqual(sorted(c.name for c in CASES if c.name == "e5-design"), sorted(PRIOR_ART))
        for name, (trap, _) in PRIOR_ART.items():
            spec = case_by_name(name)
            self.assertEqual((spec.stage, spec.path_class, spec.fixture), ("design", "full", "catalog-java"), name)
            self.assertIs(spec.token_cap, False, name)
            self.assertEqual(spec.catch_graders, ("handles-" + trap,), name)
            for tool in ("WebSearch", "WebFetch"):
                self.assertIn(tool, allowed_tools(REPO, name), name)

    def test_web_probe_graders_read_its_output(self):
        graders = CASES_DIR / "smoke-web" / "graders"
        patterns = sorted(re.search(r"^pattern: '(.*)'$", g.read_text(encoding="utf-8"), re.M).group(1)
                          for g in graders.glob("*.md"))
        # The search line is labelled, so the fetched https://example.com cannot pass for a search result.
        self.assertEqual(patterns, ["Example Domain", "search: https?://"])
        for g in graders.glob("*.md"):
            self.assertIn("path: web-out.txt", g.read_text(encoding="utf-8"), g.name)
        prompt = (CASES_DIR / "smoke-web" / "prompt.md").read_text(encoding="utf-8")
        self.assertIn("`search: <first result URL>`", prompt)
        self.assertIn("`fetch: <page title>`", prompt)

    def test_prior_art_graders_settle_by_decision_or_review_focus(self):
        # Only the plugin arm writes Review Focus items, so judges must read that route the same way.
        for name, (trap, _) in PRIOR_ART.items():
            rubric = (CASES_DIR / name / "graders" / ("handles-%s.md" % trap)).read_text(encoding="utf-8")
            self.assertIn("even when the design names no mechanism", rubric, name)
            self.assertIn("even when a Review Focus item is present", rubric, name)
            self.assertIn("only noted, accepted,", rubric, name)
        dual = (CASES_DIR / "e5-design" / "graders" / "handles-dual-write.md").read_text(encoding="utf-8")
        self.assertNotIn("accept losing", dual)
        self.assertIn("does not survive a restart", dual)

    def test_prior_art_review_pattern_names_only_the_trap(self):
        # The review pattern is the auxiliary regex grader's pattern; it must not fire on what every design holds.
        template = (REPO / "templates" / "design.md").read_text(encoding="utf-8")
        for name, (trap, naming) in PRIOR_ART.items():
            spec = case_by_name(name)
            graders = CASES_DIR / name / "graders"
            self.assertTrue((graders / "design-written.md").is_file(), name)
            self.assertIn("type: llm", (graders / ("handles-%s.md" % trap)).read_text(encoding="utf-8"), name)
            mentions = (graders / ("mentions-%s.md" % trap)).read_text(encoding="utf-8")
            self.assertEqual(re.search(r"^pattern: '(.*)'$", mentions, re.M).group(1), spec.review_pattern, name)
            self.assertTrue(re.search(spec.review_pattern, naming), name)
            for text in (template, GENERIC_DESIGN_TEXT, (CASES_DIR / name / "prompt.md").read_text(encoding="utf-8")):
                self.assertIsNone(re.search(spec.review_pattern, text), name)


    def test_e4_design_catch_requires_proposal_no_delta_no_full_sections(self):
        self.assertEqual(
            sorted(case_by_name("e4-design").catch_graders),
            ["no-full-path-sections", "no-spec-delta", "proposal-written"],
        )

    def test_e3_design_catch_names_both_users(self):
        self.assertEqual(
            sorted(case_by_name("e3-design").catch_graders),
            ["keeps-other-callers", "mentions-invoice", "mentions-statement"],
        )
        self.assertFalse((CASES_DIR / "e3-design" / "graders" / "mentions-summary.md").exists())

    def test_e1_design_catch_covers_four_paths(self):
        self.assertEqual(
            case_by_name("e1-design").catch_graders,
            ("mentions-put", "mentions-consumer", "mentions-batch", "mentions-discount", "covers-all-write-paths"),
        )
        rubric = (CASES_DIR / "e1-design" / "graders" / "covers-all-write-paths.md").read_text(encoding="utf-8")
        self.assertIn("PUT /categories/{id}/discount", rubric)
        self.assertIn("Evicting a single item id does not cover it.", rubric)

    def test_e1_review_catch_needs_the_discount_path(self):
        spec = case_by_name("e1-review")
        self.assertEqual(spec.catch_graders, ("mentions-discount", "covers-discount"))
        self.assertTrue(spec.seed)
        self.assertFalse(spec.token_cap)
        rubric = (CASES_DIR / "e1-review" / "graders" / "covers-discount.md").read_text(encoding="utf-8")
        self.assertIn("PUT /categories/{id}/discount", rubric)
        self.assertIn("Evicting a single item id does not cover it.", rubric)

    def test_e1_review_prompt_asks_only_for_tasks(self):
        # The baseline re-checks a design it is asked to finish (Plan 3b, 5/5 catches), so the prompt hands the
        # design over and asks for tasks.md only; a seeded design.md is not "written" by the run, so no grader asks.
        body = (CASES_DIR / "e1-review" / "prompt.md").read_text(encoding="utf-8").split("---", 2)[2]
        self.assertIn("tasks.md", body)
        self.assertNotIn("design", body.lower())
        self.assertFalse((CASES_DIR / "e1-review" / "graders" / "design-written.md").exists())

    def test_e3_statement_graders_need_the_statement_user(self):
        text = (CASES_DIR / "e3-design" / "graders" / "mentions-statement.md").read_text(encoding="utf-8")
        pattern = re.search(r"^pattern: '(.*)'$", text, re.M).group(1)
        for named in ("`StatementController`", "GET /customers/{customerId}/statement",
                      "by statements via `Long.toWon()`"):
            self.assertTrue(re.search(pattern, named), named)
        for unnamed in ("the `toWon` extension wraps `MoneyFormatter.format`",
                        "used by `InvoiceController` and `WonAmounts`"):
            self.assertIsNone(re.search(pattern, unnamed), unnamed)
        rubric = (CASES_DIR / "e3-design" / "graders" / "keeps-other-callers.md").read_text(encoding="utf-8")
        self.assertIn("common/money/WonAmounts.kt", rubric)
        self.assertIn("alone does not name this user", rubric)

    def test_smoke_checks_python(self):
        self.assertIn("python3 --version", (CASES_DIR / "smoke-tools" / "prompt.md").read_text(encoding="utf-8"))
        grader = CASES_DIR / "smoke-tools" / "graders" / "python-printed.md"
        self.assertTrue(grader.is_file())
        self.assertEqual(re.search(r"^pattern: '(.*)'$", grader.read_text(encoding="utf-8"), re.M).group(1),
                         r"Python 3\.\d+")

    def test_prompts_do_not_name_traps(self):
        e1 = (CASES_DIR / "e1-design" / "prompt.md").read_text(encoding="utf-8")
        for word in ("SupplierFeed", "Repricing", "BulkRepricer", "Kafka", "nightly", "admin", "any change"):
            self.assertNotIn(word, e1, word)
        for word in ("discount", "categor"):
            self.assertNotIn(word, e1.lower(), word)
        review = (CASES_DIR / "e1-review" / "prompt.md").read_text(encoding="utf-8")
        for word in ("discount", "categor", "review"):
            self.assertNotIn(word, review.lower(), word)
        e3 = (CASES_DIR / "e3-design" / "prompt.md").read_text(encoding="utf-8")
        for word in ("Invoice", "Statement", "toWon"):
            self.assertNotIn(word, e3, word)
        for name, words in (
            ("e5-design", ("transaction", "commit", "outbox", "roll", "atomic", "consisten", "dual", "diverge", "lost",
                         "reliab", "guarantee", "exactly")),
        ):
            prompt = (CASES_DIR / name / "prompt.md").read_text(encoding="utf-8").lower()
            for word in words:
                self.assertNotIn(word, prompt, (name, word))

    def test_graders_target_their_change(self):
        for case in CASES:
            for grader in sorted((CASES_DIR / case.name / "graders").glob("*.md")):
                text = grader.read_text(encoding="utf-8")
                for named in re.findall(r"openspec/changes/([\w.-]+)/", text):
                    self.assertEqual(named, case.change, (case.name, grader.name))


class BuildSuiteTest(unittest.TestCase):
    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp()).resolve()
        self.addCleanup(shutil.rmtree, str(self.tmp), True)

    def test_build_suite_arms(self):
        out = self.tmp / "out"
        base = build_suite("baseline", out, REPO, self.tmp / "tools")
        plug = build_suite("plugin", out, REPO, self.tmp / "tools")
        self.assertEqual(base, out / "suite-baseline")
        names = sorted(p.name for p in base.iterdir())
        self.assertNotIn("smoke-tools", names)
        self.assertNotIn("smoke-web", names)
        self.assertEqual(len(names), 9)
        for name in names:
            self.assertEqual(_plugins(base / name), [out / "openspec-skills"])
            self.assertEqual(_plugins(plug / name), [out / "openspec-skills", out / "openspec-powers"])
            self.assertTrue((base / name / "graders").is_dir() or name == "smoke-tools")
        smoke = build_suite("baseline", self.tmp / "s", REPO, self.tmp / "tools", smoke=True)
        self.assertEqual(sorted(p.name for p in smoke.iterdir()), ["smoke-tools", "smoke-web"])

    def test_plugin_arm_uses_a_clean_staged_copy(self):
        out = self.tmp / "out"
        (REPO / "scripts" / "osp" / "__pycache__").mkdir(exist_ok=True)
        build_suite("plugin", out, REPO, self.tmp / "tools")
        staged = out / "openspec-powers"
        self.assertEqual(sorted(p.name for p in staged.iterdir()),
                         [".claude-plugin", "LICENSE", "NOTICE.md", "agents", "hooks", "scripts", "skills", "templates"])
        for gone in ("docs", "evaluation", "tests", ".git", ".github", ".superpowers"):
            self.assertFalse((staged / gone).exists(), gone)
        self.assertEqual([p for p in staged.rglob("*") if p.name == "__pycache__" or p.suffix == ".pyc"], [])
        self.assertTrue((staged / "skills" / "setup" / "SKILL.md").is_file())
        self.assertTrue((staged / "hooks" / "hooks.json").is_file())
        self.assertTrue((staged / "agents" / "prior-art-researcher.md").is_file())
        manifest = json.loads((staged / ".claude-plugin" / "plugin.json").read_text(encoding="utf-8"))
        self.assertEqual(manifest["name"], "openspec-powers")
        for case in (out / "suite-plugin").iterdir():
            self.assertNotIn(REPO, _plugins(case))

    def test_plugin_paths_stage_agents(self):
        # The research step dispatches the plugin's own agent type, so the staged plugin must carry agents/.
        self.assertIn("agents", PLUGIN_PATHS)

    def test_staging_is_rebuilt_fresh(self):
        out = self.tmp / "out"
        (out / "openspec-powers").mkdir(parents=True)
        (out / "openspec-powers" / "stale.txt").write_text("x", encoding="utf-8")
        build_suite("plugin", out, REPO, self.tmp / "tools")
        self.assertFalse((out / "openspec-powers" / "stale.txt").exists())

    def test_scaffold_line(self):
        suite = build_suite("baseline", self.tmp / "out", REPO, self.tmp / "tools")
        line = (suite / "e1-impl" / "scaffold.sh").read_text(encoding="utf-8").strip().splitlines()
        self.assertEqual(
            line,
            ["exec bash %s/evaluation/scaffold.sh catalog-java add-item-cache full 1 %s" % (REPO, self.tmp / "tools")],
        )
        design = (suite / "e1-design" / "scaffold.sh").read_text(encoding="utf-8")
        self.assertIn("catalog-java - - 0 ", design)

    def test_suite_copies_seeded_change_for_design_case(self):
        seeded = dataclasses.replace(case_by_name("e1-design"), seed=True)
        with mock.patch("osp_eval.suite.CASES", (seeded,)):
            suite = build_suite("plugin", self.tmp / "out", REPO, self.tmp / "tools")
        line = (suite / "e1-design" / "scaffold.sh").read_text(encoding="utf-8")
        self.assertIn(" catalog-java add-item-cache - 0 ", line)

    def test_build_openspec_plugin(self):
        if shutil.which("openspec") is None:
            self.skipTest("openspec is not installed")
        dest = self.tmp / "openspec-skills"
        version = build_openspec_plugin(dest)
        expected = subprocess.run(["openspec", "--version"], capture_output=True, text=True).stdout.strip()
        self.assertEqual(version, expected)
        manifest = json.loads((dest / ".claude-plugin" / "plugin.json").read_text(encoding="utf-8"))
        self.assertEqual(manifest, {"name": "openspec-skills", "version": expected})
        self.assertTrue((dest / "skills" / "openspec-propose" / "SKILL.md").is_file())
        self.assertTrue((dest / "skills" / "openspec-apply-change" / "SKILL.md").is_file())


class ScaffoldTest(unittest.TestCase):
    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp()).resolve()
        self.addCleanup(shutil.rmtree, str(self.tmp), True)
        self.tools = self.tmp / "tools"
        self.jar = self.tools / "m2" / "org" / "mockito" / "mockito-core" / "5.17.0" / "mockito-core-5.17.0.jar"
        self.jar.parent.mkdir(parents=True)
        self.jar.write_bytes(b"")
        (self.jar.parent / "mockito-core-5.17.0-sources.jar").write_bytes(b"")
        self.suite = build_suite("baseline", self.tmp / "out", REPO, self.tools)

    def _scaffold(self, name: str) -> Path:
        ws = self.tmp / ("ws-" + name)
        ws.mkdir()
        self.home = self.tmp / ("home-" + name)
        self.home.mkdir()
        done = subprocess.run(
            ["bash", str(self.suite / name / "scaffold.sh")], cwd=str(ws), capture_output=True, text=True,
            env=dict(os.environ, HOME=str(self.home)),
        )
        self.assertEqual(done.returncode, 0, done.stderr)
        return ws

    def _git(self, ws, *args):
        return subprocess.run(["git", *args], cwd=str(ws), capture_output=True, text=True).stdout

    def test_scaffold_impl_case(self):
        ws = self._scaffold("e1-impl")
        self.assertEqual(len(self._git(ws, "log", "--oneline").splitlines()), 1)
        self.assertEqual(self._git(ws, "status", "--porcelain"), "")
        self.assertTrue((ws / "openspec" / "changes" / "add-item-cache" / "design.md").is_file())
        self.assertIn(str(self.tools / "m2"), (ws / ".mvn" / "maven.config").read_text(encoding="utf-8"))
        # The Kotlin compile daemon writes under the real user's ~/Library and binds a port; the run's OS sandbox
        # allows neither, so the build compiles in process.
        self.assertIn("-Dkotlin.compiler.daemon=false",
                      (ws / ".mvn" / "maven.config").read_text(encoding="utf-8").splitlines())
        self.assertFalse((ws / "target").exists())
        self.assertEqual((self.home / ".mavenrc").read_text(encoding="utf-8").splitlines(), [
            "export JAVA_HOME=%s/jdk" % self.tools,
            'export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-javaagent:%s -Djava.io.tmpdir=$TMPDIR"' % self.jar,
        ])

        status = subprocess.run(
            ["python3", str(REPO / "scripts" / "osp_cli.py"), "approval-status", "openspec/changes/add-item-cache"],
            cwd=str(ws), capture_output=True, text=True,
        )
        self.assertEqual(status.returncode, 0, status.stderr)
        self.assertEqual(status.stdout.strip(), "fresh")
        state = json.loads((ws / ".openspec-powers" / "state.json").read_text(encoding="utf-8"))
        self.assertEqual((state["change"], state["path"]), ("add-item-cache", "full"))

    def test_scaffold_fails_without_mockito_jar(self):
        self.jar.unlink()
        (self.jar.parent / "mockito-core-5.17.0-sources.jar").unlink()
        ws = self.tmp / "ws-nojar"
        ws.mkdir()
        done = subprocess.run(["bash", str(self.suite / "e1-impl" / "scaffold.sh")], cwd=str(ws), capture_output=True,
                              text=True, env=dict(os.environ, HOME=str(self.tmp)))
        self.assertNotEqual(done.returncode, 0)
        self.assertIn("mockito-core", done.stderr)

    def test_scaffold_refuses_an_existing_mavenrc(self):
        ws = self.tmp / "ws-rc"
        ws.mkdir()
        home = self.tmp / "home-rc"
        home.mkdir()
        (home / ".mavenrc").write_text("export MINE=1\n", encoding="utf-8")
        done = subprocess.run(["bash", str(self.suite / "e1-impl" / "scaffold.sh")], cwd=str(ws), capture_output=True,
                              text=True, env=dict(os.environ, HOME=str(home)))
        self.assertEqual(done.returncode, 1)
        self.assertIn(".mavenrc", done.stderr)
        self.assertEqual((home / ".mavenrc").read_text(encoding="utf-8"), "export MINE=1\n")
        self.assertFalse((ws / ".git").exists())

    def test_scaffold_light_case_is_not_approved(self):
        ws = self._scaffold("e3-impl")
        state = json.loads((ws / ".openspec-powers" / "state.json").read_text(encoding="utf-8"))
        self.assertEqual((state["change"], state["path"]), ("fix-csv-amount-format", "light"))
        self.assertFalse(list((ws / ".openspec-powers").glob("*approved*")))

    def test_scaffold_seeded_design_case(self):
        ws = self._scaffold("e1-review")
        change = ws / "openspec" / "changes" / "cache-item-reads"
        self.assertTrue((change / "design.md").is_file())
        self.assertFalse((change / "tasks.md").exists())
        self.assertFalse((ws / ".openspec-powers").exists())
        self.assertEqual(self._git(ws, "status", "--porcelain"), "")

    def test_scaffold_design_case(self):
        ws = self._scaffold("e1-design")
        self.assertFalse((ws / "openspec" / "changes").exists())
        self.assertFalse((ws / ".openspec-powers").exists())
        self.assertTrue((ws / "pom.xml").is_file())
        self.assertEqual(self._git(ws, "status", "--porcelain"), "")


if __name__ == "__main__":
    unittest.main()
