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


if __name__ == "__main__":
    unittest.main()


CHANGE = REPO_ROOT / "skills" / "change"
CHANGE_FILES = ("SKILL.md", "full-path.md", "light-path.md", "builder-check.md")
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

    def test_change_skill_leaves_the_gate_to_3b(self):
        for name in CHANGE_FILES:
            self.assertNotIn("set-current", self.read(name), name)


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
