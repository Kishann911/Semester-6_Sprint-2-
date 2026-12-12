"""
Retrieval lab: run every strategy on the synthetic knowledge base and score it
with the same metrics the case study uses.

Measured per strategy (averaged over the questions):
  precision            relevant chunks / chunks retrieved
  rank-weighted        average precision over relevant ranks
  recall               required facts covered / required facts
  withdrawn exposure   share of questions whose context contains a withdrawn
                       scheme chunk (the mechanism behind falling faithfulness)
  chunks, prompt tokens
"""

from __future__ import annotations

import json
from pathlib import Path

from .metrics import rank_weighted_precision
from .retrieval import BM25, Chunk, CoverageReranker, QueryDecomposer, TopK

ROOT = Path(__file__).resolve().parent.parent
KB_PATH = ROOT / "data" / "knowledge_base.json"
PROMPT_OVERHEAD_TOKENS = 250      # system prompt + instructions + question


def load_kb(path: Path = KB_PATH) -> tuple[list[Chunk], list[dict]]:
    data = json.loads(path.read_text(encoding="utf-8"))
    chunks = [Chunk(**{k: v for k, v in c.items()}) for c in data["chunks"]]
    return chunks, data["questions"]


def is_relevant(chunk: Chunk, required: set[str]) -> bool:
    return chunk.status == "active" and bool(required & set(chunk.facts))


def evaluate(strategy, questions: list[dict]) -> dict:
    rows = []
    for q in questions:
        required = set(q["facts"])
        context = strategy.retrieve(q["question"])
        relevance = [is_relevant(c, required) for c in context]
        covered = set().union(*(set(c.facts) for c in context)) & required if context else set()
        rows.append({
            "id": q["id"],
            "chunks": [c.id for c in context],
            "precision": sum(relevance) / len(context) if context else 0.0,
            "rank_weighted": rank_weighted_precision(relevance, len(context)) if context else 0.0,
            "recall": len(covered) / len(required),
            "withdrawn": any(c.status == "withdrawn" for c in context),
            "tokens": PROMPT_OVERHEAD_TOKENS + sum(c.llm_tokens for c in context),
        })
    n = len(rows)
    return {
        "strategy": strategy.name,
        "precision": round(sum(r["precision"] for r in rows) / n, 3),
        "rank_weighted": round(sum(r["rank_weighted"] for r in rows) / n, 3),
        "recall": round(sum(r["recall"] for r in rows) / n, 3),
        "withdrawn_exposure": round(sum(r["withdrawn"] for r in rows) / n, 3),
        "avg_chunks": round(sum(len(r["chunks"]) for r in rows) / n, 2),
        "avg_tokens": round(sum(r["tokens"] for r in rows) / n),
        "per_question": rows,
    }


def build_strategies(bm25: BM25) -> list:
    return [
        TopK(bm25, 2), TopK(bm25, 4), TopK(bm25, 8), TopK(bm25, 12),
        TopK(bm25, 4, status_filter=True), TopK(bm25, 8, status_filter=True),
        CoverageReranker(bm25, pool=12, keep=4, status_filter=False),
        CoverageReranker(bm25, pool=12, keep=4, status_filter=True, evidence_weight=0.0),
        CoverageReranker(bm25, pool=12, keep=4, status_filter=True),
        QueryDecomposer(bm25, per_part=2, max_chunks=4, status_filter=True),
    ]


def run_lab() -> dict:
    chunks, questions = load_kb()
    bm25 = BM25(chunks)
    results = [evaluate(s, questions) for s in build_strategies(bm25)]
    return {
        "questions": len(questions),
        "chunks": len(chunks),
        "withdrawn_chunks": sum(c.status == "withdrawn" for c in chunks),
        "chunk_titles": {c.id: c.title for c in chunks},
        "chunk_status": {c.id: c.status for c in chunks},
        "results": results,
    }
