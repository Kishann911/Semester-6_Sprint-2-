"""
Problem Statement 60 – every task computed from the case-study tables.

Nothing here is hard-coded as an answer: change a table value and every
result (and the recommendation) follows.
"""

from __future__ import annotations

from dataclasses import dataclass

from .metrics import context_recall, precision_at, precision_trace, rank_weighted_precision

# ---------------------------------------------------------------- Table 80.1
QUESTION = ("What subsidy and maximum pond area apply to biofloc units, "
            "and what is the application deadline?")
REQUIRED_FACTS = ("F1", "F2", "F3")   # F1 subsidy rate, F2 maximum area, F3 deadline


@dataclass(frozen=True)
class RankedChunk:
    rank: int
    title: str
    relevant: bool
    facts: tuple[str, ...]


TABLE_80_1 = [
    RankedChunk(1, "Scheme overview", True, ("F1",)),
    RankedChunk(2, "Biofloc tank design", False, ()),
    RankedChunk(3, "Eligibility and limits", True, ("F2",)),
    RankedChunk(4, "Feed management", False, ()),
    RankedChunk(5, "Old 2022 scheme (withdrawn)", False, ()),
    RankedChunk(6, "Application process", True, ("F3",)),
    RankedChunk(7, "Disease control", False, ()),
    RankedChunk(8, "Subsidy FAQ", True, ("F1",)),
]

# ---------------------------------------------------------------- Table 80.2
@dataclass(frozen=True)
class KSetting:
    k: int
    context_precision: float
    context_recall: float
    faithfulness: float
    answer_correctness: float
    prompt_tokens: int
    p95_latency_s: float


TABLE_80_2 = [
    KSetting(2, 0.71, 0.58, 0.93, 0.61, 1_100, 2.1),
    KSetting(4, 0.62, 0.79, 0.91, 0.76, 1_900, 2.6),
    KSetting(8, 0.47, 0.91, 0.86, 0.80, 3_500, 3.4),
    KSetting(12, 0.36, 0.94, 0.80, 0.77, 5_100, 4.3),
]

QUESTIONS_PER_MONTH = 40_000
RUPEES_PER_MILLION_INPUT_TOKENS = 30.0
P95_LIMIT_S = 3.5


# ------------------------------------------------------------- Task 80.1
def task_80_1(ks=(2, 4, 8)) -> list[dict]:
    relevance = [c.relevant for c in TABLE_80_1]
    facts = [c.facts for c in TABLE_80_1]
    rows = []
    for k in ks:
        rows.append({
            "k": k,
            "relevant_in_top_k": sum(relevance[:k]),
            "simple_precision": precision_at(relevance, k),
            "rank_weighted_precision": rank_weighted_precision(relevance, k),
            "rank_weighted_working": precision_trace(relevance, k),
            "facts_covered": sorted(set().union(*map(set, facts[:k])) & set(REQUIRED_FACTS)),
            "context_recall": context_recall(facts, REQUIRED_FACTS, k),
        })
    return rows


# ------------------------------------------------------------- Task 80.3
def monthly_input_cost(setting: KSetting, questions: int = QUESTIONS_PER_MONTH,
                       price_per_million: float = RUPEES_PER_MILLION_INPUT_TOKENS) -> float:
    return setting.prompt_tokens * questions / 1_000_000 * price_per_million


def task_80_3a(questions: int = QUESTIONS_PER_MONTH,
               price_per_million: float = RUPEES_PER_MILLION_INPUT_TOKENS) -> list[dict]:
    return [{
        "k": s.k,
        "monthly_tokens": s.prompt_tokens * questions,
        "monthly_cost_rs": monthly_input_cost(s, questions, price_per_million),
        "correct_answers": s.answer_correctness * questions,
        "cost_per_correct_answer_rs": monthly_input_cost(s, questions, price_per_million) / (s.answer_correctness * questions),
    } for s in TABLE_80_2]


def marginal_cost(from_k: int, to_k: int, questions: int = QUESTIONS_PER_MONTH,
                  price_per_million: float = RUPEES_PER_MILLION_INPUT_TOKENS) -> dict:
    """Extra rupees per extra correct answer when moving from one k to another."""
    a, b = _setting(from_k), _setting(to_k)
    extra_cost = monthly_input_cost(b, questions, price_per_million) - monthly_input_cost(a, questions, price_per_million)
    extra_correct = (b.answer_correctness - a.answer_correctness) * questions
    return {
        "from_k": from_k, "to_k": to_k,
        "extra_cost_rs": extra_cost,
        "extra_correct_answers": extra_correct,
        "rs_per_extra_correct": extra_cost / extra_correct if extra_correct > 0 else None,
        "dominated": extra_correct <= 0 < extra_cost,    # pays more for fewer correct answers
    }


# ------------------------------------------------------------- Task 80.4a
def choose_k(p95_limit_s: float = P95_LIMIT_S, settings=TABLE_80_2) -> dict:
    """Decision rule: among settings that meet the latency limit, maximise answer
    correctness; break ties on lower cost. Also report how close we are to the limit."""
    feasible = [s for s in settings if s.p95_latency_s <= p95_limit_s]
    if not feasible:
        return {"k": None, "reason": "no setting meets the latency limit"}
    best = max(feasible, key=lambda s: (s.answer_correctness, -s.prompt_tokens))
    return {
        "k": best.k,
        "feasible_ks": [s.k for s in feasible],
        "excluded_ks": [s.k for s in settings if s not in feasible],
        "answer_correctness": best.answer_correctness,
        "latency_headroom_s": round(p95_limit_s - best.p95_latency_s, 3),
    }


def _setting(k: int) -> KSetting:
    for s in TABLE_80_2:
        if s.k == k:
            return s
    raise KeyError(k)
