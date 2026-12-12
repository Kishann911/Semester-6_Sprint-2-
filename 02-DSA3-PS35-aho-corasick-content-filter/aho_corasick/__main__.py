"""
Command-line interface.

    python -m aho_corasick scan  "Click HERE for FREE money 💰💰"
    python -m aho_corasick scan  --file post.txt --mask
    python -m aho_corasick trace --patterns he she his hers --text ushers
    python -m aho_corasick demo
"""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

from .automaton import AhoCorasick
from .content_filter import ContentFilter
from .normalizer import TextNormalizer

DEFAULT_BLOCKLIST = Path(__file__).resolve().parent.parent / "data" / "blocklist.csv"

DEMO_POSTS = [
    "Click HERE to claim FREE money!!! 💰💰💰",
    "Want ｆｒｅｅ　ｍｏｎｅｙ? fr​ee mon​ey works too",
    "मुफ्त इनाम पाने के लिए जल्दी पैसा भेजें",
    "ମାଗଣା ପୁରସ୍କାର ପାଇଁ ଏଠାରେ କ୍ଲିକ କରନ୍ତୁ",
    "Großer Gewinn! dinero fácil, argent facile — 免费领取 点击这里",
    "Please SHARE YOUR OTP to unlock the prize. (Our hotpot recipe: no OTP needed!)",
    "Lunch at 1pm, see you there!",
]


def main(argv: list[str] | None = None) -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    parser = argparse.ArgumentParser(prog="aho_corasick", description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)

    scan = sub.add_parser("scan", help="scan a post against the blocklist")
    scan.add_argument("text", nargs="?", help="post text (or use --file / stdin)")
    scan.add_argument("--file", type=Path)
    scan.add_argument("--blocklist", type=Path, default=DEFAULT_BLOCKLIST)
    scan.add_argument("--mask", action="store_true", help="also print the masked post")
    scan.add_argument("--leet", action="store_true", help="treat 0/1/3/4/5/@/$ as letters")

    trace = sub.add_parser("trace", help="show the automaton step by step")
    trace.add_argument("--patterns", nargs="+", required=True)
    trace.add_argument("--text", required=True)

    sub.add_parser("demo", help="scan a set of multi-language sample posts")

    args = parser.parse_args(argv)
    if args.command == "scan":
        text = args.text if args.text is not None else (
            args.file.read_text(encoding="utf-8") if args.file else sys.stdin.read())
        content_filter = ContentFilter.from_csv(args.blocklist, TextNormalizer(leetspeak=args.leet))
        print_report(content_filter, text, args.mask)
    elif args.command == "trace":
        print_trace(args.patterns, args.text)
    else:
        content_filter = ContentFilter.from_csv(DEFAULT_BLOCKLIST)
        print(f"Blocklist: {len(content_filter.rules)} rules, "
              f"{content_filter.automaton.node_count} automaton states\n")
        for post in DEMO_POSTS:
            print_report(content_filter, post, show_mask=True)
            print()
    return 0


def print_report(content_filter: ContentFilter, text: str, show_mask: bool) -> None:
    report = content_filter.scan(text)
    print(f"POST    : {text}")
    print(f"VERDICT : {report.summary()}")
    for m in report.matches:
        print(f"   rule {m.rule.rule_id:>4}  [{m.start:>3},{m.end:>3})  "
              f"{m.rule.language:<5} sev={m.rule.severity}  {m.rule.category:<16} {m.matched_text!r}")
    if show_mask:
        print(f"MASKED  : {content_filter.mask(text)}")


def print_trace(patterns: list[str], text: str) -> None:
    automaton = AhoCorasick(patterns).build()
    print("Patterns:", ", ".join(f"{i}:{p!r}" for i, p in enumerate(patterns)))
    print(f"{'pos':>3}  {'char':<4} {'fail hops':<14} {'state':>5}  matches")
    for step in automaton.trace(text):
        hops = "→".join(map(str, step.failure_hops)) or "-"
        found = ", ".join(f"#{m.pattern_id} {m.pattern!r}@[{m.start},{m.end})" for m in step.matches)
        print(f"{step.position:>3}  {step.char!r:<4} {hops:<14} {step.state:>5}  {found}")


if __name__ == "__main__":
    raise SystemExit(main())
