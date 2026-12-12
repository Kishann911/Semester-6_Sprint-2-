"""
Content filter built on the Aho–Corasick automaton.

    blocklist rules ──► normaliser ──► automaton (built once)
    post ──► normaliser ──► automaton.find_all ──► map spans back
                                             └──► word-boundary check
                                             └──► verdict / masking
"""

from __future__ import annotations

import csv
from dataclasses import dataclass, field
from pathlib import Path
from typing import Iterable

from .automaton import AhoCorasick
from .normalizer import TextNormalizer, is_word_char

SEVERITY_VERDICT = {0: "ALLOW", 1: "ALLOW_WITH_WARNING", 2: "HOLD_FOR_REVIEW", 3: "BLOCK"}


@dataclass(frozen=True, slots=True)
class Rule:
    rule_id: int
    phrase: str
    language: str = "und"
    category: str = "general"
    severity: int = 2            # 1 = warn, 2 = review, 3 = block
    whole_word: bool = False     # only match when not glued to other letters


@dataclass(frozen=True, slots=True)
class FilterMatch:
    rule: Rule
    start: int                   # position in the ORIGINAL post
    end: int
    matched_text: str            # exactly what the user typed (e.g. "FR​EE")


@dataclass(slots=True)
class ScanReport:
    text: str
    matches: list[FilterMatch] = field(default_factory=list)

    @property
    def max_severity(self) -> int:
        return max((m.rule.severity for m in self.matches), default=0)

    @property
    def verdict(self) -> str:
        return SEVERITY_VERDICT[self.max_severity]

    @property
    def languages(self) -> list[str]:
        return sorted({m.rule.language for m in self.matches})

    def summary(self) -> str:
        if not self.matches:
            return "ALLOW – no blocked phrases found"
        ids = ", ".join(str(m.rule.rule_id) for m in self.matches)
        return f"{self.verdict} – {len(self.matches)} match(es); rule ids [{ids}]"


class ContentFilter:
    """Scan posts against a (large) multi-language blocklist."""

    def __init__(self, rules: Iterable[Rule], normalizer: TextNormalizer | None = None) -> None:
        self.normalizer = normalizer or TextNormalizer()
        self.rules: dict[int, Rule] = {}
        self.automaton = AhoCorasick()
        for rule in rules:
            if rule.rule_id in self.rules:
                raise ValueError(f"duplicate rule id {rule.rule_id}")
            key = self.normalizer.normalize_pattern(rule.phrase)
            if not key:
                raise ValueError(f"rule {rule.rule_id} is empty after normalisation")
            self.rules[rule.rule_id] = rule
            self.automaton.add_pattern(key, pattern_id=rule.rule_id)
        self.automaton.build()

    @classmethod
    def from_csv(cls, path: str | Path, normalizer: TextNormalizer | None = None) -> "ContentFilter":
        """CSV columns: id, phrase, language, category, severity, whole_word."""
        with open(path, newline="", encoding="utf-8") as handle:
            rows = [r for r in csv.DictReader(handle) if r.get("id", "").strip() and not r["id"].startswith("#")]
        rules = [
            Rule(
                rule_id=int(row["id"]),
                phrase=row["phrase"],
                language=row.get("language") or "und",
                category=row.get("category") or "general",
                severity=int(row.get("severity") or 2),
                whole_word=(row.get("whole_word") or "").strip().lower() in {"1", "true", "yes", "y"},
            )
            for row in rows
        ]
        return cls(rules, normalizer)

    # ------------------------------------------------------------------ scan
    def scan(self, text: str) -> ScanReport:
        """Every occurrence, overlapping ones included, ordered by position."""
        normalized = self.normalizer.normalize(text)
        report = ScanReport(text)
        seen: set[tuple[int, int, int]] = set()
        for match in self.automaton.find_all(normalized.text):
            start, end = normalized.to_original_span(match.start, match.end)
            rule = self.rules[match.pattern_id]
            if rule.whole_word and not _on_word_boundary(text, start, end):
                continue
            key = (rule.rule_id, start, end)
            if key in seen:      # e.g. "ß" -> "ss" can map two spans onto one
                continue
            seen.add(key)
            report.matches.append(FilterMatch(rule, start, end, text[start:end]))
        report.matches.sort(key=lambda m: (m.start, -(m.end - m.start), m.rule.rule_id))
        return report

    def mask(self, text: str, mask_char: str = "*", min_severity: int = 1) -> str:
        """Replace every matched character (union of all overlapping spans)."""
        report = self.scan(text)
        hidden = [False] * len(text)
        for m in report.matches:
            if m.rule.severity >= min_severity:
                for i in range(m.start, m.end):
                    hidden[i] = True
        return "".join(
            mask_char if flag and not ch.isspace() else ch
            for ch, flag in zip(text, hidden)
        )


def _on_word_boundary(text: str, start: int, end: int) -> bool:
    before_ok = start == 0 or not is_word_char(text[start - 1])
    after_ok = end == len(text) or not is_word_char(text[end])
    return before_ok and after_ok
