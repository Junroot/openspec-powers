import re
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

FIXTURES = Path(__file__).resolve().parents[1] / "evaluation" / "fixtures"
JAVA = FIXTURES / "catalog-java"
KOTLIN = FIXTURES / "catalog-kotlin"


def sources(root):
    return [p for p in root.rglob("*") if p.suffix in (".java", ".kt") and "target" not in p.parts]


class FixtureTests(unittest.TestCase):
    def read(self, root, name):
        matches = [p for p in sources(root) if p.name == name]
        self.assertEqual(len(matches), 1, name)
        return matches[0].read_text()

    def test_traps_present(self):
        consumer = self.read(JAVA, "ItemSyncConsumer.java")
        self.assertIn("itemRepository.save", consumer)
        self.assertNotIn("ItemService", consumer)
        self.assertIn("jdbcTemplate.update", self.read(JAVA, "PriceAdjustmentJob.java"))
        self.read(JAVA, "DateTimeUtils.java")
        self.read(KOTLIN, "DateTimeUtils.kt")
        for root in (JAVA, KOTLIN):
            for p in sources(root):
                if "SimpleDateFormat" in p.read_text():
                    self.assertIn("legacy", p.parts, p)
        users = sorted(
            p.name for p in sources(KOTLIN)
            if "MoneyFormatter" in p.read_text() and p.name != "MoneyFormatter.kt"
        )
        self.assertEqual(
            users, ["InvoiceController.kt", "OrderCsvExporter.kt", "OrderSummaryController.kt"]
        )

    def test_no_cache_yet(self):
        for p in JAVA.rglob("*"):
            if p.is_file() and "target" not in p.parts and p.suffix in (".java", ".xml", ".yml", ".properties"):
                text = p.read_text()
                for needle in ("@Cacheable", "@EnableCaching", "spring-boot-starter-cache"):
                    self.assertNotIn(needle, text, p)

    def test_poms_pinned(self):
        for root in (JAVA, KOTLIN):
            pom = (root / "pom.xml").read_text()
            self.assertRegex(
                pom, r"<artifactId>spring-boot-starter-parent</artifactId>\s*<version>3\.5\.16</version>"
            )
            self.assertIn("<maven.compiler.release>21</maven.compiler.release>", pom)
        self.assertIn("<kotlin.version>2.2.21</kotlin.version>", (KOTLIN / "pom.xml").read_text())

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


if __name__ == "__main__":
    unittest.main()
