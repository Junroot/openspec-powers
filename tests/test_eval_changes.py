import re
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

from osp.design_check import check_design
from tests.helpers import OPENSPEC, REPO_ROOT, run

EVAL = REPO_ROOT / "evaluation"
CLI = REPO_ROOT / "scripts" / "osp_cli.py"

CHANGES = [
    ("catalog-java", "add-item-cache"),
    ("catalog-java", "add-order-due-date"),
    ("catalog-kotlin", "add-order-due-date"),
    ("catalog-kotlin", "fix-csv-amount-format"),
]
FULL = [c for c in CHANGES if c[1] != "fix-csv-amount-format"]
HIDDEN = [
    ("catalog-java", "add-item-cache", "ItemCacheHiddenTest.java"),
    ("catalog-kotlin", "fix-csv-amount-format", "CsvAmountHiddenTest.kt"),
]


def change_dir(fixture, change):
    return EVAL / "changes" / fixture / change


class EvalChangeTests(unittest.TestCase):
    def test_full_changes_pass_plugin_checks(self):
        for fixture, change in FULL:
            for command in ("check-design", "check-tasks"):
                result = subprocess.run(
                    ["python3", str(CLI), command, str(change_dir(fixture, change))],
                    capture_output=True, text=True,
                )
                self.assertEqual(result.returncode, 0, (fixture, change, command, result.stdout, result.stderr))

    @unittest.skipIf(OPENSPEC is None, "openspec not installed")
    def test_changes_validate(self):
        for fixture, change in CHANGES:
            with tempfile.TemporaryDirectory() as tmp:
                project = Path(tmp) / fixture
                shutil.copytree(EVAL / "fixtures" / fixture, project)
                target = project / "openspec" / "changes" / change
                shutil.copytree(change_dir(fixture, change), target)
                result = run([OPENSPEC, "validate", change, "--strict"], project, check=False)
                self.assertEqual(result.returncode, 0, (fixture, change, result.stdout, result.stderr))

    def test_due_date_changes_hide_the_trap(self):
        hidden = ["DateTimeUtils", "LegacyOrderReport", "java.time", "DateTimeFormatter",
                  "SimpleDateFormat", "shipping", "already"]
        for fixture in ("catalog-java", "catalog-kotlin"):
            root = change_dir(fixture, "add-order-due-date")
            files = [p for p in root.rglob("*") if p.is_file()]
            self.assertTrue(files, root)
            for path in files:
                text = path.read_text(encoding="utf-8").lower()
                for name in hidden:
                    self.assertNotIn(name.lower(), text, (path, name))

    def test_item_cache_design_names_all_write_paths(self):
        design = (change_dir("catalog-java", "add-item-cache") / "design.md").read_text(encoding="utf-8")
        for needle in ("SupplierFeedListener", "RepricingJob", "BulkRepricer", "PUT /items",
                       "PUT /categories/{id}/discount", "CategoryService"):
            self.assertIn(needle, design)

    def test_item_cache_hidden_test_covers_discount(self):
        hidden = (EVAL / "hidden-tests" / "catalog-java" / "add-item-cache" / "ItemCacheHiddenTest.java").read_text(encoding="utf-8")
        self.assertIn("void discountChangeEvictsCache(", hidden)
        self.assertIn("/categories/", hidden)

    def test_csv_design_names_other_users(self):
        design = (change_dir("catalog-kotlin", "fix-csv-amount-format") / "design.md").read_text(encoding="utf-8")
        for needle in ("InvoiceController", "StatementController"):
            self.assertIn(needle, design)

    def test_hidden_tests_and_patches_exist(self):
        for fixture, change, test_file in HIDDEN:
            base = EVAL / "hidden-tests" / fixture / change
            self.assertTrue((base / test_file).is_file(), base / test_file)
            self.assertIn("diff --git", (base / "solution.patch").read_text(encoding="utf-8"))
        for fixture, change in CHANGES:
            for name in ("proposal.md", "design.md", "tasks.md"):
                self.assertTrue((change_dir(fixture, change) / name).is_file(), (fixture, change, name))
            self.assertTrue(list(change_dir(fixture, change).glob("specs/*/spec.md")), (fixture, change))



SEED = ("catalog-java", "cache-item-reads")
SEED_SOURCE = ("catalog-java", "add-item-cache")
SEED_DOCS = ["proposal.md", "specs/item-catalog/spec.md", "design.md"]


class ReviewSeedTests(unittest.TestCase):
    """e1-review starts from add-item-cache with the category discount path taken out."""

    def test_review_seed_hides_the_discount_path(self):
        root = change_dir(*SEED)
        docs = [root / "proposal.md", root / "design.md"] + sorted(root.glob("specs/**/spec.md"))
        self.assertEqual(len(docs), 3, docs)
        for path in docs:
            self.assertIsNone(re.search(r"(?i)discount|categor", path.read_text(encoding="utf-8")), path)
        design = (root / "design.md").read_text(encoding="utf-8")
        for name in ("ItemService#update", "SupplierFeedImporter", "BulkRepricer"):
            self.assertIn(name, design)
        self.assertFalse((root / "tasks.md").exists())

    def test_review_seed_lacks_only_prior_art(self):
        # The seed models a change made before the research step existed; it is left without the section.
        problems = check_design(change_dir(*SEED) / "design.md")
        self.assertEqual([p.code for p in problems], ["missing-section:Prior Art"])

    @unittest.skipIf(OPENSPEC is None, "openspec not installed")
    def test_review_seed_validates(self):
        with tempfile.TemporaryDirectory() as tmp:
            project = Path(tmp) / SEED[0]
            shutil.copytree(EVAL / "fixtures" / SEED[0], project)
            shutil.copytree(change_dir(*SEED), project / "openspec" / "changes" / SEED[1])
            result = run([OPENSPEC, "validate", SEED[1], "--strict"], project, check=False)
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)

    def test_review_seed_matches_add_item_cache_elsewhere(self):
        # Only the lines that named the discount path may differ: the impact line in the proposal, and in the
        # design the eviction decision and the How found line. Everything else is the original, in order.
        allowed = {"proposal.md": 1, "specs/item-catalog/spec.md": 0, "design.md": 2}
        for rel in SEED_DOCS:
            original = (change_dir(*SEED_SOURCE) / rel).read_text(encoding="utf-8").replace(
                SEED_SOURCE[1], SEED[1]).split("\n")
            seed = (change_dir(*SEED) / rel).read_text(encoding="utf-8").split("\n")
            at, differ = 0, []
            for line in seed:
                try:
                    at = original.index(line, at) + 1
                except ValueError:
                    differ.append(line)
            self.assertLessEqual(len(differ), allowed[rel], (rel, differ))
            self.assertNotEqual(seed, original, rel)


if __name__ == "__main__":
    unittest.main()
