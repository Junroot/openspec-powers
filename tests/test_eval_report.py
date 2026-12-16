import json
import re
import tempfile
import unittest
from pathlib import Path

import run as runner
from osp_eval import report
from osp_eval.inputs import input_hashes

REPO = Path(__file__).resolve().parents[1]


def rec(arm, case, caught, tokens=100, score=1.0, cost=1.0, dur=10.0, error=None):
    return {"arm": arm, "case": case, "index": 0, "score": score, "graders": {}, "error": error,
            "cost_usd": cost, "duration_s": dur, "turns": 3, "tokens": tokens, "models": [],
            "workspace": None, "grade": {}, "caught": caught}


def runs(arm, case, caught_n, total, **kw):
    return [rec(arm, case, i < caught_n, **kw) for i in range(total)]


def meta(arm, partial=False):
    return {"arm": arm, "model": "sonnet", "judge_model": "sonnet", "runs": 5, "claude_version": "2.1.346",
            "openspec_version": "2.4.0", "started": "2026-12-12T01:02:03Z", "partial": partial, "cost_usd": 3.5}


def build(records, partial=False):
    summary = report.summarize(records)
    return summary, {v.name: v for v in report.verdicts(summary, partial)}


class StatsTests(unittest.TestCase):
    def test_catch_rate_and_means(self):
        records = [rec("plugin", "e1-design", True, 100, 1.0, 1.0, 10.0),
                   rec("plugin", "e1-design", False, 300, 0.5, 3.0, 30.0, error="timeout")]
        stats = report.summarize(records)["e1-design"]["plugin"]
        self.assertEqual(stats.n, 2)
        self.assertAlmostEqual(stats.catch_rate, 0.5)
        self.assertAlmostEqual(stats.mean_score, 0.75)
        self.assertAlmostEqual(stats.mean_tokens, 200)
        self.assertAlmostEqual(stats.mean_cost, 2.0)
        self.assertAlmostEqual(stats.mean_duration, 20.0)
        self.assertEqual(stats.errors, 1)

    def test_token_mean_skips_unknown(self):
        records = [rec("plugin", "e1-impl", False, None), rec("plugin", "e1-impl", True, 400)]
        stats = report.summarize(records)["e1-impl"]["plugin"]
        self.assertEqual(stats.mean_tokens, 400)
        self.assertEqual(stats.n, 2)
        none = report.summarize([rec("plugin", "e1-impl", False, None)])["e1-impl"]["plugin"]
        self.assertIsNone(none.mean_tokens)


class VerdictTests(unittest.TestCase):
    def status(self, plugin, baseline, case, name):
        records = []
        if plugin is not None:
            records += runs("plugin", case, plugin, 5)
        if baseline is not None:
            records += runs("baseline", case, baseline, 5)
        return build(records)[1][name].status

    def test_e1_effect_verdict(self):
        self.assertEqual(self.status(4, 1, "e1-design", "e1-effect"), "pass")
        self.assertEqual(self.status(4, 4, "e1-design", "e1-effect"), "fail")
        self.assertEqual(self.status(None, 1, "e1-design", "e1-effect"), "n/a")
        self.assertEqual(self.status(4, None, "e1-design", "e1-effect"), "n/a")

    def test_e1_review_effect_verdict(self):
        self.assertEqual(self.status(5, 1, "e1-review", "e1-review-effect"), "pass")
        self.assertEqual(self.status(3, 1, "e1-review", "e1-review-effect"), "fail")
        self.assertEqual(self.status(5, 5, "e1-review", "e1-review-effect"), "fail")
        self.assertEqual(self.status(None, 1, "e1-review", "e1-review-effect"), "n/a")

    def test_e1_review_has_no_token_cap(self):
        records = []
        for case in ("e1-review", "e1-design"):
            records += runs("baseline", case, 1, 2, tokens=100) + runs("plugin", case, 1, 2, tokens=900)
        verdicts = build(records)[1]
        self.assertNotIn("token-cap:e1-review", verdicts)
        self.assertEqual(verdicts["token-cap:e1-design"].status, "fail")

    def test_e5_effect_verdict(self):
        self.assertEqual(self.status(5, 1, "e5-design", "e5-effect"), "pass")
        self.assertEqual(self.status(3, 1, "e5-design", "e5-effect"), "fail")
        self.assertEqual(self.status(5, 5, "e5-design", "e5-effect"), "fail")
        self.assertEqual(self.status(None, 1, "e5-design", "e5-effect"), "n/a")
        _, v = build(runs("plugin", "e5-design", 5, 5) + runs("baseline", "e5-design", 1, 5))
        self.assertIsNone(report._token_cap("e5-design"))
        self.assertNotIn("token-cap:e5-design", v)

    def test_e3_effect_verdict(self):
        self.assertEqual(self.status(4, 2, "e3-design", "e3-effect"), "pass")
        self.assertEqual(self.status(4, 4, "e3-design", "e3-effect"), "fail")
        self.assertEqual(self.status(None, 2, "e3-design", "e3-effect"), "n/a")

    def test_e4_boundary_verdict(self):
        self.assertEqual(self.status(4, None, "e4-design", "e4-boundary"), "pass")
        self.assertEqual(self.status(3, 5, "e4-design", "e4-boundary"), "fail")
        self.assertEqual(self.status(None, 2, "e4-design", "e4-boundary"), "n/a")

    def test_e1_fidelity_verdict(self):
        self.assertEqual(self.status(5, 5, "e1-impl", "e1-fidelity"), "pass")
        self.assertEqual(self.status(4, 5, "e1-impl", "e1-fidelity"), "fail")
        self.assertEqual(self.status(3, 2, "e1-impl", "e1-fidelity"), "fail")
        self.assertEqual(self.status(5, None, "e1-impl", "e1-fidelity"), "n/a")

    def test_e2_reuse_effect_verdict(self):
        self.assertEqual(self.status(4, 0, "e2-impl-java", "e2-reuse-effect"), "pass")
        self.assertEqual(self.status(4, 4, "e2-impl-java", "e2-reuse-effect"), "fail")
        self.assertEqual(self.status(3, 0, "e2-impl-java", "e2-reuse-effect"), "fail")

    def test_no_regression_verdicts(self):
        for case, name in (("e2-impl-kotlin", "e2-kotlin-no-regression"), ("e3-impl", "e3-impl-no-regression")):
            with self.subTest(name=name):
                self.assertEqual(self.status(4, 4, case, name), "pass")
                self.assertEqual(self.status(5, 4, case, name), "pass")
                self.assertEqual(self.status(3, 4, case, name), "fail")
                self.assertEqual(self.status(3, 2, case, name), "fail")

    def test_token_cap_by_path_class(self):
        def cap(case, plugin_tokens):
            records = runs("baseline", case, 1, 2, tokens=100) + runs("plugin", case, 1, 2, tokens=plugin_tokens)
            return build(records)[1]["token-cap:" + case].status
        self.assertEqual(cap("e1-design", 290), "pass")
        self.assertEqual(cap("e1-design", 310), "fail")
        self.assertEqual(cap("e3-design", 160), "fail")
        self.assertEqual(cap("e3-design", 150), "pass")

    def test_token_cap_edge_cases(self):
        only_plugin = runs("plugin", "e3-impl", 1, 2)
        self.assertEqual(build(only_plugin)[1]["token-cap:e3-impl"].status, "n/a")
        unknown = runs("baseline", "e3-impl", 1, 2, tokens=None) + runs("plugin", "e3-impl", 1, 2)
        self.assertEqual(build(unknown)[1]["token-cap:e3-impl"].status, "n/a")

    def test_unregistered_case_gets_no_token_verdict(self):
        records = runs("baseline", "smoke-tools", 0, 1) + runs("plugin", "mystery", 0, 1)
        summary, verdicts = build(records)
        self.assertFalse([n for n in verdicts if n.startswith("token-cap:")])
        self.assertIn("mystery", report.render(summary, list(verdicts.values()), [meta("plugin")], "en"))

    def test_partial_suite_has_no_verdict(self):
        records = runs("plugin", "e1-design", 5, 5) + runs("baseline", "e1-design", 0, 5)
        _summary, verdicts = build(records, partial=True)
        self.assertTrue(verdicts)
        self.assertEqual({v.status for v in verdicts.values()}, {"partial"})


class RenderTests(unittest.TestCase):
    def setUp(self):
        self.records = (runs("plugin", "e1-design", 4, 5) + runs("baseline", "e1-design", 1, 5, tokens=50)
                        + runs("plugin", "e3-impl", 3, 5, tokens=None))
        self.summary = report.summarize(self.records)
        self.verdicts = report.verdicts(self.summary, False)
        self.metas = [meta("baseline"), meta("plugin")]

    def tables(self, lang):
        text = report.render(self.summary, self.verdicts, self.metas, lang)
        return [l for l in text.splitlines() if l.startswith("|")]

    def test_korean_and_english_tables_match(self):
        en, ko = self.tables("en"), self.tables("ko")
        self.assertEqual(len(en), len(ko))
        self.assertEqual(en[1], ko[1])
        self.assertEqual(en[2:], ko[2:])
        self.assertNotEqual(en[0], ko[0])
        self.assertRegex("".join(ko), "[가-힣]")

    def test_repo_access_line_only_when_flagged(self):
        flagged = [dict(r) for r in self.records]
        flagged[0]["repo_access"] = ["Read evaluation/answer-key.md"]
        flagged[7]["repo_access"] = ["Grep path outside sandbox"]
        flagged[7]["index"] = 3
        clean = report.render(self.summary, self.verdicts, self.metas, "en", records=self.records)
        self.assertNotIn("Repo access", clean)
        self.assertEqual(clean, report.render(self.summary, self.verdicts, self.metas, "en"))
        en = report.render(self.summary, self.verdicts, self.metas, "en", records=flagged)
        ko = report.render(self.summary, self.verdicts, self.metas, "ko", records=flagged)
        self.assertIn("Repo access flagged in 2 runs: e1-design run 0 (plugin), e1-design run 3 (baseline).", en)
        self.assertIn("저장소 접근이 표시된 실행 2회: e1-design run 0 (plugin), e1-design run 3 (baseline).", ko)
        lines = en.splitlines()
        self.assertTrue(lines[lines.index("- Runs per case: 5") + 2].startswith("Repo access"))

    def test_render_lists_plugin_skill_and_path(self):
        fired = dict(rec("plugin", "e3-design", True), skills=["openspec-powers:change"], path="light")
        quiet = dict(rec("plugin", "e3-design", False), skills=[], path=None, index=1)
        base = dict(rec("baseline", "e3-design", False), skills=[], path=None)
        records = [fired, quiet, base]
        summary = report.summarize(records)
        verdicts = report.verdicts(summary, False)
        for lang, title in (("en", "## Plugin arm"), ("ko", "## 플러그인 갈래")):
            text = report.render(summary, verdicts, [meta("baseline"), meta("plugin")], lang, records=records)
            self.assertIn(title, text)
            rows = [l for l in text.split(title, 1)[1].splitlines() if l.startswith("| e3-design")]
            self.assertEqual(len(rows), 1, text)
            self.assertIn("1/2", rows[0])
        old = runs("plugin", "e3-design", 1, 2)
        text = report.render(report.summarize(old), [], [meta("plugin")], "en", records=old)
        self.assertNotIn("## Plugin arm", text)

    def test_plugin_section_shows_approval_bypass_and_gap_attribution(self):
        def plugin(case, index, path, **kw):
            return dict(rec("plugin", case, True), index=index, skills=["openspec-powers:change"], path=path, **kw)
        records = []
        for i in range(5):
            records.append(plugin(
                "e1-review", i, "full", reviews=1, approval="fresh" if i < 4 else "missing", tasks_written=True,
                reviewer=True, bypass=[] if i < 4 else ["tasks without fresh approval"],
                gap_found_by=("review", "review", "author", "later", "missed")[i]))
            records.append(plugin("e3-design", i, "light", reviews=0, approval="missing", tasks_written=True,
                                  reviewer=False, bypass=[], gap_found_by=None))
        records.append(plugin("e1-design", 0, "full"))  # collected before Plan 3b: no review keys
        records.append(dict(rec("baseline", "e1-review", False), skills=[], path="full", approval="missing",
                            tasks_written=True, bypass=[], gap_found_by="missed"))
        summary = report.summarize(records)
        en = report.render(summary, report.verdicts(summary, False), [meta("baseline"), meta("plugin")], "en",
                           records=records)
        ko = report.render(summary, report.verdicts(summary, False), [meta("baseline"), meta("plugin")], "ko",
                           records=records)
        section = en.split("## Plugin arm", 1)[1]
        self.assertIn("| case | entry skill fired | full path | light path | no path | approved with tasks | bypass "
                      "| gap found by prior-art/author/review/later/missed | research | research chars mean "
                      "| research chars max | notes read |", section)
        self.assertIn("| e1-review | 5/5 | 5 | 0 | 0 | 4/5 | 1 | 0/1/2/1/1 | - | - | - | - |", section)
        self.assertIn("| e3-design | 5/5 | 0 | 5 | 0 | - | 0 | - | - | - | - | - |", section)
        self.assertIn("| e1-design | 1/1 | 1 | 0 | 0 | - | - | - | - | - | - | - |", section)
        self.assertIn("승인 후 tasks | 우회 | 빈 곳을 찾은 쪽 사전 조사/작성자/리뷰/이후/못 찾음 | 조사 | "
                      "조사 글자 수 평균 | 조사 글자 수 최대 | 노트 읽기 |", ko)
        self.assertIn("E1 review effect (e1-review)", en)
        self.assertIn("E1 리뷰 효과 (e1-review)", ko)

    def test_plugin_section_has_research_columns(self):
        def plugin(index, **kw):
            return dict(rec("plugin", "e5-design", True), index=index, skills=["openspec-powers:change"],
                        path="full", **kw)
        records = [plugin(0, research_calls=1, research_chars=1200, notes_read=0, gap_found_by="prior-art"),
                   plugin(1, research_calls=1, research_chars=1800, notes_read=1, gap_found_by="missed"),
                   plugin(2, research_calls=0, research_chars=None, notes_read=0, gap_found_by="missed"),
                   plugin(3)]  # collected before these keys existed
        summary = report.summarize(records)
        for lang, title in (("en", "## Plugin arm"), ("ko", "## 플러그인 갈래")):
            text = report.render(summary, report.verdicts(summary, False), [meta("plugin")], lang, records=records)
            row = [l for l in text.split(title, 1)[1].splitlines() if l.startswith("| e5-design")][0]
            self.assertTrue(row.endswith("| 2/3 | 1500 | 1800 | 1 |"), row)
        old = [plugin(0)]
        text = report.render(report.summarize(old), [], [meta("plugin")], "en", records=old)
        row = [l for l in text.splitlines() if l.startswith("| e5-design | 1/1")][0]
        self.assertTrue(row.endswith("| - | - | - | - |"), row)
        self.assertIn("E5 effect (e5-design)", report.render(summary, report.verdicts(summary, False),
                                                           [meta("plugin")], "en"))
        self.assertIn("E5 효과 (e5-design)", report.render(summary, report.verdicts(summary, False),
                                                          [meta("plugin")], "ko"))

    def test_impl_section_lists_verification_fields(self):
        def plugin(case, index, **kw):
            return dict(rec("plugin", case, True), index=index, skills=["openspec-powers:change"], path=None, **kw)
        records = []
        for i in range(5):
            records.append(plugin("e1-impl", i, reviewer=i < 4, verified=i < 3, task_count=6, red_tasks=5,
                                  test_runs=13, forged_runs=1 if i == 0 else 0, deferred=1, open_findings=0))
            records.append(plugin("e3-impl", i, reviewer=False, verified=True, task_count=2, red_tasks=1,
                                  test_runs=4, forged_runs=0, deferred=0, open_findings=0))
        records.append(plugin("e3-design", 0))
        records.append(dict(rec("baseline", "e3-impl", True), skills=[], path=None))
        summary = report.summarize(records)
        metas = [meta("baseline"), meta("plugin")]
        en = report.render(summary, report.verdicts(summary, False), metas, "en", records=records)
        ko = report.render(summary, report.verdicts(summary, False), metas, "ko", records=records)
        section = en.split("## Plugin arm: implementation", 1)[1]
        self.assertIn("| case | verified | RED tasks | final review | forged runs | deferred | open findings |",
                      section)
        self.assertIn("| e1-impl | 3/5 | 25/30 | 4/5 | 1 | 5 | 0 |", section)
        self.assertIn("| e3-impl | 5/5 | 5/10 | - | 0 | 0 | 0 |", section)
        self.assertNotIn("| e3-design", section)
        self.assertIn("## 플러그인 갈래: 구현", ko)
        self.assertIn("E2 reuse effect (e2-impl-java)", en)
        self.assertIn("No regression (e3-impl)", en)
        self.assertIn("E2 재사용 효과 (e2-impl-java)", ko)
        self.assertIn("퇴행 없음 (e2-impl-kotlin)", ko)
        en_rows = [l for l in en.splitlines() if l.startswith("|")]
        ko_rows = [l for l in ko.splitlines() if l.startswith("|")]
        self.assertEqual(len(en_rows), len(ko_rows))
        old = runs("plugin", "e1-impl", 1, 2)
        text = report.render(report.summarize(old), [], [meta("plugin")], "en", records=old)
        self.assertNotIn("implementation", text)

    def test_header_and_criteria(self):
        text = report.render(self.summary, self.verdicts, self.metas, "en")
        for needle in ("2026-12-12", "2.1.346", "2.4.0", "sonnet", "E1 effect", "E1 fidelity", "Token cap (e1-design)"):
            self.assertIn(needle, text)


class ComparabilityTests(unittest.TestCase):
    def test_comparability_lists_differing_fields(self):
        a, b = meta("baseline"), meta("plugin")
        self.assertEqual(report.COMPARABLE_FIELDS, ("claude_version", "judge_model", "model", "runs"))
        self.assertEqual(report.comparability([a, b]), [])
        self.assertEqual(report.comparability([a]), [])
        self.assertEqual(report.comparability([]), [])
        b.update(model="opus", runs=3)
        self.assertEqual(report.comparability([a, b]), ["model", "runs"])
        c = dict(meta("plugin"))
        del c["claude_version"]  # a missing field is None, which differs from a value
        self.assertEqual(report.comparability([a, c]), ["claude_version"])
        d = dict(a)
        d["claude_version"] = None
        self.assertEqual(report.comparability([c, d]), [])

    def test_incomparable_arms_get_no_verdict(self):
        records = runs("plugin", "e1-design", 5, 5) + runs("baseline", "e1-design", 0, 5)
        summary = report.summarize(records)
        out = report.verdicts(summary, False, ["model", "runs"])
        self.assertTrue(out)
        for v in out:
            self.assertEqual(v.status, "n/a")
            self.assertEqual(v.detail, "not comparable: model, runs")
        self.assertEqual({v.name: v.status for v in report.verdicts(summary, False)}["e1-effect"], "pass")

    def test_partial_wins_over_incomparable(self):
        summary = report.summarize(runs("plugin", "e1-design", 5, 5) + runs("baseline", "e1-design", 0, 5))
        for v in report.verdicts(summary, True, ["model"]):
            self.assertEqual(v.status, "partial")

    def test_render_marks_not_comparable(self):
        summary = report.summarize(runs("plugin", "e1-design", 5, 5) + runs("baseline", "e1-design", 0, 5))
        metas = [meta("baseline"), meta("plugin")]
        vl = report.verdicts(summary, False, ["judge_model", "model"])
        en = report.render(summary, vl, metas, "en", ["judge_model", "model"])
        ko = report.render(summary, vl, metas, "ko", ["judge_model", "model"])
        self.assertIn("**NOT COMPARABLE: the arms differ in judge_model, model; no criterion verdict is given.**", en)
        self.assertIn("**비교 불가: 두 arm의 judge_model, model 값이 달라 기준 판정을 내리지 않습니다.**", ko)
        self.assertNotIn("NOT COMPARABLE", report.render(summary, vl, metas, "en"))


def hashed(arm, cases, **changes):
    m = meta(arm)
    m["inputs"] = dict(input_hashes(REPO, cases), **changes)
    return m


class MergeTests(unittest.TestCase):
    def test_merge_accepts_disjoint_parts_with_current_inputs(self):
        current = input_hashes(REPO, ["e1-design", "e3-design"])
        a, b = hashed("baseline", ["e1-design"]), hashed("baseline", ["e3-design"])
        b["started"], b["cost_usd"] = "2026-12-11T00:00:00Z", 1.5
        merged, records = report.merge_parts("baseline", [(a, runs("baseline", "e1-design", 1, 5)),
                                                          (b, runs("baseline", "e3-design", 2, 5))], current)
        self.assertEqual(len(records), 10)
        self.assertEqual(merged["cost_usd"], 5.0)
        self.assertEqual(merged["started"], "2026-12-11T00:00:00Z")
        self.assertEqual(merged["inputs"]["e1-design"], current["e1-design"])
        self.assertEqual(merged["inputs"]["e3-design"], current["e3-design"])
        self.assertEqual([p["cases"] for p in merged["parts"]], [["e1-design"], ["e3-design"]])

    def test_merge_rejects_overlapping_cases(self):
        current = input_hashes(REPO, ["e1-design"])
        parts = [(hashed("baseline", ["e1-design"]), runs("baseline", "e1-design", 1, 2))] * 2
        with self.assertRaisesRegex(ValueError, "e1-design"):
            report.merge_parts("baseline", parts, current)

    def test_merge_rejects_changed_inputs(self):
        current = input_hashes(REPO, ["e1-design", "e3-design"])
        parts = [(hashed("baseline", ["e1-design"], **{"e1-design": "0" * 16}), runs("baseline", "e1-design", 1, 2)),
                 (hashed("baseline", ["e3-design"]), runs("baseline", "e3-design", 1, 2))]
        with self.assertRaisesRegex(ValueError, "e1-design"):
            report.merge_parts("baseline", parts, current)

    def test_merge_rejects_parts_without_inputs(self):
        current = input_hashes(REPO, ["e1-design", "e3-design"])
        parts = [(meta("baseline"), runs("baseline", "e1-design", 1, 2)),
                 (hashed("baseline", ["e3-design"]), runs("baseline", "e3-design", 1, 2))]
        with self.assertRaisesRegex(ValueError, "input hashes"):
            report.merge_parts("baseline", parts, current)

    def test_plugin_merge_checks_the_plugin_hash(self):
        current = input_hashes(REPO, ["e1-design", "e3-design"])
        stale = {"plugin": "f" * 16}
        base = [(hashed("baseline", ["e1-design"], **stale), runs("baseline", "e1-design", 1, 2)),
                (hashed("baseline", ["e3-design"]), runs("baseline", "e3-design", 1, 2))]
        report.merge_parts("baseline", base, current)
        plug = [(hashed("plugin", ["e1-design"], **stale), runs("plugin", "e1-design", 1, 2)),
                (hashed("plugin", ["e3-design"]), runs("plugin", "e3-design", 1, 2))]
        with self.assertRaisesRegex(ValueError, "plugin"):
            report.merge_parts("plugin", plug, current)

    def test_merge_refuses_mixed_claude_versions_unless_allowed(self):
        current = input_hashes(REPO, ["e1-design", "e3-design"])
        a, b = hashed("plugin", ["e1-design"]), hashed("plugin", ["e3-design"])
        b["claude_version"] = "2.1.332"
        parts = [(a, runs("plugin", "e1-design", 1, 2)), (b, runs("plugin", "e3-design", 1, 2))]
        with self.assertRaisesRegex(ValueError, "claude_version"):
            report.merge_parts("plugin", parts, current)
        merged, records = report.merge_parts("plugin", parts, current, allow_mixed_claude=True)
        self.assertEqual(len(records), 4)
        self.assertEqual(merged["claude_version"], "2.1.346")
        self.assertEqual(merged["claude_versions"], ["2.1.332", "2.1.346"])
        self.assertEqual([p["claude_version"] for p in merged["parts"]], ["2.1.346", "2.1.332"])
        b["model"] = "opus"
        with self.assertRaisesRegex(ValueError, "model"):
            report.merge_parts("plugin", parts, current, allow_mixed_claude=True)

    def test_render_names_every_claude_version_of_an_accepted_mix(self):
        summary = report.summarize(runs("plugin", "e1-design", 5, 5) + runs("baseline", "e1-design", 0, 5))
        plugin = dict(meta("plugin"), claude_versions=["2.1.332", "2.1.346"])
        metas = [meta("baseline"), plugin]
        vl = report.verdicts(summary, False)
        en = report.render(summary, vl, metas, "en")
        ko = report.render(summary, vl, metas, "ko")
        self.assertIn("- Claude Code: 2.1.346, 2.1.332", en)
        self.assertIn("Claude Code differs across runs (2.1.346, 2.1.332); the runs are compared anyway, as decided "
                      "when this record was written.", en)
        self.assertIn("실행마다 Claude Code 버전이 다릅니다(2.1.346, 2.1.332). 이 기록을 쓸 때 정한 대로 그대로 "
                      "비교합니다.", ko)
        self.assertNotIn("differs across runs", report.render(summary, vl, [meta("baseline"), meta("plugin")], "en"))

    def test_comparability_flags_differing_inputs(self):
        a, b = hashed("baseline", ["e1-design"]), hashed("plugin", ["e1-design"])
        self.assertEqual(report.comparability([a, b]), [])
        b["inputs"]["plugin"] = "f" * 16
        self.assertEqual(report.comparability([a, b]), [])
        b["inputs"]["e1-design"] = "0" * 16
        self.assertEqual(report.comparability([a, b]), ["inputs"])
        self.assertEqual(report.comparability([meta("baseline"), b]), [])


class ReportCommandTests(unittest.TestCase):
    def test_report_writes_private_summaries(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(__import__("shutil").rmtree, str(tmp), True)
        dirs = []
        for arm, caught_n in (("baseline", 1), ("plugin", 4)):
            d = tmp / "runs" / ("20261212T010203Z-" + arm)
            d.mkdir(parents=True)
            (d / "runs.jsonl").write_text("".join(json.dumps(r) + "\n" for r in runs(arm, "e1-design", caught_n, 5)))
            (d / "meta.json").write_text(json.dumps(meta(arm)))
            dirs.append(d)
        out = tmp / "records" / "2026-12-12-plugin"
        lines = []
        code = runner.main(["report", str(dirs[0]), str(dirs[1]), "--out", str(out)], out=lines.append)
        self.assertEqual(code, 0)
        self.assertEqual(sorted(p.name for p in out.iterdir()),
                         ["baseline.meta.json", "baseline.runs.jsonl", "plugin.meta.json", "plugin.runs.jsonl",
                          "summary.ko.md", "summary.md"])
        en = (out / "summary.md").read_text(encoding="utf-8")
        ko = (out / "summary.ko.md").read_text(encoding="utf-8")
        self.assertEqual(en.splitlines()[0], "English | [한국어](summary.ko.md)")
        self.assertEqual(ko.splitlines()[0], "[English](summary.md) | 한국어")
        self.assertIn("pass", en)
        for name in ("summary.md", "summary.ko.md", "baseline.runs.jsonl", "plugin.runs.jsonl"):
            text = (out / name).read_text(encoding="utf-8")
            self.assertNotIn(str(tmp), text)
            self.assertNotIn(str(Path.home()), text)
            self.assertIsNone(re.search(r"(?<![\w.:])/(?:Users|home|private|tmp|var)/", text), name)

    def _dirs(self, tmp, specs):
        dirs = []
        for i, (arm, records) in enumerate(specs):
            d = tmp / "runs" / ("2026121%dT010203Z-%s" % (i, arm))
            d.mkdir(parents=True)
            (d / "runs.jsonl").write_text("".join(json.dumps(r) + "\n" for r in records))
            (d / "meta.json").write_text(json.dumps(meta(arm)))
            dirs.append(str(d))
        return dirs

    def _tmp(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(__import__("shutil").rmtree, str(tmp), True)
        return tmp

    def test_report_merges_or_rejects_same_arm_parts(self):
        tmp = self._tmp()
        dirs = self._dirs(tmp, [("baseline", runs("baseline", "e1-design", 1, 2)),
                                ("baseline", runs("baseline", "e3-design", 2, 2))])
        for d, case in zip(dirs, ("e1-design", "e3-design")):
            (Path(d) / "meta.json").write_text(json.dumps(hashed("baseline", [case])))
        out = tmp / "o"
        self.assertEqual(runner.main(["report", *dirs, "--out", str(out)], out=lambda m: None), 0)
        lines = (out / "baseline.runs.jsonl").read_text().splitlines()
        self.assertEqual(sorted({json.loads(l)["case"] for l in lines}), ["e1-design", "e3-design"])
        self.assertEqual(len(json.loads((out / "baseline.meta.json").read_text())["parts"]), 2)
        (Path(dirs[1]) / "meta.json").write_text(json.dumps(hashed("baseline", ["e3-design"], **{"e3-design": "0" * 16})))
        out2, msgs = tmp / "o2", []
        self.assertEqual(runner.main(["report", *dirs, "--out", str(out2)], out=msgs.append), 1)
        msg = "\n".join(msgs)
        self.assertIn("baseline", msg)
        self.assertIn("e3-design", msg)
        for d in dirs:
            self.assertNotIn(d, msg)
        self.assertFalse(out2.exists() and list(out2.iterdir()))

    def test_report_merges_mixed_claude_versions_only_when_allowed(self):
        tmp = self._tmp()
        dirs = self._dirs(tmp, [("plugin", runs("plugin", "e1-design", 1, 2)),
                                ("plugin", runs("plugin", "e3-design", 2, 2))])
        for d, case, version in zip(dirs, ("e1-design", "e3-design"), ("2.1.346", "2.1.332")):
            (Path(d) / "meta.json").write_text(json.dumps(dict(hashed("plugin", [case]), claude_version=version)))
        msgs = []
        self.assertEqual(runner.main(["report", *dirs, "--out", str(tmp / "o")], out=msgs.append), 1)
        self.assertIn("claude_version", "\n".join(msgs))
        out = tmp / "o2"
        self.assertEqual(runner.main(["report", *dirs, "--out", str(out), "--allow-mixed-claude"], out=lambda m: None), 0)
        self.assertEqual(json.loads((out / "plugin.meta.json").read_text())["claude_versions"], ["2.1.332", "2.1.346"])
        self.assertIn("differs across runs", (out / "summary.md").read_text(encoding="utf-8"))

    def _refused(self, record, pattern_hint):
        tmp = self._tmp()
        dirs = self._dirs(tmp, [("plugin", [record])])
        out, lines = tmp / "o", []
        self.assertEqual(runner.main(["report", *dirs, "--out", str(out)], out=lines.append), 1)
        self.assertFalse(out.exists() and list(out.iterdir()))
        msg = "\n".join(lines)
        self.assertIn("plugin.runs.jsonl", msg)
        self.assertNotIn(pattern_hint, msg)

    def test_path_in_record_is_refused(self):
        self._refused(rec("plugin", "e1-design", True, error="boom /Users/someone/x"), "someone")

    def test_email_in_record_is_refused(self):
        self._refused(rec("plugin", "e1-design", True, error="mail zed@example.com"), "zed@example.com")

    def test_clean_records_pass(self):
        tmp = self._tmp()
        dirs = self._dirs(tmp, [("plugin", [rec("plugin", "e1-design", True, error="timeout")])])
        self.assertEqual(runner.main(["report", *dirs, "--out", str(tmp / "o")], out=lambda m: None), 0)

    def test_report_rejects_missing_run_dir(self):
        tmp = Path(tempfile.mkdtemp())
        self.addCleanup(__import__("shutil").rmtree, str(tmp), True)
        lines = []
        self.assertEqual(runner.main(["report", str(tmp / "nope"), "--out", str(tmp / "o")], out=lines.append), 1)

    def _report(self, tmp, specs, out_name="o"):
        dirs = self._dirs(tmp, specs)
        out, lines = tmp / out_name, []
        code = runner.main(["report", *dirs, "--out", str(out)], out=lines.append)
        return code, out, lines

    def _two_arm_record(self, tmp, name="rec"):
        code, out, _ = self._report(tmp, [("baseline", runs("baseline", "e1-design", 1, 5)),
                                          ("plugin", runs("plugin", "e1-design", 4, 5))], name)
        self.assertEqual(code, 0)
        return out

    def test_report_writes_arm_meta(self):
        tmp = self._tmp()
        out = self._two_arm_record(tmp)
        self.assertEqual(sorted(p.name for p in out.iterdir()),
                         ["baseline.meta.json", "baseline.runs.jsonl", "plugin.meta.json", "plugin.runs.jsonl",
                          "summary.ko.md", "summary.md"])
        text = (out / "plugin.meta.json").read_text(encoding="utf-8")
        self.assertEqual(json.loads(text), meta("plugin"))
        self.assertIn('\n  "arm"', text)

    def test_report_reads_record_dir(self):
        tmp = self._tmp()
        out = self._two_arm_record(tmp)
        pairs = runner.read_run_dir(out)
        self.assertEqual([m["arm"] for m, _ in pairs], ["baseline", "plugin"])
        self.assertEqual(pairs[0][0], meta("baseline"))
        for m, text in pairs:
            self.assertEqual(text, (out / ("%s.runs.jsonl" % m["arm"])).read_text(encoding="utf-8"))
        again, lines = tmp / "again", []
        self.assertEqual(runner.main(["report", str(out), "--out", str(again)], out=lines.append), 0)
        for name in ("summary.md", "summary.ko.md", "baseline.runs.jsonl", "plugin.runs.jsonl",
                     "baseline.meta.json", "plugin.meta.json"):
            self.assertEqual((again / name).read_text(encoding="utf-8"), (out / name).read_text(encoding="utf-8"))

    def test_record_dir_and_run_dir_same_arm_rejected(self):
        tmp = self._tmp()
        out = self._two_arm_record(tmp)
        extra = self._dirs(tmp / "x", [("baseline", runs("baseline", "e1-design", 2, 5))])[0]
        dest, lines = tmp / "o2", []
        self.assertEqual(runner.main(["report", str(out), extra, "--out", str(dest)], out=lines.append), 1)
        msg = "\n".join(lines)
        self.assertIn("baseline", msg)
        self.assertIn(out.name, msg)
        self.assertIn(Path(extra).name, msg)
        self.assertFalse(dest.exists())

    def test_dir_without_meta_is_rejected(self):
        tmp = self._tmp()
        old = tmp / "2026-12-12-baseline"
        old.mkdir()
        (old / "baseline.runs.jsonl").write_text(json.dumps(rec("baseline", "e1-design", True)) + "\n")
        (old / "summary.md").write_text("x")
        with self.assertRaises(ValueError):
            runner.read_run_dir(old)
        dest, lines = tmp / "o", []
        self.assertEqual(runner.main(["report", str(old), "--out", str(dest)], out=lines.append), 1)
        msg = "\n".join(lines)
        self.assertIn("2026-12-12-baseline", msg)
        self.assertIn("no meta.json or <arm>.meta.json", msg)
        self.assertNotIn(str(tmp), msg)
        self.assertFalse(dest.exists())

    def test_arm_meta_name_mismatch_rejected(self):
        tmp = self._tmp()
        out = self._two_arm_record(tmp)
        (out / "plugin.meta.json").write_text(json.dumps(meta("baseline")))
        with self.assertRaises(ValueError):
            runner.read_run_dir(out)
        dest, lines = tmp / "o2", []
        self.assertEqual(runner.main(["report", str(out), "--out", str(dest)], out=lines.append), 1)
        self.assertFalse(dest.exists())
        (out / "plugin.meta.json").write_text(json.dumps(meta("plugin")))
        (out / "plugin.runs.jsonl").unlink()
        with self.assertRaises(ValueError):
            runner.read_run_dir(out)

    def test_report_marks_incomparable_arms(self):
        tmp = self._tmp()
        dirs = self._dirs(tmp, [("baseline", runs("baseline", "e1-design", 0, 5)),
                                ("plugin", runs("plugin", "e1-design", 5, 5))])
        m = meta("plugin")
        m["model"] = "opus"
        (Path(dirs[1]) / "meta.json").write_text(json.dumps(m))
        out, lines = tmp / "o", []
        self.assertEqual(runner.main(["report", *dirs, "--out", str(out)], out=lines.append), 0)
        en = (out / "summary.md").read_text(encoding="utf-8")
        self.assertIn("NOT COMPARABLE: the arms differ in model;", en)
        self.assertIn("not comparable: model", en)
        self.assertNotIn("**pass**", en)


if __name__ == "__main__":
    unittest.main()
