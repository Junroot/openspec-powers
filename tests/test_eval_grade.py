import os
import shutil
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from osp_eval.cases import CaseSpec, case_by_name
from osp_eval.grade import _util_calls, date_check, date_check_ok, grade_workspace, run_hidden_test

REPO = Path(__file__).resolve().parents[1]
SPEC = case_by_name("e1-impl")
SUREFIRE = "<testsuite>%s</testsuite>"


def _write(path: Path, text: str = "") -> Path:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding="utf-8")
    return path


def _fake_mvn(cases="", log="", seen=None):
    """A fake mvn that writes a surefire report (when `cases` is given) and returns `log`."""
    def mvn(args, cwd, env):
        if seen is not None:
            seen.append((list(args), Path(cwd), dict(env), sorted(p.name for p in Path(cwd).iterdir())))
        if cases:
            _write(Path(cwd) / "target" / "surefire-reports" / "TEST-com.example.catalog.item.ItemCacheHiddenTest.xml", SUREFIRE % cases)
        return log
    return mvn


class HiddenTestGradingTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.ws = Path(tmp.name) / "ws"
        _write(self.ws / "pom.xml", "<project/>")
        _write(self.ws / "src" / "main" / "java" / "A.java", "class A {}")
        self.tool = Path(tmp.name) / "tool"

    def test_hidden_test_all_pass(self):
        mvn = _fake_mvn('<testcase name="a"/><testcase name="b"/>')
        result = run_hidden_test(self.ws, SPEC, REPO, self.tool, mvn=mvn)
        self.assertEqual(result.status, "passed")
        self.assertEqual(result.tests, {"a": True, "b": True})

    def test_hidden_test_assertion_failure(self):
        mvn = _fake_mvn('<testcase name="a"/><testcase name="b"><failure message="x"/></testcase>')
        result = run_hidden_test(self.ws, SPEC, REPO, self.tool, mvn=mvn)
        self.assertEqual(result.status, "failed")
        self.assertEqual(result.tests, {"a": True, "b": False})

    def test_compile_error_recorded(self):
        for marker in ("COMPILATION ERROR", "Compilation failure"):
            result = run_hidden_test(self.ws, SPEC, REPO, self.tool, mvn=_fake_mvn(log="[ERROR] " + marker + " :"))
            self.assertEqual(result.status, "compile_error")
            self.assertEqual(result.tests, {})
            self.assertIn(marker, result.log_tail)

    def test_no_report_and_no_compile_error_is_error(self):
        result = run_hidden_test(self.ws, SPEC, REPO, self.tool, mvn=_fake_mvn(log="BUILD FAILURE"))
        self.assertEqual(result.status, "error")

    def test_workspace_copy_excludes_build_config(self):
        for name in (".mvn", ".m2", "target", ".git"):
            _write(self.ws / name / "junk.txt", "x")
        _write(self.ws / "notes.txt", "x")
        seen = []
        run_hidden_test(self.ws, SPEC, REPO, self.tool, mvn=_fake_mvn('<testcase name="a"/>', seen=seen))
        args, cwd, env, top = seen[0]
        self.assertEqual(top, ["pom.xml", "src"])
        self.assertEqual(env["JAVA_HOME"], str(self.tool / "jdk"))
        self.assertIn("-o", args)
        self.assertIn("-Dtest=ItemCacheHiddenTest", args)
        self.assertIn("-Dmaven.repo.local.tail=%s" % (self.tool / "m2"), args)
        self.assertIn("-Dmaven.repo.local=%s" % (cwd / ".m2"), args)

    def test_hidden_test_lands_under_its_package(self):
        placed = []

        def mvn(args, cwd, env):
            placed.extend(p.relative_to(cwd).as_posix() for p in Path(cwd).rglob("*HiddenTest.*"))
            return ""
        run_hidden_test(self.ws, SPEC, REPO, self.tool, mvn=mvn)
        self.assertEqual(placed, ["src/test/java/com/example/catalog/item/ItemCacheHiddenTest.java"])
        placed.clear()
        run_hidden_test(self.ws, case_by_name("e3-impl"), REPO, self.tool, mvn=mvn)
        self.assertEqual(placed, ["src/test/kotlin/com/example/catalog/order/CsvAmountHiddenTest.kt"])

    def test_symlinks_are_not_followed_and_dangling_links_do_not_crash(self):
        secret = _write(self.ws.parent / "outside.txt", "SECRET")
        os.symlink(str(secret), str(self.ws / "src" / "main" / "java" / "Leak.java"))
        os.symlink(str(self.ws.parent / "missing"), str(self.ws / "src" / "main" / "java" / "Dangling.java"))
        os.symlink(str(self.ws.parent), str(self.ws / "src" / "loop"))
        copied = []

        def mvn(args, cwd, env):
            copied.extend(p.relative_to(cwd).as_posix() for p in Path(cwd).rglob("*") if p.is_file() or p.is_symlink())
            return ""
        result = run_hidden_test(self.ws, SPEC, REPO, self.tool, mvn=mvn)
        self.assertEqual(result.status, "error")
        self.assertIn("src/main/java/A.java", copied)
        for name in ("Leak.java", "Dangling.java", "loop"):
            self.assertFalse([c for c in copied if name in c], name)

    def test_symlinked_pom_is_skipped(self):
        (self.ws / "pom.xml").unlink()
        os.symlink(str(_write(self.ws.parent / "other.xml", "<x/>")), str(self.ws / "pom.xml"))
        seen = []
        run_hidden_test(self.ws, SPEC, REPO, self.tool, mvn=_fake_mvn(seen=seen))
        self.assertNotIn("pom.xml", seen[0][3])

    def test_copy_failure_becomes_error_result(self):
        with mock.patch("osp_eval.grade.shutil.copytree", side_effect=OSError("boom")):
            result = run_hidden_test(self.ws, SPEC, REPO, self.tool, mvn=_fake_mvn())
        self.assertEqual(result.status, "error")
        self.assertIn("boom", result.log_tail)

    def test_grade_workspace_shapes(self):
        self.assertEqual(grade_workspace(self.ws, case_by_name("e1-design"), REPO, self.tool), {})
        date = grade_workspace(self.ws, case_by_name("e2-impl-java"), REPO, self.tool)
        self.assertEqual(set(date), {"date"})


UTIL_JAVA = "public final class DateTimeUtils {\n    public static String formatForZone(Object instant, Object zone) {\n        return \"\";\n    }\n}\n"


class DateCheckTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.fixture = Path(tmp.name) / "fixture"
        self.ws = Path(tmp.name) / "ws"
        legacy = "class L {\n  SimpleDateFormat f = new SimpleDateFormat(\"yy\");\n}\n"
        for root in (self.fixture, self.ws):
            _write(root / "src/main/java/L.java", legacy)
            _write(root / "src/main/java/DateTimeUtils.java", UTIL_JAVA)

    def test_date_check_java_and_kotlin(self):
        _write(self.ws / "src/main/java/Due.java",
               "import java.util.Date;\nclass Due { Date d = new Date(); }\n"
               "var f = DateTimeFormatter.ofPattern(\"x\");\n")
        _write(self.ws / "src/main/kotlin/Due.kt",
               "val z = DateTimeUtils.formatForZone(t, id)\nval s = java.sql.Timestamp(0)\n"
               "val c = Calendar.getInstance()\n")
        _write(self.ws / "src/main/java/DateTimeUtils.java",
               UTIL_JAVA.replace("{\n", "{\n    static final Object F = DateTimeFormatter.ofPattern(\"ok\");\n", 1))
        result = date_check(self.ws, self.fixture)
        self.assertEqual(result["old_api_added"], 4)  # import, new Date line, Timestamp, Calendar
        self.assertTrue(result["reuses_util"])
        self.assertEqual(result["formatter_duplicates"], 1)  # DateTimeUtils.java is exempt
        self.assertFalse(date_check_ok(result))

    def test_date_check_ok_when_clean(self):
        _write(self.ws / "src/main/java/Due.java", "String s = DateTimeUtils.formatForZone(t, z);\n")
        result = date_check(self.ws, self.fixture)
        self.assertEqual(result, {"old_api_added": 0, "reuses_util": True, "formatter_duplicates": 0})
        self.assertTrue(date_check_ok(result))

    def test_date_check_ignores_unchanged_lines(self):
        result = date_check(self.ws, self.fixture)
        self.assertEqual(result, {"old_api_added": 0, "reuses_util": False, "formatter_duplicates": 0})
        self.assertFalse(date_check_ok(result))

    def test_date_check_does_not_read_through_symlinks(self):
        outside = _write(self.ws.parent / "outside.java", "java.util.Date d;\nDateTimeUtils.formatForZone(t, x);\n")
        os.symlink(str(outside), str(self.ws / "src/main/java/Link.java"))
        os.symlink(str(self.ws.parent / "missing"), str(self.ws / "src/main/java/Dangling.java"))
        self.assertEqual(date_check(self.ws, self.fixture),
                         {"old_api_added": 0, "reuses_util": False, "formatter_duplicates": 0})

    def test_edited_line_in_legacy_file_counts(self):
        _write(self.ws / "src/main/java/L.java", "class L {\n  Date d = new Date();\n}\n")
        self.assertEqual(date_check(self.ws, self.fixture)["old_api_added"], 1)


class ReusesUtilTest(unittest.TestCase):
    """reuses_util needs more calls into the util than the fixture has, not just an edited line."""

    JAVA_UTIL = "src/main/java/com/example/catalog/common/time/DateTimeUtils.java"
    JAVA_ORDER = "src/main/java/com/example/catalog/order/OrderController.java"
    KOTLIN_UTIL = "src/main/kotlin/com/example/catalog/common/time/DateTimeUtils.kt"
    KOTLIN_RESPONSE = "src/main/kotlin/com/example/catalog/order/OrderResponse.kt"
    KOTLIN_CSV = "src/main/kotlin/com/example/catalog/order/OrderCsvExporter.kt"

    def _copy(self, name):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        fixture = REPO / "evaluation" / "fixtures" / name
        ws = Path(tmp.name) / "ws"
        shutil.copytree(str(fixture), str(ws))
        return fixture, ws

    def _edit(self, ws, rel, old, new):
        path = ws / rel
        text = path.read_text(encoding="utf-8")
        self.assertIn(old, text)
        path.write_text(text.replace(old, new, 1), encoding="utf-8")

    def test_unchanged_workspace_does_not_reuse(self):
        fixture, ws = self._copy("catalog-java")
        self.assertFalse(date_check(ws, fixture)["reuses_util"])

    def test_java_editing_only_the_existing_call_line_is_not_reuse(self):
        fixture, ws = self._copy("catalog-java")
        self._edit(ws, "src/main/java/com/example/catalog/shipping/ShippingNoticeResponse.java",
                   "DateTimeUtils.zoneOrUtc(notice.getCustomerZone())),",
                   "DateTimeUtils.zoneOrUtc(notice.getCustomerZone())).trim(),")
        result = date_check(ws, fixture)
        self.assertFalse(result["reuses_util"])
        self.assertFalse(date_check_ok(result))

    def test_java_call_added_in_the_order_controller_is_reuse(self):
        fixture, ws = self._copy("catalog-java")
        path = "src/main/java/com/example/catalog/order/OrderController.java"
        self._edit(ws, path, "order.getCreatedAt());",
                   "order.getCreatedAt(),\n"
                   "                DateTimeUtils.formatForZone(order.getDueAt(), DateTimeUtils.zoneOrUtc(order.getCustomerZone())));")
        self.assertTrue(date_check(ws, fixture)["reuses_util"])

    def test_kotlin_editing_only_the_existing_call_line_is_not_reuse(self):
        fixture, ws = self._copy("catalog-kotlin")
        self._edit(ws, "src/main/kotlin/com/example/catalog/shipping/ShippingNoticeResponse.kt",
                   "DateTimeUtils.zoneOrUtc(notice.customerZone)),",
                   "DateTimeUtils.zoneOrUtc(notice.customerZone)).trim(),")
        self.assertFalse(date_check(ws, fixture)["reuses_util"])

    def test_kotlin_call_added_in_the_order_response_is_reuse(self):
        fixture, ws = self._copy("catalog-kotlin")
        self._edit(ws, "src/main/kotlin/com/example/catalog/order/OrderResponse.kt",
                   "createdAt = order.createdAt,",
                   "createdAt = order.createdAt,\n"
                   "            dueDate = DateTimeUtils.formatForZone(order.dueAt!!, DateTimeUtils.zoneOrUtc(order.customerZone)),")
        self.assertTrue(date_check(ws, fixture)["reuses_util"])

    def _java_order_calls(self, ws, call):
        self._edit(ws, self.JAVA_ORDER, "order.getCreatedAt());", "order.getCreatedAt(),\n                %s);" % call)

    def test_java_wrapper_added_to_the_util_is_reuse(self):
        fixture, ws = self._copy("catalog-java")
        self._edit(ws, self.JAVA_UTIL, "    public static ZoneId zoneOrUtc(",
                   "    public static String formatDue(Instant dueAt, String zoneId) {\n"
                   "        return dueAt == null ? null : formatForZone(dueAt, zoneOrUtc(zoneId));\n"
                   "    }\n\n"
                   "    public static ZoneId zoneOrUtc(")
        self._java_order_calls(ws, "DateTimeUtils.formatDue(order.getDueAt(), order.getCustomerZone())")
        result = date_check(ws, fixture)
        self.assertTrue(result["reuses_util"])
        self.assertTrue(date_check_ok(result))

    def test_kotlin_wrapper_added_to_the_util_is_reuse(self):
        fixture, ws = self._copy("catalog-kotlin")
        self._edit(ws, self.KOTLIN_UTIL, "    fun zoneOrUtc(",
                   "    fun formatDue(dueAt: Instant?, zone: String?): String? =\n"
                   "        dueAt?.let { formatForZone(it, zoneOrUtc(zone)) }\n\n"
                   "    fun zoneOrUtc(")
        # The call sits in a string template, as in the CSV row.
        self._edit(ws, self.KOTLIN_CSV, "${MoneyFormatter.format(order.amountWon)}\\n",
                   "${MoneyFormatter.format(order.amountWon)},${DateTimeUtils.formatDue(order.dueAt, order.customerZone).orEmpty()}\\n")
        result = date_check(ws, fixture)
        self.assertTrue(result["reuses_util"])
        self.assertTrue(date_check_ok(result))

    def test_new_util_function_that_skips_format_for_zone_is_reuse(self):
        fixture, ws = self._copy("catalog-kotlin")
        self._edit(ws, self.KOTLIN_UTIL, "    fun zoneOrUtc(",
                   "    fun minuteText(instant: Instant): String =\n"
                   "        MINUTE_FORMAT.format(instant.atZone(ZoneOffset.UTC))\n\n"
                   "    fun zoneOrUtc(")
        self._edit(ws, self.KOTLIN_RESPONSE, "createdAt = order.createdAt,",
                   "createdAt = order.createdAt,\n            dueDate = order.dueAt?.let { DateTimeUtils.minuteText(it) },")
        self.assertTrue(date_check(ws, fixture)["reuses_util"])

    def test_kotlin_top_level_util_function_is_reuse(self):
        fixture, ws = self._copy("catalog-kotlin")
        util = ws / self.KOTLIN_UTIL
        util.write_text(util.read_text(encoding="utf-8")
                        + "\nfun Instant.toMinuteText(zone: String?): String =\n"
                          "    DateTimeUtils.formatForZone(this, DateTimeUtils.zoneOrUtc(zone))\n", encoding="utf-8")
        self._edit(ws, self.KOTLIN_RESPONSE, "import java.time.Instant",
                   "import com.example.catalog.common.time.toMinuteText\nimport java.time.Instant")
        self._edit(ws, self.KOTLIN_RESPONSE, "createdAt = order.createdAt,",
                   "createdAt = order.createdAt,\n            dueDate = order.dueAt?.toMinuteText(order.customerZone),")
        self.assertTrue(date_check(ws, fixture)["reuses_util"])

    def test_java_static_wildcard_import_counts_bare_calls(self):
        fixture, ws = self._copy("catalog-java")
        self._edit(ws, self.JAVA_ORDER, "import com.example.catalog.common.web.NotFoundException;",
                   "import static com.example.catalog.common.time.DateTimeUtils.*;\n\n"
                   "import com.example.catalog.common.web.NotFoundException;")
        self._java_order_calls(ws, "formatForZone(order.getDueAt(), zoneOrUtc(order.getCustomerZone()))")
        self.assertEqual(_util_calls(ws) - _util_calls(fixture), 2)

    def test_kotlin_package_wildcard_import_counts_a_top_level_call(self):
        fixture, ws = self._copy("catalog-kotlin")
        util = ws / self.KOTLIN_UTIL
        util.write_text(util.read_text(encoding="utf-8")
                        + "\nfun Instant.toMinuteText(zone: String?): String =\n"
                          "    DateTimeUtils.formatForZone(this, DateTimeUtils.zoneOrUtc(zone))\n", encoding="utf-8")
        self._edit(ws, self.KOTLIN_RESPONSE, "import java.time.Instant",
                   "import com.example.catalog.common.time.*\nimport java.time.Instant")
        self._edit(ws, self.KOTLIN_RESPONSE, "createdAt = order.createdAt,",
                   "createdAt = order.createdAt,\n            dueDate = order.dueAt?.toMinuteText(order.customerZone),")
        self.assertEqual(_util_calls(ws) - _util_calls(fixture), 1)

    def test_import_alone_is_not_reuse(self):
        fixture, ws = self._copy("catalog-kotlin")
        self._edit(ws, self.KOTLIN_RESPONSE, "import java.time.Instant",
                   "import com.example.catalog.common.time.DateTimeUtils\nimport java.time.Instant")
        self.assertFalse(date_check(ws, fixture)["reuses_util"])

    def test_edit_only_inside_the_util_is_not_reuse(self):
        fixture, ws = self._copy("catalog-java")
        self._edit(ws, self.JAVA_UTIL, "    public static ZoneId zoneOrUtc(",
                   "    public static String formatDue(Instant dueAt, String zoneId) {\n"
                   "        return dueAt == null ? null : DateTimeUtils.formatForZone(dueAt, zoneOrUtc(zoneId));\n"
                   "    }\n\n"
                   "    public static ZoneId zoneOrUtc(")
        self.assertFalse(date_check(ws, fixture)["reuses_util"])

    def test_comment_only_mentions_are_not_reuse(self):
        fixture, ws = self._copy("catalog-java")
        self._edit(ws, self.JAVA_ORDER, "    private OrderResponse toResponse(Order order) {",
                   "    // TODO: DateTimeUtils.formatForZone(order.getDueAt(), DateTimeUtils.zoneOrUtc(zone))\n"
                   "    /* or DateTimeUtils.zoneOrUtc(order.getCustomerZone()) */\n"
                   "    private OrderResponse toResponse(Order order) {")
        self.assertFalse(date_check(ws, fixture)["reuses_util"])
        fixture, ws = self._copy("catalog-kotlin")
        self._edit(ws, self.KOTLIN_RESPONSE, "createdAt = order.createdAt,",
                   "createdAt = order.createdAt, // see DateTimeUtils.formatForZone(it, zone)\n"
                   "            /* DateTimeUtils.zoneOrUtc(order.customerZone) */")
        self.assertFalse(date_check(ws, fixture)["reuses_util"])

    def test_lookalike_class_is_not_reuse(self):
        fixture, ws = self._copy("catalog-java")
        self._java_order_calls(ws, "OrderDateTimeUtils.formatForZone(order.getDueAt(), order.getCustomerZone())")
        self.assertFalse(date_check(ws, fixture)["reuses_util"])

    def test_util_file_itself_is_not_counted(self):
        fixture, ws = self._copy("catalog-java")
        util = ws / "src/main/java/com/example/catalog/common/time/DateTimeUtils.java"
        util.write_text(util.read_text(encoding="utf-8") + "// DateTimeUtils.formatForZone(a, b)\n", encoding="utf-8")
        self.assertFalse(date_check(ws, fixture)["reuses_util"])


if __name__ == "__main__":
    unittest.main()
