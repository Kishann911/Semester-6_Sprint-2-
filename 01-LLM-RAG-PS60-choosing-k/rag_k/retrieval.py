"""
A small, dependency-free retrieval stack for testing the Task 80.4(b) proposals.

    BM25 (lexical retriever)
      └─ StatusFilter         drop chunks whose metadata says "withdrawn"   (proposal 2)
      └─ CoverageReranker     retrieve 12, keep the best 4 that together
                              cover the most of the question             (proposal 1)
      └─ QueryDecomposer      split multi-part questions, retrieve per
                              part, merge                                (agentic extension)

The reranker is a transparent stand-in for a cross-encoder: it scores each
candidate on relevance (BM25) *and* on how many still-uncovered question terms
it adds. That second part is what lets 4 chunks reach the recall of 8.
"""

from __future__ import annotations

import math
import re
from collections import Counter
from dataclasses import dataclass, field

STOPWORDS = frozenset("""
a an and are as at be by can do does for from get how i in is it its many much my
of on or should the to what when which who with each must use given any much this that there
""".split())


def tokenize(text: str) -> list[str]:
    words = re.findall(r"[a-z0-9]+", text.lower())
    return [_stem(w) for w in words if w not in STOPWORDS]


def _stem(word: str) -> str:
    for suffix in ("ing", "ies", "es", "s"):
        if len(word) > len(suffix) + 2 and word.endswith(suffix):
            return word[: -len(suffix)] + ("y" if suffix == "ies" else "")
    return word


@dataclass
class Chunk:
    id: str
    title: str
    text: str
    status: str = "active"
    scheme: str = ""
    facts: list[str] = field(default_factory=list)

    @property
    def tokens(self) -> list[str]:
        return tokenize(self.title + " " + self.text)

    @property
    def llm_tokens(self) -> int:
        """Rough LLM token estimate (≈ 1.35 tokens per English word)."""
        return round(len((self.title + " " + self.text).split()) * 1.35)


class BM25:
    def __init__(self, chunks: list[Chunk], k1: float = 1.5, b: float = 0.75) -> None:
        self.chunks = chunks
        self.k1, self.b = k1, b
        self.docs = [Counter(c.tokens) for c in chunks]
        self.lengths = [sum(d.values()) for d in self.docs]
        self.avg_len = sum(self.lengths) / len(self.lengths)
        df = Counter(t for d in self.docs for t in d)
        n = len(chunks)
        self.idf = {t: math.log(1 + (n - f + 0.5) / (f + 0.5)) for t, f in df.items()}

    def score(self, query_terms: list[str], index: int) -> float:
        doc, length, total = self.docs[index], self.lengths[index], 0.0
        for t in query_terms:
            tf = doc.get(t, 0)
            if tf:
                total += self.idf[t] * tf * (self.k1 + 1) / (tf + self.k1 * (1 - self.b + self.b * length / self.avg_len))
        return total

    def search(self, query: str, top_n: int, allowed=None) -> list[tuple[Chunk, float]]:
        terms = tokenize(query)
        scored = [(c, self.score(terms, i)) for i, c in enumerate(self.chunks)
                  if allowed is None or allowed(c)]
        scored.sort(key=lambda pair: (-pair[1], pair[0].id))
        return scored[:top_n]


# --------------------------------------------------------------- strategies
def active_only(chunk: Chunk) -> bool:
    """Proposal 2: metadata status filter, applied BEFORE ranking."""
    return chunk.status == "active"


class Strategy:
    name = "strategy"
    def retrieve(self, question: str) -> list[Chunk]:
        raise NotImplementedError


class TopK(Strategy):
    def __init__(self, bm25: BM25, k: int, status_filter: bool = False) -> None:
        self.bm25, self.k, self.status_filter = bm25, k, status_filter
        self.name = f"{'filter + ' if status_filter else ''}top-{k}"

    def retrieve(self, question: str) -> list[Chunk]:
        allowed = active_only if self.status_filter else None
        return [c for c, _ in self.bm25.search(question, self.k, allowed)]


class CoverageReranker(Strategy):
    """Proposal 1: retrieve ``pool`` candidates, greedily keep ``keep`` of them.

    gain(c) = w_rel      · bm25(c) / max_bm25
            + w_cover    · idf-weight of question terms c adds that the kept
                           chunks do not cover yet               (diversity)
            + w_evidence · answer evidence: does c state concrete values
                           (numbers, %, dates, units)?           (answers vs. chatter)

    The evidence term is a transparent stand-in for what a cross-encoder
    learns: a success story that repeats "biofloc subsidy training" is on-topic
    but answers nothing. Set ``evidence_weight=0`` for the coverage-only ablation.
    """

    def __init__(self, bm25: BM25, pool: int = 12, keep: int = 4, status_filter: bool = True,
                 relevance_weight: float = 0.45, evidence_weight: float = 0.2) -> None:
        self.bm25, self.pool, self.keep = bm25, pool, keep
        self.status_filter = status_filter
        self.relevance_weight, self.evidence_weight = relevance_weight, evidence_weight
        self.cover_weight = 1 - relevance_weight - evidence_weight
        label = "rerank" if evidence_weight else "coverage-only rerank"
        self.name = f"{'filter + ' if status_filter else ''}{label} {pool}→{keep}"

    def retrieve(self, question: str) -> list[Chunk]:
        allowed = active_only if self.status_filter else None
        candidates = self.bm25.search(question, self.pool, allowed)
        if not candidates:
            return []
        query_terms = set(tokenize(question))
        weight = {t: self.bm25.idf.get(t, 0.0) for t in query_terms}
        total_weight = sum(weight.values()) or 1.0
        top_score = candidates[0][1] or 1.0
        covered: set[str] = set()
        kept: list[Chunk] = []
        remaining = list(candidates)
        while remaining and len(kept) < self.keep:
            def gain(pair):
                chunk, score = pair
                new_terms = (set(chunk.tokens) & query_terms) - covered
                coverage = sum(weight[t] for t in new_terms) / total_weight
                return (self.relevance_weight * score / top_score
                        + self.cover_weight * coverage
                        + self.evidence_weight * answer_evidence(chunk))
            best = max(remaining, key=gain)
            remaining.remove(best)
            kept.append(best[0])
            covered |= set(best[0].tokens) & query_terms
        return kept


VALUE_PATTERN = re.compile(
    r"\d+(?:[.,]\d+)?\s*(?:percent|%|lakh|hectare|ha|mm|mg|kg|kilogram|milligram|millilitre|metre|day|hour|month|year|degree)"
    r"|\b\d{1,2}\s+(?:january|february|march|april|may|june|july|august|september|october|november|december)\s+\d{4}",
    re.IGNORECASE)


def answer_evidence(chunk: Chunk) -> float:
    """0..1 – how many concrete values (quantities with units, full dates) the chunk states."""
    return min(1.0, len(VALUE_PATTERN.findall(chunk.text)) / 3)


class QueryDecomposer(Strategy):
    """Agentic extension: plan sub-questions, retrieve for each, merge.

    "What subsidy and maximum pond area apply to biofloc units, and what is the
    application deadline?"  →  ["What subsidy", "maximum pond area apply to biofloc
    units", "what is the application deadline"]. Each sub-query is scored together
    with the whole question (weight 0.3) so it keeps the topic ("biofloc").
    """

    SPLIT = re.compile(r",|\band\b|\?|;")

    def __init__(self, bm25: BM25, per_part: int = 2, max_chunks: int = 4, status_filter: bool = True) -> None:
        self.bm25, self.per_part, self.max_chunks, self.status_filter = bm25, per_part, max_chunks, status_filter
        self.name = f"{'filter + ' if status_filter else ''}decompose (≤{max_chunks})"

    def plan(self, question: str) -> list[str]:
        parts = [p.strip() for p in self.SPLIT.split(question) if len(tokenize(p)) >= 1]
        return parts or [question]

    def retrieve(self, question: str) -> list[Chunk]:
        whole = tokenize(question)
        per_part_results = []
        for part in self.plan(question):
            terms = tokenize(part)
            scored = [(c, self.bm25.score(terms, i) + 0.3 * self.bm25.score(whole, i))
                      for i, c in enumerate(self.bm25.chunks)
                      if not self.status_filter or active_only(c)]
            scored.sort(key=lambda pair: (-pair[1], pair[0].id))
            per_part_results.append([c for c, s in scored[: self.per_part] if s > 0])
        merged: list[Chunk] = []
        for rank in range(self.per_part):               # round-robin: best of each part first
            for results in per_part_results:
                if rank < len(results) and results[rank] not in merged:
                    merged.append(results[rank])
        return merged[: self.max_chunks]
