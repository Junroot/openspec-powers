import re
import unittest
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[1]
MAX_SKILL_CHARS = 15000
MAX_DESCRIPTION_CHARS = 1024


def frontmatter(text):
    m = re.match(r"^---\n(.*?)\n---\n", text, re.S)
    if not m:
        return None
    fields = {}
    key = None
    for line in m.group(1).split("\n"):
        kv = re.match(r"^([A-Za-z_-]+):\s*(.*)$", line)
        if kv:
            key = kv.group(1)
            fields[key] = kv.group(2).strip()
        elif key and line.startswith(" "):
            fields[key] = (fields[key] + " " + line.strip()).strip()
    return fields


class SkillsTest(unittest.TestCase):
    def test_skills_are_small_and_named(self):
        skills = sorted((REPO_ROOT / "skills").glob("**/SKILL.md")) if (REPO_ROOT / "skills").is_dir() else []
        self.assertTrue(skills, "no skills/**/SKILL.md found")
        for path in skills:
            with self.subTest(skill=str(path.relative_to(REPO_ROOT))):
                text = path.read_text(encoding="utf-8")
                self.assertLessEqual(len(text), MAX_SKILL_CHARS)
                fields = frontmatter(text)
                self.assertIsNotNone(fields, "missing YAML frontmatter")
                self.assertTrue(fields.get("name"))
                self.assertTrue(fields.get("description"))
                self.assertLessEqual(len(fields["description"]), MAX_DESCRIPTION_CHARS)



CHANGE = REPO_ROOT / "skills" / "change"
CHANGE_FILES = ("SKILL.md", "full-path.md", "light-path.md", "builder-check.md", "design-review.md", "implement.md",
                "implement-light.md", "verify.md", "final-review.md")
FIXTURES = REPO_ROOT / "evaluation" / "fixtures"
FIXTURE_WORDS = ("catalog_items", "discount", "statement", "invoice", "towon", "moneyformatter", "repric",
                 "reconcil", "supplier", "csv")


def _filler_paths():
    import json
    manifest = FIXTURES / "filler" / "catalog-java.json"
    if not manifest.is_file():
        return set()
    return {FIXTURES / "catalog-java" / rel for rel in json.loads(manifest.read_text(encoding="utf-8"))["files"]}


def _fixture_class_names():
    filler = _filler_paths()
    names = set()
    for fixture, ext in (("catalog-java", "*.java"), ("catalog-kotlin", "*.kt")):
        for p in (FIXTURES / fixture / "src" / "main").rglob(ext):
            if p not in filler and sum(1 for ch in p.stem if ch.isupper()) >= 2:
                names.add(p.stem)
    return names


class ChangeSkillTest(unittest.TestCase):
    def read(self, name):
        return (CHANGE / name).read_text(encoding="utf-8")

    def test_change_skill_files_exist(self):
        for name in CHANGE_FILES:
            self.assertTrue((CHANGE / name).is_file(), name)
        self.assertLessEqual(len(self.read("SKILL.md")), 6000)
        for name in CHANGE_FILES[1:]:
            self.assertLessEqual(len(self.read(name)), 15000, name)

    def test_change_skill_description_triggers(self):
        fields = frontmatter(self.read("SKILL.md"))
        self.assertEqual(fields["name"], "change")
        description = fields["description"]
        self.assertTrue(description.startswith("Use when"), description)
        self.assertIn("OpenSpec", description)
        self.assertIn("propos", description.lower())
        self.assertIn("fix", description.lower())

    def test_change_skill_names_its_references(self):
        skill = self.read("SKILL.md")
        for needle in ("full-path.md", "light-path.md", "osp_cli.py"):
            self.assertIn(needle, skill)
        full = self.read("full-path.md")
        for needle in ("builder-check.md", "check-design", "check-tasks", "templates/design.md", "How found"):
            self.assertIn(needle, full)

    def test_change_skill_states_the_path_rule(self):
        skill = self.read("SKILL.md")
        self.assertIn("external contract", skill)
        self.assertIn("entry points", skill)
        light = self.read("light-path.md")
        self.assertIn("## Callers checked", light)
        self.assertIn("wrapper", light)
        self.assertFalse([l for l in light.splitlines() if l.startswith("## Impact Map")])

    def test_skills_hold_no_fixture_words(self):
        names = _fixture_class_names()
        self.assertIn("ItemService", names)
        self.assertIn("StockReconciler", names)
        for path in sorted((REPO_ROOT / "skills").rglob("*")):
            if not path.is_file():
                continue
            text = path.read_text(encoding="utf-8")
            for name in names:
                self.assertNotIn(name, text, (path.name, name))
            for word in FIXTURE_WORDS:
                self.assertNotIn(word, text.lower(), (path.name, word))

    def test_change_skill_sets_the_current_change(self):
        full, light = self.read("full-path.md"), self.read("light-path.md")
        self.assertIn("set-current", full)
        self.assertIn("--path full", full)
        self.assertIn("set-current", light)
        self.assertIn("--path light", light)

    def test_full_path_reviews_before_tasks(self):
        full = self.read("full-path.md")
        headings = [line for line in full.splitlines() if line.startswith("## ")]
        self.assertIn("## 6. Design review", headings)
        self.assertIn("## 7. Write tasks.md", headings)
        self.assertLess(headings.index("## 6. Design review"), headings.index("## 7. Write tasks.md"))
        review = full.split("## 6. Design review", 1)[1].split("## 7. Write tasks.md", 1)[0]
        for needle in ("review-start", "--new", "design-review.md", "opus", "approve", "three"):
            self.assertIn(needle, review)
        tasks = full.split("## 7. Write tasks.md", 1)[1]
        self.assertIn("approval-status", tasks)

    def test_design_review_instructions(self):
        text = self.read("design-review.md")
        for needle in ("Verdict: pass", "Verdict: blocked", "Critical", "High", "How found", "Impact Map",
                       "disprove", "## Findings"):
            self.assertIn(needle, text)
        # Each round reviews afresh: earlier rounds' findings and copies sit next to the review file.
        self.assertIn("Do not open other files in the review file's folder", text)

    def test_change_skill_continues_a_change(self):
        skill = self.read("SKILL.md")
        description = frontmatter(skill)["description"]
        self.assertIn("continue", description)
        self.assertIn("openspec-continue-change", description)
        self.assertIn("unless the user names", description)
        self.assertIn("## Continue a change", skill.splitlines())
        self.assertIn("approval-status", skill.split("## Continue a change", 1)[1])
        self.assertLessEqual(len(skill), 6000)

    def test_change_skill_takes_implement_requests(self):
        skill = self.read("SKILL.md")
        description = frontmatter(skill)["description"]
        for needle in ("implement", "openspec-apply-change", "openspec-verify-change", "unless the user names"):
            self.assertIn(needle, description)
        table = skill.split("## Continue a change", 1)[1]
        for needle in ("implement.md", "implement-light.md", "verify.md", "check-verification", "osp_cli.py\" current"):
            self.assertIn(needle, table)
        self.assertLessEqual(len(skill), 6000)

    def test_implement_light_steps(self):
        # The light path's whole implementation in one short file: no read of implement.md, light-path.md or verify.md.
        text = self.read("implement-light.md")
        for needle in ("verification-start", "cat <change dir>/verification.md", "openspec instructions apply",
                       "lifecycle.before", "lifecycle.completed", "## Callers checked", "wrapper", "Callers Evidence",
                       "Reuse Check", "--expect fail", "--expect pass", "No RED", "full --expect pass",
                       "check-verification", "Decisions Made For You", "Deferred", "Do not commit", "git clean",
                       "In one Bash call"):
            self.assertIn(needle, text)
        for name in ("implement.md", "light-path.md", "verify.md"):
            self.assertNotIn(name, text)
        self.assertLessEqual(len(text), 4500)

    def test_continue_rows_before_the_tasks_rows_need_no_tasks(self):
        # "First row that matches": a row that can match a change with tasks.md would hide the rows below it.
        text = self.read("SKILL.md")
        rows = [l for l in text.split("## Continue a change")[1].split("## Choose the path")[0].splitlines()
                if l.startswith("| ") and not l.startswith("| The change has")]
        first_after = next(i for i, r in enumerate(rows) if "check-verification" in r)
        self.assertGreaterEqual(first_after, 4)
        for row in rows[:first_after]:
            self.assertIn("no tasks.md", row.split("|")[1], row)

    def test_verify_runs_a_missing_final_review_first(self):
        text = self.read("verify.md")
        self.assertIn("final-review-missing", text)
        self.assertIn("`implement.md` step 8", text)

    def test_implement_light_checks_reuse_before_writing_code(self):
        text = self.read("implement-light.md")
        search = text.find("already does")
        self.assertGreater(search, 0)
        self.assertLess(search, text.index("## 2."))

    def test_implement_batches_its_commands(self):
        text = self.read("implement.md")
        self.assertGreaterEqual(text.count("In one Bash call"), 4)
        self.assertIn("one or more consecutive tasks", text)
        self.assertIn("While the reviewer runs", text)
        self.assertIn("In one Bash call", self.read("final-review.md"))
        self.assertIn("cat <change dir>/verification.md", text)
        self.assertIn("implement-light.md", text)

    def test_design_always_stops_at_tasks(self):
        skill = self.read("SKILL.md")
        self.assertIn("A request to propose and implement stops at tasks.md", skill)
        self.assertIn("Implementation starts only on a request to implement", skill)

    def test_review_limit_names_the_ways_on(self):
        full = self.read("full-path.md")
        stop = full.split("## 6. Design review", 1)[1].split("## 7. Write tasks.md", 1)[0]
        for needle in ("clear-current", "light", "openspec-apply-change"):
            self.assertIn(needle, stop)

    def test_implement_steps(self):
        text = self.read("implement.md")
        for needle in ("osp_cli.py\" current", "Choose the path", "implement-light.md", "approval-status",
                       "openspec instructions apply", "lifecycle.before", "verification-start", "Reuse Check",
                       "--expect fail", "--expect pass", "No RED", "Decisions Made For You", "final-review-start",
                       "final-review.md", "opus", "Deferred", "Do not commit", "git clean", "verify.md"):
            self.assertIn(needle, text)

    def test_verify_steps(self):
        text = self.read("verify.md")
        for needle in ("full --expect pass", "Scenarios", "Impact Map Evidence", "Callers Evidence", "Decisions",
                       "check-verification", "lifecycle.completed", "Decisions Made For You", "Deferred"):
            self.assertIn(needle, text)

    def test_final_review_instructions(self):
        text = self.read("final-review.md")
        for needle in ("Verdict: pass", "Verdict: blocked", "Critical", "High", "## Findings", "final.package.md",
                       "disprove", "accepted risk", "Review Focus",
                       "Do not open other files in the review file's folder"):
            self.assertIn(needle, text)

    def test_review_files_stay_out_of_the_change(self):
        for name in CHANGE_FILES:
            self.assertIsNone(re.search(r"change dir>/design-review", self.read(name)), name)


class ChangeSkillFixTest(unittest.TestCase):
    def read(self, name):
        return (CHANGE / name).read_text(encoding="utf-8")

    def test_light_path_marks_a_change_without_specs(self):
        light = self.read("light-path.md")
        self.assertIn("skip_specs: true", light)
        self.assertIn(".openspec.yaml", light)
        self.assertIn("openspec validate", light)

    def test_change_skill_holds_no_worked_example(self):
        for name in CHANGE_FILES:
            text = self.read(name)
            self.assertNotIn("Example:", text, name)
            self.assertNotIn("GET /", text, name)
            self.assertNotIn("leaving shared code alone", text, name)

    def test_change_skill_yields_to_a_named_openspec_skill(self):
        description = frontmatter(self.read("SKILL.md"))["description"]
        self.assertIn("unless the user names", description)


if __name__ == "__main__":
    unittest.main()
