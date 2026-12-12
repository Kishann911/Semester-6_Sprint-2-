"""python -m unittest discover -s tests -v"""

import unittest

from rag_k import case_study as cs
from rag_k.lab import load_kb, run_lab
from rag_k.metrics import context_recall, precision_at, rank_weighted_precision
from rag_k.retrieval import BM25, CoverageReranker, QueryDecomposer, TopK, tokenize


class Task801(unittest.TestCase):
    def setUp(self):
        self.rows = {r["k"]: r for r in cs.task_80_1()}

    def test_simple_precision(self):
        for k in (2, 4, 8):
            self.assertAlmostEqual(self.rows[k]["simple_precision"], 0.5)

    def test_rank_weighted_precision(self):
        self.assertAlmostEqual(self.rows[2]["rank_weighted_precision"], 1.0)
        self.assertAlmostEqual(self.rows[4]["rank_weighted_precision"], (1 + 2 / 3) / 2)
        self.assertAlmostEqual(self.rows[8]["rank_weighted_precision"], (1 + 2 / 3 + 3 / 6 + 4 / 8) / 4)

    def test_context_recall(self):
        self.assertAlmostEqual(self.rows[2]["context_recall"], 1 / 3)
        self.assertAlmostEqual(self.rows[4]["context_recall"], 2 / 3)
        self.assertAlmostEqual(self.rows[8]["context_recall"], 1.0)


class Task803(unittest.TestCase):
    def test_monthly_costs(self):
        costs = {r["k"]: r["monthly_cost_rs"] for r in cs.task_80_3a()}
        self.assertEqual(costs, {2: 1320.0, 4: 2280.0, 8: 4200.0, 12: 6120.0})

    def test_marginal_cost_4_to_8(self):
        m = cs.marginal_cost(4, 8)
        self.assertAlmostEqual(m["extra_cost_rs"], 1920.0)
        self.assertAlmostEqual(m["extra_correct_answers"], 1600.0)
        self.assertAlmostEqual(m["rs_per_extra_correct"], 1.20)

    def test_k12_is_dominated(self):
        self.assertTrue(cs.marginal_cost(8, 12)["dominated"])


class Task804(unittest.TestCase):
    def test_choice_under_3_5s(self):
        d = cs.choose_k(3.5)
        self.assertEqual(d["k"], 8)
        self.assertEqual(d["excluded_ks"], [12])

    def test_tighter_limit_changes_choice(self):
        self.assertEqual(cs.choose_k(3.0)["k"], 4)
        self.assertEqual(cs.choose_k(2.0)["k"], None)


class MetricEdgeCases(unittest.TestCase):
    def test_no_relevant_chunk(self):
        self.assertEqual(rank_weighted_precision([False, False], 2), 0.0)

    def test_k_must_be_positive(self):
        with self.assertRaises(ValueError):
            precision_at([True], 0)

    def test_recall_needs_facts(self):
        with self.assertRaises(ValueError):
            context_recall([["F1"]], [], 1)


class RetrievalLab(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.chunks, cls.questions = load_kb()
        cls.bm25 = BM25(cls.chunks)
        cls.results = {r["strategy"]: r for r in run_lab()["results"]}

    def test_tokenizer_stems_and_drops_stopwords(self):
        self.assertEqual(tokenize("What are the subsidies for ponds?"), ["subsidy", "pond"])

    def test_status_filter_never_returns_withdrawn(self):
        for strategy in (TopK(self.bm25, 12, status_filter=True), CoverageReranker(self.bm25),
                         QueryDecomposer(self.bm25)):
            for q in self.questions:
                self.assertTrue(all(c.status == "active" for c in strategy.retrieve(q["question"])))

    def test_precision_falls_and_recall_rises_with_k(self):
        p = [self.results[f"top-{k}"]["precision"] for k in (2, 4, 8, 12)]
        r = [self.results[f"top-{k}"]["recall"] for k in (2, 4, 8, 12)]
        self.assertEqual(p, sorted(p, reverse=True))
        self.assertEqual(r, sorted(r))

    def test_withdrawn_exposure_grows_with_k(self):
        w = [self.results[f"top-{k}"]["withdrawn_exposure"] for k in (2, 4, 8, 12)]
        self.assertEqual(w, sorted(w))

    def test_proposed_pipeline_meets_the_goal(self):
        """Recall near k=8, precision at least k=4, tokens near k=4, no withdrawn chunks."""
        best = self.results["filter + rerank 12→4"]
        self.assertGreaterEqual(best["recall"], self.results["top-8"]["recall"] - 0.05)
        self.assertGreaterEqual(best["precision"], self.results["top-4"]["precision"])
        self.assertLess(best["avg_tokens"], self.results["top-8"]["avg_tokens"] * 0.8)
        self.assertEqual(best["withdrawn_exposure"], 0.0)

    def test_reranker_keeps_at_most_four(self):
        reranker = CoverageReranker(self.bm25, pool=12, keep=4)
        self.assertLessEqual(len(reranker.retrieve(cs.QUESTION)), 4)

    def test_decomposer_plans_three_parts_for_the_case_question(self):
        self.assertEqual(len(QueryDecomposer(self.bm25).plan(cs.QUESTION)), 3)


if __name__ == "__main__":
    unittest.main()
