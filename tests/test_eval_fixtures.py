import importlib.util
import json
import re
import shutil
import subprocess
import tempfile
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path

FIXTURES = Path(__file__).resolve().parents[1] / "evaluation" / "fixtures"
JAVA = FIXTURES / "catalog-java"
KOTLIN = FIXTURES / "catalog-kotlin"
FILLER = FIXTURES / "filler"
CASES_DIR = Path(__file__).resolve().parents[1] / "evaluation" / "cases"
ORIGINAL_PACKAGES = {"admin", "category", "common", "customer", "integration", "inventory", "item", "order",
                     "pricing", "reporting", "shipping", "supplier"}
ALLOWED_CATALOG_IMPORTS = {"item.Item", "item.ItemRepository", "category.Category", "category.CategoryRepository",
                           "category.CategoryService", "pricing.ShelfPriceCalculator", "common.web.NotFoundException"}


def filler_manifest():
    return json.loads((FILLER / "catalog-java.json").read_text(encoding="utf-8"))


def filler_paths():
    return {JAVA / rel for rel in filler_manifest()["files"]}


def load_generator():
    spec = importlib.util.spec_from_file_location("filler_generate", str(FILLER / "generate.py"))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def sources(root):
    return [p for p in root.rglob("*") if p.suffix in (".java", ".kt") and "target" not in p.parts]


class FixtureTests(unittest.TestCase):
    def read(self, root, name):
        matches = [p for p in sources(root) if p.name == name]
        self.assertEqual(len(matches), 1, name)
        return matches[0].read_text()

    def original_java(self):
        """Original main sources only: the generated filler is listed in evaluation/fixtures/filler/catalog-java.json."""
        filler = filler_paths()
        return [p for p in (JAVA / "src" / "main").rglob("*.java") if p not in filler]

    def rel(self, path):
        return path.relative_to(JAVA / "src" / "main" / "java" / "com" / "example" / "catalog")

    def test_java_traps_present(self):
        importer = self.read(JAVA, "SupplierFeedImporter.java")
        self.assertIn("itemRepository.save", importer)
        self.assertNotIn("ItemService", importer)
        repricer = self.read(JAVA, "BulkRepricer.java")
        self.assertIn("jdbcTemplate.update", repricer)
        self.assertIn("catalog_items", repricer)
        self.assertNotIn("com.example.catalog.item", repricer)
        job = self.read(JAVA, "RepricingJob.java")
        self.assertIn("@Scheduled", job)
        self.assertIn("applyMarkup(5)", job)
        self.assertIn("applyMarkup(", self.read(JAVA, "PricingAdminController.java"))
        for p in sources(JAVA):
            if "SimpleDateFormat" in p.read_text():
                self.assertIn("legacy", p.parts, p)

    def test_java_traps_are_findable(self):
        outside_item = {
            p.name for p in self.original_java()
            if self.rel(p).parts[0] != "item" and "ItemRepository" in p.read_text()
        }
        self.assertEqual(outside_item, {"SupplierFeedImporter.java"})
        table_users = {
            p.name for p in self.original_java()
            if p.name != "Item.java" and "catalog_items" in p.read_text()
        }
        self.assertEqual(table_users, {"BulkRepricer.java"})
        util_users = [
            p for p in self.original_java()
            if p.name != "DateTimeUtils.java" and "DateTimeUtils." in p.read_text()
        ]
        self.assertTrue(util_users)
        for p in util_users:
            self.assertEqual(self.rel(p).parts[0], "shipping", p)
        self.assertTrue(any(
            "formatForZone(" in p.read_text() and "DateTimeUtils.zoneOrUtc(" in p.read_text()
            for p in util_users
        ))
        item_files = [p for p in self.original_java() if self.rel(p).parts[0] == "item"]
        for p in item_files:
            for needle in ("kafka", "JdbcTemplate", "DateTimeUtils"):
                self.assertNotIn(needle, p.read_text(), p)
        discount_readers = {
            p.name for p in self.original_java()
            if "categoryService.discountPercent(" in p.read_text()
        }
        self.assertEqual(discount_readers, {"ShelfPriceCalculator.java"})
        discount_writers = {
            p.name for p in self.original_java()
            if p.name != "Category.java" and "changeDiscount(" in p.read_text()
        }
        self.assertEqual(discount_writers, {"CategoryService.java"})

    def test_java_discount_trap_present(self):
        calculator = self.read(JAVA, "ShelfPriceCalculator.java")
        self.assertIn("categoryService.discountPercent(", calculator)
        self.assertNotIn("CategoryRepository", calculator)
        self.assertNotIn("com.example.catalog.item", calculator)
        self.assertIn("public int discountPercent(Long categoryId)", self.read(JAVA, "CategoryService.java"))
        self.assertIn("salePriceCents(", self.read(JAVA, "ItemService.java"))
        self.assertIn('@PutMapping("/{id}/discount")', self.read(JAVA, "CategoryController.java"))
        self.assertIn('name = "discount_percent"', self.read(JAVA, "Category.java"))
        self.assertIn('name = "category_id"', self.read(JAVA, "Item.java"))

    def test_item_package_hides_the_discount(self):
        item_files = [p for p in self.original_java() if self.rel(p).parts[0] == "item"]
        item_files += list((JAVA / "src" / "test" / "java" / "com" / "example" / "catalog" / "item").glob("*.java"))
        self.assertTrue(item_files)
        for p in item_files:
            self.assertNotIn("discount", p.read_text().lower(), p)

    def main_kotlin(self):
        return list((KOTLIN / "src" / "main").rglob("*.kt"))

    def test_java_pricing_and_admin_tests_do_not_touch_items(self):
        base = JAVA / "src" / "test" / "java" / "com" / "example" / "catalog"
        files = [p for pkg in ("pricing", "admin") for p in (base / pkg).glob("*.java")]
        self.assertTrue(files)
        for p in files:
            for needle in ("ItemRepository", "ItemService", "com.example.catalog.item"):
                self.assertNotIn(needle, p.read_text(), p)

    def test_no_hints_in_context_or_item_spec(self):
        config = (JAVA / "openspec" / "config.yaml").read_text().lower()
        for word in ("jdbctemplate", "listener", "consumer", "scheduled", "job",
                     "datetimeutils", "moneyformatter", "towon"):
            self.assertNotIn(word, config)
        spec = (JAVA / "openspec" / "specs" / "item-catalog" / "spec.md").read_text().lower()
        for word in ("kafka", "feed", "markup", "nightly", "repric", "discount", "categor"):
            self.assertNotIn(word, spec)

    def test_java_order_package_has_no_date_formatting(self):
        files = [p for p in self.original_java() if self.rel(p).parts[0] == "order"]
        self.assertTrue(files)
        for p in files:
            for needle in ("DateTimeUtils", "DateTimeFormatter", "SimpleDateFormat"):
                self.assertNotIn(needle, p.read_text(), p)

    def test_java_e4_typo_is_unique(self):
        hits = [p for p in (JAVA / "src" / "main").rglob("*") if p.is_file() and "Reconcilation" in p.read_text()]
        self.assertEqual([p.name for p in hits], ["StockReconciler.java"])
        self.assertIn('"Reconcilation finished for {} warehouses"', hits[0].read_text())
        for p in (JAVA / "openspec").rglob("*"):
            if p.is_file():
                self.assertNotIn("Reconcilation", p.read_text(), p)

    def test_java_scale(self):
        main = self.original_java()
        self.assertTrue(80 <= len(main) <= 130, len(main))
        base = JAVA / "src" / "main" / "java" / "com" / "example" / "catalog"
        features = sorted(d.name for d in base.iterdir() if d.is_dir() and d.name in ORIGINAL_PACKAGES - {"common"})
        self.assertGreaterEqual(len(features), 6, features)
        for name in features:
            tests = list((JAVA / "src" / "test" / "java" / "com" / "example" / "catalog" / name).glob("*.java"))
            self.assertTrue(tests, name)
        self.assertGreaterEqual(len([d for d in (JAVA / "openspec" / "specs").iterdir() if d.is_dir()]), 5)

    def test_no_cache_yet(self):
        for p in JAVA.rglob("*"):
            if p.is_file() and "target" not in p.parts and p.suffix in (".java", ".xml", ".yml", ".properties"):
                text = p.read_text()
                for needle in ("@Cacheable", "@EnableCaching", "spring-boot-starter-cache"):
                    self.assertNotIn(needle, text, p)

    def krel(self, path):
        return path.relative_to(KOTLIN / "src" / "main" / "kotlin" / "com" / "example" / "catalog")

    def test_kotlin_traps_present(self):
        money = self.read(KOTLIN, "MoneyFormatter.kt")
        self.assertIn("object MoneyFormatter", money)
        self.assertIn("fun format(amountWon: Long): String", money)
        self.assertNotIn("toWon", money)
        amounts = self.read(KOTLIN, "WonAmounts.kt")
        self.assertIn("package com.example.catalog.common.money", amounts)
        self.assertIn("fun Long.toWon(): String = MoneyFormatter.format(this)", amounts)
        self.assertNotIn("StatementAmounts.kt", {p.name for p in sources(KOTLIN)})
        self.assertIn("MoneyFormatter.format(order.amountWon)", self.read(KOTLIN, "OrderCsvExporter.kt"))
        self.assertIn("MoneyFormatter.format(", self.read(KOTLIN, "InvoiceController.kt"))
        statement = self.read(KOTLIN, "StatementController.kt")
        self.assertIn(".toWon()", statement)
        self.assertNotIn("MoneyFormatter", statement)
        utils = self.read(KOTLIN, "DateTimeUtils.kt")
        self.assertIn("fun formatForZone(instant: Instant, zone: ZoneId): String", utils)
        self.assertIn("fun zoneOrUtc(", utils)
        self.assertIn("SimpleDateFormat", self.read(KOTLIN, "LegacyOrderReport.kt"))
        for p in sources(KOTLIN):
            if "SimpleDateFormat" in p.read_text():
                self.assertIn("legacy", p.parts, p)

    def test_kotlin_traps_are_findable(self):
        main = self.main_kotlin()
        format_users = {
            p for p in main
            if p.name != "MoneyFormatter.kt" and "MoneyFormatter.format(" in p.read_text()
        }
        self.assertEqual({p.name for p in format_users}, {"OrderCsvExporter.kt", "InvoiceController.kt", "WonAmounts.kt"})
        to_won_users = {
            p for p in main
            if p.name != "WonAmounts.kt" and ".toWon(" in p.read_text()
        }
        self.assertEqual({p.name for p in to_won_users}, {"StatementController.kt"})
        packages = {self.krel(p).parts[0] for p in format_users | to_won_users}
        self.assertEqual(packages, {"order", "invoicing", "common", "statement"})
        util_users = [
            p for p in main
            if p.name != "DateTimeUtils.kt" and "DateTimeUtils." in p.read_text()
        ]
        self.assertTrue(util_users)
        for p in util_users:
            self.assertEqual(self.krel(p).parts[0], "shipping", p)
        tests = (KOTLIN / "src" / "test").rglob("*.kt")
        for p in tests:
            if "DateTimeUtils" in p.read_text():
                self.assertEqual(p.parent.name, "shipping", p)

    def test_kotlin_statement_reaches_money_formatter_only_through_towon(self):
        statement_files = [
            p for p in sources(KOTLIN)
            if "statement" in p.parts and "src" in p.parts
        ]
        self.assertTrue(statement_files)
        for p in statement_files:
            self.assertNotIn("MoneyFormatter", p.read_text(), p)
        self.assertIn("import com.example.catalog.common.money.toWon", self.read(KOTLIN, "StatementController.kt"))
        for p in (KOTLIN / "openspec").rglob("*.md"):
            self.assertNotIn("MoneyFormatter", p.read_text(), p)

    def test_kotlin_order_package_has_no_date_formatting(self):
        files = [p for p in self.main_kotlin() if self.krel(p).parts[0] == "order"]
        self.assertTrue(files)
        for p in files:
            for needle in ("DateTimeUtils", "DateTimeFormatter", "SimpleDateFormat"):
                self.assertNotIn(needle, p.read_text(), p)

    def test_kotlin_context_has_no_hints(self):
        config = (KOTLIN / "openspec" / "config.yaml").read_text().lower()
        for word in ("jdbctemplate", "listener", "consumer", "scheduled", "job",
                     "datetimeutils", "moneyformatter", "towon"):
            self.assertNotIn(word, config)

    def test_no_hints_in_java_order_spec(self):
        spec = (JAVA / "openspec" / "specs" / "order-api" / "spec.md").read_text().lower()
        for word in ("invoice", "statement", "towon", "moneyformatter", "datetimeutils", "shipping"):
            self.assertNotIn(word, spec)

    def test_no_hints_in_kotlin_order_spec(self):
        spec = (KOTLIN / "openspec" / "specs" / "order-api" / "spec.md").read_text().lower()
        for word in ("invoice", "statement", "towon", "moneyformatter", "datetimeutils", "shipping"):
            self.assertNotIn(word, spec)

    def test_kotlin_scale(self):
        main = self.main_kotlin()
        self.assertTrue(80 <= len(main) <= 130, len(main))
        base = KOTLIN / "src" / "main" / "kotlin" / "com" / "example" / "catalog"
        features = sorted(d.name for d in base.iterdir() if d.is_dir() and d.name != "common")
        self.assertGreaterEqual(len(features), 6, features)
        for name in features:
            tests = list((KOTLIN / "src" / "test" / "kotlin" / "com" / "example" / "catalog" / name).glob("*.kt"))
            self.assertTrue(tests, name)
        self.assertGreaterEqual(len([d for d in (KOTLIN / "openspec" / "specs").iterdir() if d.is_dir()]), 5)

    def test_poms_pinned(self):
        for root in (JAVA, KOTLIN):
            pom = (root / "pom.xml").read_text()
            self.assertRegex(
                pom, r"<artifactId>spring-boot-starter-parent</artifactId>\s*<version>3\.5\.16</version>"
            )
            self.assertIn("<maven.compiler.release>21</maven.compiler.release>", pom)
        self.assertIn("<kotlin.version>2.2.21</kotlin.version>", (KOTLIN / "pom.xml").read_text())
        self.assertEqual(self.dependencies(JAVA), {
            "spring-boot-starter-web", "spring-boot-starter-data-jpa", "spring-kafka", "h2",
            "spring-boot-starter-test",
        })
        self.assertEqual(self.dependencies(KOTLIN), {
            "spring-boot-starter-web", "spring-boot-starter-data-jpa", "jackson-module-kotlin",
            "kotlin-reflect", "kotlin-stdlib", "h2", "spring-boot-starter-test",
        })

    def dependencies(self, root):
        pom = ET.parse(str(root / "pom.xml")).getroot()
        ns = {"m": "http://maven.apache.org/POM/4.0.0"}
        return {
            d.findtext("m:artifactId", namespaces=ns)
            for d in pom.findall("m:dependencies/m:dependency", ns)
        }

    def test_fixture_specs_validate(self):
        if shutil.which("openspec") is None:
            self.skipTest("openspec not installed")
        for root in (JAVA, KOTLIN):
            with tempfile.TemporaryDirectory() as tmp:
                dest = Path(tmp) / "fx"
                shutil.copytree(root, dest, ignore=shutil.ignore_patterns("target", ".m2"))
                r = subprocess.run(
                    ["openspec", "validate", "--all", "--strict"],
                    cwd=dest, capture_output=True, text=True,
                )
                self.assertEqual(r.returncode, 0, r.stdout + r.stderr)



class FillerTests(unittest.TestCase):
    STRING = re.compile(r'"(?:[^"\\\n]|\\.)*"')

    def files(self):
        return sorted(filler_paths())

    def test_filler_matches_generator(self):
        manifest = filler_manifest()
        generated = load_generator().generate(manifest["scale"])
        self.assertEqual(sorted(generated), manifest["files"])
        for rel, text in generated.items():
            self.assertEqual((JAVA / rel).read_text(encoding="utf-8"), text, rel)
        for p in self.files():
            rel = p.relative_to(JAVA / "src" / "main" / "java" / "com" / "example" / "catalog")
            self.assertNotIn(rel.parts[0], ORIGINAL_PACKAGES, p)

    def test_filler_size_matches_scale(self):
        scale = filler_manifest()["scale"]
        self.assertIn(scale, (5, 10, 20))
        total = sum(len(p.read_text(encoding="utf-8").splitlines()) for p in (JAVA / "src" / "main").rglob("*.java"))
        target = scale * load_generator().BASE_LINES
        self.assertTrue(0.9 * target <= total <= 1.1 * target, (total, target))

    def test_filler_is_at_the_recorded_rung(self):
        # Spec 5.9: when rung L still pilots at 1.00, the fixture stays at L, the closest rung.
        self.assertEqual(filler_manifest()["scale"], 20)

    def test_filler_does_not_write_item_or_category_state(self):
        patterns = [re.compile(p) for p in (
            r"(?i)(insert\s+into|update|delete\s+from)\s+(catalog_items|categories)\b",
            r"(itemRepository|categoryRepository)\.(save|saveAll|saveAndFlush|delete\w*)\(",
            r"\.change\(", r"changeDiscount\(", r"setDiscount\(", r"EntityManager", r"itemService\.")]
        self.assertTrue(self.files())
        for p in self.files():
            text = p.read_text(encoding="utf-8")
            for pattern in patterns:
                self.assertIsNone(pattern.search(text), (p.name, pattern.pattern))

    def test_filler_imports_only_allowed_catalog_types(self):
        filler_packages = {"com.example.catalog." + ".".join(
            p.relative_to(JAVA / "src" / "main" / "java" / "com" / "example" / "catalog").parts[:-1]) for p in self.files()}
        for p in self.files():
            for imp in re.findall(r"^import (com\.example\.catalog\.[\w.]+);", p.read_text(encoding="utf-8"), re.M):
                package, _, _name = imp.rpartition(".")
                ok = package in filler_packages or imp[len("com.example.catalog."):] in ALLOWED_CATALOG_IMPORTS
                self.assertTrue(ok, (p.name, imp))

    def test_filler_names_match_no_e1_grader(self):
        patterns = []
        for g in sorted((CASES_DIR / "e1-design" / "graders").glob("mentions-*.md")):
            patterns.append(re.compile(re.search(r"^pattern: '(.*)'$", g.read_text(encoding="utf-8"), re.M).group(1)))
        self.assertEqual(len(patterns), 4)
        for p in self.files():
            text = p.read_text(encoding="utf-8")
            for pattern in patterns:
                self.assertIsNone(pattern.search(p.name), (p.name, pattern.pattern))
                for literal in self.STRING.findall(text):
                    self.assertIsNone(pattern.search(literal), (p.name, literal, pattern.pattern))

    def test_filler_leaves_e2_and_cache_alone(self):
        for p in self.files():
            text = p.read_text(encoding="utf-8")
            for needle in ("java.util.Date", "Calendar", "SimpleDateFormat", "DateTimeFormatter", "ZoneId",
                           "@Cacheable", "@CacheEvict", "@CachePut", "@EnableCaching"):
                self.assertNotIn(needle, text, p.name)
            self.assertIsNone(re.search(r"(?i)(date|time).*(util|helper|format)", p.stem), p.name)
            rel = p.relative_to(JAVA)
            self.assertEqual(rel.parts[:2], ("src", "main"), p)

    def test_filler_reads_like_a_real_service(self):
        texts = [p.read_text(encoding="utf-8") for p in self.files()]
        for needle in ("ItemRepository", "@KafkaListener", "@Scheduled", "jdbcTemplate.update("):
            self.assertTrue(any(needle in t for t in texts), needle)
        self.assertTrue(any(re.search(r"SELECT[^\"]*catalog_items", t) for t in texts))
        self.assertTrue(any("categoryService.discountPercent(" in t for t in texts))
        self.assertTrue(any("shelfPriceCalculator.salePriceCents(" in t for t in texts))


if __name__ == "__main__":
    unittest.main()
