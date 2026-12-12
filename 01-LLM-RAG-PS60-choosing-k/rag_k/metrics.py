"""
RAGAS-style retrieval metrics, written out so every number can be checked by hand.

    simple context precision   = relevant chunks in top-k / k
    rank-weighted precision    = mean of precision@i over the ranks i (≤ k) that hold a relevant chunk
                                 (this is Average Precision; it rewards putting relevant chunks first)
    context recall             = required facts present in top-k / required facts
"""

from __future__ import annotations

from typing import Iterable, Sequence


def precision_at(relevance: Sequence[bool], k: int) -> float:
    """Fraction of the first k chunks that are relevant."""
    if k <= 0:
        raise ValueError("k must be positive")
    return sum(relevance[:k]) / k


def rank_weighted_precision(relevance: Sequence[bool], k: int) -> float:
    """Average of precision@i at every rank i ≤ k holding a relevant chunk (0 if none)."""
    hits = [precision_at(relevance, i) for i in range(1, min(k, len(relevance)) + 1) if relevance[i - 1]]
    return sum(hits) / len(hits) if hits else 0.0


def context_recall(facts_per_chunk: Sequence[Iterable[str]], required: Iterable[str], k: int) -> float:
    """Share of the required facts that appear somewhere in the first k chunks."""
    required = set(required)
    if not required:
        raise ValueError("a question needs at least one required fact")
    covered = set().union(*map(set, facts_per_chunk[:k])) if k else set()
    return len(covered & required) / len(required)


def precision_trace(relevance: Sequence[bool], k: int) -> list[str]:
    """Human-readable working, e.g. ['P@1 = 1/1', 'P@3 = 2/3'] (for reports)."""
    steps, seen = [], 0
    for i in range(1, min(k, len(relevance)) + 1):
        if relevance[i - 1]:
            seen += 1
            steps.append(f"P@{i} = {seen}/{i}")
    return steps
