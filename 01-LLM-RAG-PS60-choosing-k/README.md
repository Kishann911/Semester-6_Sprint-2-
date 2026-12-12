<div align="center">

<img src="docs/hero-chilika-rag.jpg" alt="Chilika Fisheries Development Board RAG Assistant" width="100%" />

# Problem Statement 60 — Choosing *k* for a Fishery RAG Assistant

### **Context Precision, Context Recall, Faithfulness, Latency & Cost Economics (CO5)**

[![Theme](https://img.shields.io/badge/PDF%20Dossier-Glassmorphism-06B6D4?style=for-the-badge)](LLM-RAG-PS60-Chilika-Fisheries-Case-Study.pdf)
[![Python](https://img.shields.io/badge/Python-3.10%2B%20Stdlib%20Only-10B981?style=for-the-badge&logo=python&logoColor=white)](rag_k/)
[![Tests](https://img.shields.io/badge/Unit%20Tests-18%20%2F%2018%20Passing-0284C7?style=for-the-badge)](tests/test_case_study.py)
[![Student](https://img.shields.io/badge/Kishan%20Ravindranath%20Ojha-1500096724160-0F172A?style=for-the-badge)](../README.md)

[Open PDF Case Study](LLM-RAG-PS60-Chilika-Fisheries-Case-Study.pdf) &bull; [Interactive Dashboard](dashboard/index.html) &bull; [Lab Results JSON](results/lab_results.json) &bull; [Back to Sprint 2 Hub](../README.md)

</div>

---

> **Executive Recommendation:** Under the **3.5 s p95 latency limit**, choose **`k = 8`** immediately — it maximizes answer correctness (**0.80**) at **Rs. 1.20** per extra correct answer. Then upgrade retrieval to **`Status Pre-Filter → Retrieve 12 → Rerank 4`**, achieving `k = 8` recall (**0.956**) at `k = 4` prompt size, lower cost, and **0%** exposure to withdrawn schemes.

---

## 1. The Problem Statement (Plain English)

The **Chilika Fisheries Development Board** built a RAG (Retrieval-Augmented Generation) chatbot to help fish farmers with **biofloc subsidies, pond area caps, application deadlines, feed management, and disease control**.

Instead of generating from memory, the AI searches government circulars, retrieves the top ***k* chunks** (text snippets), and writes an answer. Across **120 evaluated farmer questions**, production complaints revealed three failures:

<table>
  <tr>
    <td width="33.3%" valign="top">
      <h4>1. Incomplete Answers</h4>
      <p>When <em>k</em> is too small (<code>k = 2</code> or <code>4</code>), multi-part questions drop required facts because the third fact sits deeper in the ranking (e.g., deadline at rank 6).</p>
    </td>
    <td width="33.3%" valign="top">
      <h4>2. Blended Outdated Schemes</h4>
      <p>Withdrawn 2022 biofloc notices share identical keywords with 2025–26 queries. At larger <em>k</em>, the LLM mixes old 50% / 0.2 ha rules with current 40% / 0.1 ha rules.</p>
    </td>
    <td width="33.3%" valign="top">
      <h4>3. Latency &amp; Cost Bloat</h4>
      <p>Jumping blindly to <code>k = 12</code> inflates prompts to <strong>5,100 tokens</strong>, pushes p95 latency to <strong>4.3 s</strong> (breaking the 3.5 s SLA), and actually <em>lowers</em> correctness.</p>
    </td>
  </tr>
</table>

<div align="center">
  <img src="docs/rag-funnel.jpg" alt="Status Filter and Rerank Funnel Illustration" width="88%" />
</div>

---

## 2. Quantitative Findings (Tasks 80.1 – 80.4)

### Task 80.1 — Metrics on the Multi-Part Biofloc Query
*Question:* *"What subsidy and maximum pond area apply to biofloc units, and what is the application deadline?"*
Required facts: **F1** (subsidy rate), **F2** (max pond area), **F3** (deadline). Relevant chunks sit at ranks **1, 3, 6, 8** (rank 5 is the stale *Old 2022 scheme*).

| k | Relevant in top-k | Simple Precision | Rank-Weighted Precision (AP) | Facts Covered | Context Recall |
| :---: | :---: | :---: | :--- | :---: | :---: |
| **2** | 1 (rank 1) | `0.50` | `P@1 = 1` &rarr; **1.000** | F1 | `1/3 = 0.33` |
| **4** | 2 (ranks 1, 3) | `0.50` | `(1 + 2/3) / 2` &rarr; **0.833** | F1, F2 | `2/3 = 0.67` |
| **8** | 4 (ranks 1, 3, 6, 8) | `0.50` | `(1 + 2/3 + 3/6 + 4/8) / 4` &rarr; **0.667** | F1, F2, F3 | **`3/3 = 1.00`** |

> **Insight:** Simple precision is a flat `0.50` everywhere and blind to ordering. Rank-weighted precision drops (`1.00 → 0.67`) as distractors push facts down, while rank 8 (*Subsidy FAQ*) repeats F1—costing tokens without adding recall.

### Tasks 80.2, 80.3 & 80.4(a) — Full 120-Question Evaluation & Cost Economics
*Monthly input cost* = `prompt_tokens × 40,000 questions ÷ 1,000,000 × Rs. 30`.

| k | Precision | Recall | Faithfulness | Correctness | Avg Tokens | Monthly Cost | Correct / Mo | p95 (s) | SLA &le; 3.5 s? |
| :---: | :---: | :---: | :---: | :---: | ---: | ---: | ---: | :---: | :---: |
| **2** | 0.71 | 0.58 | 0.93 | 0.61 | 1,100 | Rs. 1,320 | 24,400 | 2.1 | Yes |
| **4** | 0.62 | 0.79 | 0.91 | 0.76 | 1,900 | Rs. 2,280 | 30,400 | 2.6 | Yes |
| **8** | **0.47** | **0.91** | **0.86** | **0.80** | **3,500** | **Rs. 4,200** | **32,000** | **3.4** | **Yes (0.1 s headroom)** |
| **12** | 0.36 | 0.94 | 0.80 | 0.77 | 5,100 | Rs. 6,120 | 30,800 | 4.3 | **No (Breach)** |

- **Marginal Cost (`k = 4 → k = 8`):** Extra cost `Rs. 1,920/mo` &divide; Extra correct answers `+1,600/mo` = **Rs. 1.20 per additional correct answer**.
- **Why `k = 12` is dominated:** Spending `Rs. 1,920` more than `k = 8` produces **1,200 fewer** correct answers because 64% of context is noise and conflicting old circulars dilute LLM attention.

---

## 3. Proposed Solution Architecture

<div align="center">
  <img src="docs/rag-pipeline.svg" alt="Status Pre-Filter + Retrieve 12 Rerank 4 Architecture" width="100%" />
</div>

1. **Metadata Status Pre-Filter (`status = active AND valid_to >= today`):** Tag every chunk at ingestion with `scheme_id`, `status`, `valid_from`, and `valid_to`. Withdrawn 2022 circulars are blocked before ranking, protecting faithfulness and freeing slots for valid evidence.
2. **Retrieve Wide, Rerank Narrow (`12 → 4`):** Retrieve top-12 active candidates (0.94 recall depth), score with a reranker (`CoverageReranker` in the lab; cross-encoder like BGE-reranker in production), and pass only the **top 4** chunks (~1,900 tokens, projecting **Rs. 2,280/mo** instead of Rs. 4,200/mo).
3. **Supporting Guardrails:** Agentic sub-query decomposition (`QueryDecomposer`), near-duplicate chunk filtering, effective-date prompt guardrails, and CI RAGAS gating (`faithfulness >= 0.90`, `p95 <= 3.3 s`).

---

## 4. Working Retrieval Lab Evidence

To validate the architecture empirically, `rag_k/` implements a dependency-free retrieval stack evaluated on **40 chunks (7 withdrawn)** and **30 annotated questions** (`results/lab_results.json`).

<div align="center">
  <img src="docs/rag-lab-comparison.svg" alt="Retrieval Lab Benchmark Comparison" width="100%" />
</div>

| Strategy | Precision | Rank-Weighted | Recall | Withdrawn Exposure | Avg Chunks | Avg Tokens |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `top-2` | 0.467 | 0.800 | 0.811 | 33.3% | 2.00 | 350 |
| `top-4` | 0.283 | 0.821 | 0.894 | 63.3% | 4.00 | 454 |
| `top-8` | 0.175 | 0.827 | 1.000 | 86.7% | 8.00 | 670 |
| `top-12` | 0.117 | 0.827 | 1.000 | 96.7% | 12.00 | 884 |
| `rerank 12→4` *(no filter)* | 0.283 | 0.871 | 0.861 | 66.7% | 4.00 | 466 |
| `filter + top-4` | 0.317 | 0.882 | 0.967 | **0.0%** | 4.00 | 464 |
| **`filter + rerank 12→4`** | **0.317** | **0.952** | **0.956** | **0.0%** | **4.00** | **478** |
| `filter + decompose (≤4)` | **0.428** | 0.869 | 0.900 | **0.0%** | **2.67** | **390** |

---

## 5. Quick Start & Code Map

```bash
cd 01-LLM-RAG-PS60-choosing-k
python3 -m rag_k report                     # Full calculations for Tasks 80.1, 80.3, 80.4(a)
python3 -m rag_k lab                        # Run all retrieval strategies on the 40-chunk KB
python3 -m rag_k ask "What subsidy and maximum pond area apply to biofloc units, and what is the application deadline?"
python3 -m rag_k choose --limit 3.0         # Test sensitivity to tighter latency limits
python3 -m unittest discover -s tests -v    # Run all 18 unit tests
open dashboard/index.html                   # Interactive decision & chart dashboard
```

<details>
<summary><strong>Project File Structure, Honest Limitations &amp; Viva Q&amp;A</strong></summary>

| File | Purpose |
| :--- | :--- |
| `rag_k/case_study.py` | Dynamically computes all case-study tables, marginal costs, and `choose_k()` |
| `rag_k/metrics.py` | `precision_at`, `rank_weighted_precision`, `context_recall`, `precision_trace` |
| `rag_k/retrieval.py` | `BM25Retriever`, `active_only` metadata filter, `CoverageReranker`, `QueryDecomposer` |
| `rag_k/lab.py` &amp; `data/knowledge_base.json` | Evaluates 10 strategies on 40 synthetic chunks &amp; exports `results/lab_results.json` |
| `dashboard/index.html` | Zero-dependency interactive visual dashboard |

- **Honest Limitation:** Our pure-stdlib lexical `CoverageReranker` lifts rank-weighted precision to **0.952** (putting best evidence first), whereas production requires a neural **cross-encoder** reranker (e.g., BGE-reranker) to distinguish a biofloc *success story* from an *official subsidy policy*, verified on the full 120-question RAGAS suite.
- **Why not `k = 12`?** Breaks latency (`4.3 s > 3.5 s`) and is strictly cost-dominated by `k = 8`.
- **Stop-gap Operations:** Alert on `p95 >= 3.3 s` and auto-fallback from `k = 8` to `k = 4` until the filter + reranker upgrade ships.

</details>
