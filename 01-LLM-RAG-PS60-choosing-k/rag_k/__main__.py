"""
python -m rag_k report                 all four tasks, with working
python -m rag_k lab                    run the retrieval lab, write results/ and dashboard data
python -m rag_k ask "question" [--strategy NAME]   show what each pipeline retrieves
python -m rag_k choose --limit 3.0     re-run the k decision for another latency limit
"""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

from . import case_study as cs
from .lab import ROOT, build_strategies, load_kb, run_lab
from .retrieval import BM25


def rs(x: float) -> str:
    return f"Rs. {x:,.2f}"


def report() -> None:
    print("=" * 78)
    print("TASK 80.1 – metrics for one question")
    print(f"Q: {cs.QUESTION}")
    print("Relevant ranks:", [c.rank for c in cs.TABLE_80_1 if c.relevant], "| required facts F1, F2, F3\n")
    print(f"{'k':>3} {'relevant':>9} {'simple P':>9} {'rank-weighted P':>16} {'facts':>12} {'recall':>7}")
    for r in cs.task_80_1():
        print(f"{r['k']:>3} {r['relevant_in_top_k']:>6}/{r['k']:<2} {r['simple_precision']:>9.3f} "
              f"{r['rank_weighted_precision']:>16.3f} {','.join(r['facts_covered']):>12} {r['context_recall']:>7.3f}")
    for r in cs.task_80_1():
        print(f"   k={r['k']}: rank-weighted = mean({', '.join(r['rank_weighted_working'])}) = {r['rank_weighted_precision']:.3f}")

    print("\nTASK 80.3(a) – monthly input cost "
          f"({cs.QUESTIONS_PER_MONTH:,} questions × tokens × Rs.{cs.RUPEES_PER_MILLION_INPUT_TOKENS:g}/M)")
    print(f"{'k':>3} {'tokens/month':>14} {'cost/month':>14} {'correct answers':>16} {'cost per correct':>17}")
    for r in cs.task_80_3a():
        print(f"{r['k']:>3} {r['monthly_tokens']:>14,} {rs(r['monthly_cost_rs']):>14} "
              f"{r['correct_answers']:>16,.0f} {rs(r['cost_per_correct_answer_rs']):>17}")

    print("\nTASK 80.3(b) – marginal cost per additional correct answer")
    for a, b in [(2, 4), (4, 8), (8, 12)]:
        m = cs.marginal_cost(a, b)
        tail = (f"{rs(m['rs_per_extra_correct'])} per extra correct answer" if m["rs_per_extra_correct"]
                else "DOMINATED: costs more AND answers fewer questions correctly")
        print(f"  k={a}→{b}: +{rs(m['extra_cost_rs'])} / {m['extra_correct_answers']:+,.0f} correct  →  {tail}")

    d = cs.choose_k()
    print(f"\nTASK 80.4(a) – p95 limit {cs.P95_LIMIT_S} s")
    print(f"  feasible k = {d['feasible_ks']}, excluded k = {d['excluded_ks']}")
    print(f"  choose k = {d['k']} (highest answer correctness {d['answer_correctness']:.2f}); "
          f"latency headroom only {d['latency_headroom_s']} s → monitor p95, add the improvements below")
    print("=" * 78)


def lab() -> None:
    data = run_lab()
    out_json = ROOT / "results" / "lab_results.json"
    out_json.parent.mkdir(exist_ok=True)
    out_json.write_text(json.dumps(data, indent=1, ensure_ascii=False), encoding="utf-8")
    dash = ROOT / "dashboard" / "lab_data.js"
    slim = {k: v for k, v in data.items()}
    dash.write_text("window.LAB = " + json.dumps(slim, ensure_ascii=False) + ";\n", encoding="utf-8")
    print(f"{data['questions']} questions · {data['chunks']} chunks ({data['withdrawn_chunks']} withdrawn)\n")
    print(f"{'strategy':<36}{'precision':>10}{'rank-w':>8}{'recall':>8}{'withdrawn':>10}{'chunks':>7}{'tokens':>7}")
    for s in data["results"]:
        print(f"{s['strategy']:<36}{s['precision']:>10.3f}{s['rank_weighted']:>8.3f}{s['recall']:>8.3f}"
              f"{s['withdrawn_exposure']:>10.0%}{s['avg_chunks']:>7}{s['avg_tokens']:>7}")
    print(f"\nwritten: {out_json.relative_to(ROOT)}, {dash.relative_to(ROOT)}")


def ask(question: str, strategy_name: str | None) -> None:
    chunks, _ = load_kb()
    for strategy in build_strategies(BM25(chunks)):
        if strategy_name and strategy_name.lower() not in strategy.name.lower():
            continue
        print(f"\n[{strategy.name}]")
        for rank, c in enumerate(strategy.retrieve(question), 1):
            flag = "  ⚠ WITHDRAWN" if c.status == "withdrawn" else ""
            print(f"  {rank:>2}. {c.id} {c.title}{flag}")


def main(argv=None) -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    p = argparse.ArgumentParser(prog="rag_k", description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = p.add_subparsers(dest="cmd", required=True)
    sub.add_parser("report")
    sub.add_parser("lab")
    a = sub.add_parser("ask"); a.add_argument("question"); a.add_argument("--strategy")
    c = sub.add_parser("choose"); c.add_argument("--limit", type=float, default=cs.P95_LIMIT_S)
    args = p.parse_args(argv)
    if args.cmd == "report":
        report()
    elif args.cmd == "lab":
        lab()
    elif args.cmd == "ask":
        ask(args.question, args.strategy)
    else:
        print(json.dumps(cs.choose_k(args.limit), indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
