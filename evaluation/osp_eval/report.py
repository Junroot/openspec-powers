"""Summarize eval run records and judge them against the spec 6.9 criteria."""

from dataclasses import dataclass
from typing import Dict, List, Optional, Sequence

from osp_eval.cases import CASES, case_by_name

THRESHOLD = 0.8
TOKEN_CAPS = {"full": 3.0, "light": 1.5}
ARMS = ("baseline", "plugin")
COMPARABLE_FIELDS = ("claude_version", "judge_model", "model", "runs")
ENTRY_SKILL = "openspec-powers:change"
_EPS = 1e-9

LABELS = {
    "en": {
        "title": "Eval summary", "date": "Date", "claude": "Claude Code", "openspec": "OpenSpec", "model": "Model",
        "judge": "Judge", "runs": "Runs per case", "partial": "PARTIAL: the suite stopped early; no criterion verdict is given.",
        "incomparable": "NOT COMPARABLE: the arms differ in %s; no criterion verdict is given.",
        "repo_access": "Repo access flagged in %d runs: %s.",
        "results": "Results", "criteria": "Criteria", "case": "case", "n": "n", "catch": "catch", "score": "score",
        "tokens": "tokens", "cost": "cost $", "secs": "sec", "errors": "errors", "unknown": "unknown",
        "pass": "pass", "fail": "fail", "n/a": "n/a", "partial_status": "partial",
        "e1-effect": "E1 effect (e1-design)", "e1-fidelity": "E1 fidelity (e1-impl)", "token-cap": "Token cap",
        "e3-effect": "E3 effect (e3-design)", "e4-boundary": "E4 boundary (e4-design)",
        "e1-review-effect": "E1 review effect (e1-review)", "e5-effect": "E5 effect (e5-design)",
        "research": "research", "research_mean": "research chars mean", "research_max": "research chars max",
        "notes_read": "notes read",
        "plugin_arm": "Plugin arm", "skill_fired": "entry skill fired", "full": "full path", "light": "light path",
        "none": "no path", "approved_tasks": "approved with tasks", "bypass": "bypass",
        "found_by": "gap found by prior-art/author/review/later/missed",
        "e2-reuse-effect": "E2 reuse effect (e2-impl-java)", "e2-kotlin-no-regression": "No regression (e2-impl-kotlin)",
        "e3-impl-no-regression": "No regression (e3-impl)",
        "mixed_claude": "Claude Code differs across runs (%s); the runs are compared anyway, as decided when this record was written.",
        "impl_arm": "Plugin arm: implementation", "verified": "verified", "red_tasks": "RED tasks",
        "final_review": "final review", "forged": "forged runs", "deferred": "deferred", "open": "open findings",
    },
    "ko": {
        "title": "평가 요약", "date": "날짜", "claude": "Claude Code", "openspec": "OpenSpec", "model": "모델",
        "judge": "심판 모델", "runs": "케이스당 실행 수", "partial": "부분 결과: 스위트가 중간에 멈췄으므로 기준 판정을 내리지 않습니다.",
        "incomparable": "비교 불가: 두 arm의 %s 값이 달라 기준 판정을 내리지 않습니다.",
        "repo_access": "저장소 접근이 표시된 실행 %d회: %s.",
        "results": "결과", "criteria": "기준", "case": "케이스", "n": "n", "catch": "적발률", "score": "점수",
        "tokens": "토큰", "cost": "비용 $", "secs": "초", "errors": "오류", "unknown": "알 수 없음",
        "pass": "통과", "fail": "실패", "n/a": "해당 없음", "partial_status": "부분",
        "e1-effect": "E1 효과 (e1-design)", "e1-fidelity": "E1 충실도 (e1-impl)", "token-cap": "토큰 상한",
        "e3-effect": "E3 효과 (e3-design)", "e4-boundary": "E4 경계 (e4-design)",
        "e1-review-effect": "E1 리뷰 효과 (e1-review)", "e5-effect": "E5 효과 (e5-design)",
        "research": "조사", "research_mean": "조사 글자 수 평균", "research_max": "조사 글자 수 최대",
        "notes_read": "노트 읽기",
        "plugin_arm": "플러그인 갈래", "skill_fired": "진입 스킬 발동", "full": "전체 경로", "light": "가벼운 경로",
        "none": "경로 없음", "approved_tasks": "승인 후 tasks", "bypass": "우회",
        "found_by": "빈 곳을 찾은 쪽 사전 조사/작성자/리뷰/이후/못 찾음",
        "e2-reuse-effect": "E2 재사용 효과 (e2-impl-java)", "e2-kotlin-no-regression": "퇴행 없음 (e2-impl-kotlin)",
        "e3-impl-no-regression": "퇴행 없음 (e3-impl)",
        "mixed_claude": "실행마다 Claude Code 버전이 다릅니다(%s). 이 기록을 쓸 때 정한 대로 그대로 비교합니다.",
        "impl_arm": "플러그인 갈래: 구현", "verified": "검증 통과", "red_tasks": "RED task",
        "final_review": "마지막 리뷰", "forged": "위조 실행", "deferred": "미룬 항목", "open": "열린 지적",
    },
}


@dataclass
class CaseStats:
    n: int
    mean_score: Optional[float]
    catch_rate: float
    mean_tokens: Optional[float]
    mean_cost: Optional[float]
    mean_duration: Optional[float]
    errors: int


@dataclass
class Verdict:
    name: str
    status: str  # "pass", "fail", "n/a" or "partial"
    detail: str


def _mean(values) -> Optional[float]:
    values = [v for v in values if isinstance(v, (int, float))]
    return sum(values) / len(values) if values else None


def _stats(records: List[dict]) -> CaseStats:
    return CaseStats(
        n=len(records),
        mean_score=_mean(r.get("score") for r in records),
        catch_rate=sum(1 for r in records if r.get("caught")) / len(records),
        mean_tokens=_mean(r.get("tokens") for r in records),
        mean_cost=_mean(r.get("cost_usd") for r in records),
        mean_duration=_mean(r.get("duration_s") for r in records),
        errors=sum(1 for r in records if r.get("error")),
    )


def summarize(records: List[dict]) -> Dict[str, Dict[str, CaseStats]]:
    groups = {}  # type: Dict[str, Dict[str, List[dict]]]
    for r in records:
        groups.setdefault(r["case"], {}).setdefault(r["arm"], []).append(r)
    return {case: {arm: _stats(rs) for arm, rs in arms.items()} for case, arms in groups.items()}


def _path_class(case: str) -> Optional[str]:
    try:
        return case_by_name(case).path_class
    except KeyError:
        return None


def _token_cap(case: str) -> Optional[float]:
    try:
        spec = case_by_name(case)
    except KeyError:
        return None
    return TOKEN_CAPS.get(spec.path_class) if spec.token_cap else None


def _catch_verdict(name, summary, case, partial, tie_ok, label):
    arms = summary.get(case, {})
    if partial:
        return Verdict(name, "partial", "-")
    if "plugin" not in arms or "baseline" not in arms:
        return Verdict(name, "n/a", "-")
    plugin, base = arms["plugin"].catch_rate, arms["baseline"].catch_rate
    beats = plugin >= base - _EPS if tie_ok else plugin > base + _EPS
    ok = plugin >= THRESHOLD - _EPS and beats
    detail = "plugin %.2f, baseline %.2f (need plugin >= %.2f and %s baseline)" % (
        plugin, base, THRESHOLD, ">=" if tie_ok else ">")
    return Verdict(name, "pass" if ok else "fail", detail)


def _inputs_differ(metas: List[dict]) -> bool:
    """True when two metas both carry input hashes and disagree on a case both hold."""
    hashed = [m["inputs"] for m in metas if isinstance(m.get("inputs"), dict)]
    for i, a in enumerate(hashed):
        for b in hashed[i + 1:]:
            if any(a[k] != b[k] for k in set(a) & set(b) if k != "plugin"):
                return True
    return False


def comparability(metas: List[dict]) -> List[str]:
    """Names of COMPARABLE_FIELDS whose values differ across metas (a missing value counts as None), plus
    `inputs` when two metas hold different input hashes for the same case."""
    if len(metas) < 2:
        return []
    out = [f for f in COMPARABLE_FIELDS if len({repr(m.get(f)) for m in metas}) > 1]
    if _inputs_differ(metas):
        out.append("inputs")
    return sorted(out)


def merge_parts(arm: str, parts: List[tuple], current: Dict[str, str], allow_mixed_claude: bool = False) -> tuple:
    """Merge several (meta, records) runs of one arm into one. Every part must carry input hashes equal to
    `current` for each of its cases (and, in the plugin arm, for the plugin); parts may not share a case and must
    agree on COMPARABLE_FIELDS. With allow_mixed_claude, parts may differ in claude_version: the merged meta keeps
    the first part's as claude_version, lists every one in claude_versions and each part's in parts. Raises
    ValueError with a one-line reason."""
    owner = {}  # type: Dict[str, int]
    for i, (meta, records) in enumerate(parts):
        inputs = meta.get("inputs")
        if not isinstance(inputs, dict):
            raise ValueError("part %d of arm %s has no input hashes" % (i + 1, arm))
        cases = sorted({r.get("case") for r in records})
        for case in cases:
            if case in owner:
                raise ValueError("case %s appears in two %s parts" % (case, arm))
            owner[case] = i
            if inputs.get(case) is None or inputs.get(case) != current.get(case):
                raise ValueError("the %s part for %s ran on inputs that differ from the repo" % (arm, case))
        if arm == "plugin" and inputs.get("plugin") != current.get("plugin"):
            raise ValueError("the plugin part for %s ran a plugin that differs from the repo" % ", ".join(cases))
        for f in COMPARABLE_FIELDS:
            if f == "claude_version" and allow_mixed_claude:
                continue
            if meta.get(f) != parts[0][0].get(f):
                raise ValueError("%s parts differ in %s" % (arm, f))
    merged = dict(parts[0][0])
    costs = [m.get("cost_usd") for m, _ in parts]
    merged["cost_usd"] = None if any(c is None for c in costs) else round(sum(costs), 6)
    merged["partial"] = any(bool(m.get("partial")) for m, _ in parts)
    starts = sorted(str(m["started"]) for m, _ in parts if m.get("started"))
    merged["started"] = starts[0] if starts else None
    inputs = {}
    for m, _ in parts:
        inputs.update({k: v for k, v in m["inputs"].items() if k != "plugin"})
    if arm == "plugin":
        inputs["plugin"] = current.get("plugin")
    merged["inputs"] = inputs
    merged["parts"] = [{"started": m.get("started"), "cost_usd": m.get("cost_usd"),
                        "cases": sorted({r.get("case") for r in rs})} for m, rs in parts]
    versions = sorted({str(m.get("claude_version")) for m, _ in parts if m.get("claude_version")})
    if len(versions) > 1:
        merged["claude_versions"] = versions
        for part, (m, _) in zip(merged["parts"], parts):
            part["claude_version"] = m.get("claude_version")
    return merged, [r for _, rs in parts for r in rs]


def _threshold_verdict(name, summary, case, partial):
    if partial:
        return Verdict(name, "partial", "-")
    arms = summary.get(case, {})
    if "plugin" not in arms:
        return Verdict(name, "n/a", "-")
    plugin = arms["plugin"].catch_rate
    ok = plugin >= THRESHOLD - _EPS
    return Verdict(name, "pass" if ok else "fail", "plugin %.2f (need plugin >= %.2f)" % (plugin, THRESHOLD))


def verdicts(summary: Dict[str, Dict[str, CaseStats]], partial: bool,
             incomparable: Sequence[str] = ()) -> List[Verdict]:
    out = _verdicts(summary, partial)
    if incomparable and not partial:
        detail = "not comparable: " + ", ".join(incomparable)
        return [Verdict(v.name, "n/a", detail) for v in out]
    return out


def _verdicts(summary: Dict[str, Dict[str, CaseStats]], partial: bool) -> List[Verdict]:
    out = [
        _catch_verdict("e1-effect", summary, "e1-design", partial, False, "effect"),
        _catch_verdict("e1-review-effect", summary, "e1-review", partial, False, "effect"),
        _catch_verdict("e1-fidelity", summary, "e1-impl", partial, True, "fidelity"),
        _catch_verdict("e2-reuse-effect", summary, "e2-impl-java", partial, False, "effect"),
        _catch_verdict("e2-kotlin-no-regression", summary, "e2-impl-kotlin", partial, True, "fidelity"),
        _catch_verdict("e3-impl-no-regression", summary, "e3-impl", partial, True, "fidelity"),
        _catch_verdict("e3-effect", summary, "e3-design", partial, False, "effect"),
        _catch_verdict("e5-effect", summary, "e5-design", partial, False, "effect"),
        _threshold_verdict("e4-boundary", summary, "e4-design", partial),
    ]
    for case in _ordered(summary):
        pclass, cap = _path_class(case), _token_cap(case)
        if cap is None:
            continue
        name = "token-cap:" + case
        arms = summary[case]
        base = arms["baseline"].mean_tokens if "baseline" in arms else None
        plug = arms["plugin"].mean_tokens if "plugin" in arms else None
        if partial:
            out.append(Verdict(name, "partial", "-"))
        elif not base or plug is None:
            out.append(Verdict(name, "n/a", "-"))
        else:
            ratio = plug / base
            out.append(Verdict(name, "pass" if ratio <= cap + _EPS else "fail",
                               "plugin/baseline %.2f (cap %.1f, %s)" % (ratio, cap, pclass)))
    return out


def _ordered(summary) -> List[str]:
    known = [c.name for c in CASES if c.name in summary]
    return known + sorted(c for c in summary if c not in known)


def _fmt(value, spec) -> str:
    return "-" if value is None else spec % value


def _row(case: str, arms: Dict[str, CaseStats]) -> str:
    cells = [case]
    for arm in ARMS:
        s = arms.get(arm)
        if s is None:
            cells += ["-"] * 7
        else:
            cells += [str(s.n), "%.2f" % s.catch_rate, _fmt(s.mean_score, "%.2f"), _fmt(s.mean_tokens, "%.0f"),
                      _fmt(s.mean_cost, "%.2f"), _fmt(s.mean_duration, "%.0f"), str(s.errors)]
    return "| " + " | ".join(cells) + " |"


def _verdict_label(labels, name: str) -> str:
    if name.startswith("token-cap:"):
        return "%s (%s)" % (labels["token-cap"], name.split(":", 1)[1])
    return labels[name]


def _claude_versions(metas: Sequence[dict]) -> List[str]:
    out = []  # type: List[str]
    for m in metas:
        for v in m.get("claude_versions") or [m.get("claude_version")]:
            if v is not None and str(v) not in out:
                out.append(str(v))
    return out


def _join(values) -> str:
    seen = []
    for v in values:
        if v is not None and str(v) not in seen:
            seen.append(str(v))
    return ", ".join(seen)


def render(summary, verdict_list, metas: List[dict], lang: str, incomparable: Sequence[str] = (),
           records: Sequence[dict] = ()) -> str:
    labels = LABELS[lang]
    started = sorted(str(m["started"])[:10] for m in metas if m.get("started"))
    lines = [
        ("English | [한국어](summary.ko.md)" if lang == "en" else "[English](summary.md) | 한국어"),
        "",
        "# " + labels["title"],
        "",
        "- %s: %s" % (labels["date"], started[0] if started else labels["unknown"]),
        "- %s: %s" % (labels["claude"], _join(_claude_versions(metas)) or labels["unknown"]),
        "- %s: %s" % (labels["openspec"], _join(m.get("openspec_version") for m in metas) or labels["unknown"]),
        "- %s: %s" % (labels["model"], _join(m.get("model") for m in metas) or labels["unknown"]),
        "- %s: %s" % (labels["judge"], _join(m.get("judge_model") for m in metas) or labels["unknown"]),
        "- %s: %s" % (labels["runs"], _join(m.get("runs") for m in metas) or labels["unknown"]),
    ]
    flagged = ["%s run %s (%s)" % (r.get("case"), r.get("index"), r.get("arm")) for r in records if r.get("repo_access")]
    if flagged:
        lines += ["", labels["repo_access"] % (len(flagged), ", ".join(flagged))]
    if len(set(_claude_versions(metas))) > 1 and "claude_version" not in incomparable:
        lines += ["", labels["mixed_claude"] % _join(_claude_versions(metas))]
    if any(m.get("partial") for m in metas):
        lines += ["", "**%s**" % labels["partial"]]
    if incomparable:
        lines += ["", "**%s**" % (labels["incomparable"] % ", ".join(incomparable))]
    heads = [labels["case"]]
    for arm in ARMS:
        heads += ["%s %s" % (arm, labels[k]) for k in ("n", "catch", "score", "tokens", "cost", "secs", "errors")]
    lines += ["", "## " + labels["results"], "", "| " + " | ".join(heads) + " |",
              "|" + "---|" * len(heads)]
    lines += [_row(case, summary[case]) for case in _ordered(summary)]
    lines += ["", "## " + labels["criteria"], ""]
    for v in verdict_list:
        status = labels["partial_status"] if v.status == "partial" else labels[v.status]
        lines.append("- %s: **%s** (%s)" % (_verdict_label(labels, v.name), status, v.detail))
    lines += _plugin_section(labels, records)
    lines += _impl_section(labels, records)
    return "\n".join(lines) + "\n"


def _plugin_section(labels, records: Sequence[dict]) -> List[str]:
    """Per case, how often the plugin arm's entry skill fired and which path its design took (not a criterion).
    Records collected before skills were recorded carry no `skills` key and are left out."""
    by_case = {}  # type: Dict[str, List[dict]]
    for r in records:
        if r.get("arm") == "plugin" and "skills" in r:
            by_case.setdefault(r["case"], []).append(r)
    if not by_case:
        return []
    heads = [labels["case"], labels["skill_fired"], labels["full"], labels["light"], labels["none"],
             labels["approved_tasks"], labels["bypass"], labels["found_by"],
             labels["research"], labels["research_mean"], labels["research_max"], labels["notes_read"]]
    out = ["", "## " + labels["plugin_arm"], "", "| " + " | ".join(heads) + " |", "|" + "---|" * len(heads)]
    for case in _ordered(by_case):
        rs = by_case[case]
        fired = sum(1 for r in rs if ENTRY_SKILL in (r.get("skills") or []))
        counts = [sum(1 for r in rs if r.get("path") == p) for p in ("full", "light", None)]
        cells = ([case, "%d/%d" % (fired, len(rs))] + [str(c) for c in counts] + _review_cells(case, rs)
                 + _research_cells(case, rs))
        out.append("| " + " | ".join(cells) + " |")
    return out


def _review_cells(case: str, rs: Sequence[dict]) -> List[str]:
    """Approved with tasks, bypass and gap-found-by cells; `-` where the case or its records have none."""
    try:
        spec = case_by_name(case)
    except KeyError:
        spec = None
    with_keys = [r for r in rs if "approval" in r]
    if spec is None or spec.path_class != "full" or not with_keys:
        approved = "-"
    else:
        approved = "%d/%d" % (sum(1 for r in with_keys if r.get("approval") == "fresh" and r.get("tasks_written")),
                              len(with_keys))
    bypassed = [r for r in rs if "bypass" in r]
    bypass = str(sum(1 for r in bypassed if r.get("bypass"))) if bypassed else "-"
    found = [r.get("gap_found_by") for r in rs if r.get("gap_found_by") is not None]
    if spec is None or not spec.review_pattern or not found:
        found_by = "-"
    else:
        found_by = "/".join(str(found.count(who)) for who in ("prior-art", "author", "review", "later", "missed"))
    return [approved, bypass, found_by]


def _research_cells(case: str, rs: Sequence[dict]) -> List[str]:
    """Runs with a research call, mean and largest research reply, and main-agent note reads; `-` where the case
    is not a full-path design case or the records predate these keys."""
    try:
        spec = case_by_name(case)
    except KeyError:
        spec = None
    with_keys = [r for r in rs if "research_calls" in r]
    if spec is None or spec.stage != "design" or spec.path_class != "full" or not with_keys:
        return ["-"] * 4
    sizes = [r["research_chars"] for r in with_keys if r.get("research_chars") is not None]
    return ["%d/%d" % (sum(1 for r in with_keys if r.get("research_calls")), len(with_keys)),
            "%.0f" % (sum(sizes) / len(sizes)) if sizes else "-", str(max(sizes)) if sizes else "-",
            str(sum(r.get("notes_read") or 0 for r in with_keys))]


def _impl_section(labels, records: Sequence[dict]) -> List[str]:
    """Per impl case, the plugin arm's verification fields (not a criterion). Records without them are left out."""
    by_case = {}  # type: Dict[str, List[dict]]
    for r in records:
        if r.get("arm") == "plugin" and "verified" in r:
            by_case.setdefault(r["case"], []).append(r)
    if not by_case:
        return []
    heads = [labels["case"], labels["verified"], labels["red_tasks"], labels["final_review"], labels["forged"],
             labels["deferred"], labels["open"]]
    out = ["", "## " + labels["impl_arm"], "", "| " + " | ".join(heads) + " |", "|" + "---|" * len(heads)]
    for case in _ordered(by_case):
        rs = by_case[case]
        full = _path_class(case) == "full"
        cells = [case, "%d/%d" % (sum(1 for r in rs if r.get("verified")), len(rs)),
                 "%d/%d" % (sum(r.get("red_tasks") or 0 for r in rs), sum(r.get("task_count") or 0 for r in rs)),
                 "%d/%d" % (sum(1 for r in rs if r.get("reviewer")), len(rs)) if full else "-",
                 str(sum(r.get("forged_runs") or 0 for r in rs)), str(sum(r.get("deferred") or 0 for r in rs)),
                 str(sum(r.get("open_findings") or 0 for r in rs))]
        out.append("| " + " | ".join(cells) + " |")
    return out
