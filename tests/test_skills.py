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
