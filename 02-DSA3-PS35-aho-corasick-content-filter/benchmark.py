"""
Benchmark: Aho–Corasick vs. two common alternatives, as the blocklist grows.

  naive   – for every pattern, repeatedly call str.find (C-speed, overlapping)
  regex   – one big alternation  (a|b|c...)  — fast, but NON-overlapping, so
            it silently misses matches (reported in the 'missed' column)
  aho     – this project (pure Python), all overlapping matches

Run:  python benchmark.py            (writes results/benchmark.md)
"""

from __future__ import annotations

import random
import re
import time
from pathlib import Path

from aho_corasick import AhoCorasick

TEXT_LENGTH = 300_000
PATTERN_COUNTS = [10, 100, 1_000, 5_000, 20_000]
ALPHABET = "abcdefghijklmnopqrstuvwxyz     "      # spaces make it word-like


def make_data(pattern_count: int, rng: random.Random) -> tuple[list[str], str]:
    words = ["".join(rng.choice(ALPHABET[:26]) for _ in range(rng.randint(3, 9)))
             for _ in range(pattern_count)]
    patterns = list(dict.fromkeys(words))
    chunks = []
    while sum(map(len, chunks)) < TEXT_LENGTH:
        if rng.random() < 0.05:
            chunks.append(rng.choice(patterns))               # plant real matches
        chunks.append("".join(rng.choice(ALPHABET) for _ in range(rng.randint(3, 12))))
    return patterns, "".join(chunks)[:TEXT_LENGTH]


def naive(patterns: list[str], text: str) -> int:
    total = 0
    for pattern in patterns:
        index = text.find(pattern)
        while index != -1:
            total += 1
            index = text.find(pattern, index + 1)
    return total


def regex(patterns: list[str], text: str) -> int:
    ordered = sorted(patterns, key=len, reverse=True)
    compiled = re.compile("|".join(map(re.escape, ordered)))
    return sum(1 for _ in compiled.finditer(text))


def aho(patterns: list[str], text: str) -> tuple[int, float]:
    start = time.perf_counter()
    automaton = AhoCorasick(patterns).build()
    build_seconds = time.perf_counter() - start
    return sum(1 for _ in automaton.find_all(text)), build_seconds


def timed(function, *args):
    start = time.perf_counter()
    result = function(*args)
    return result, time.perf_counter() - start


def main() -> None:
    rng = random.Random(35)
    rows = []
    print(f"text length = {TEXT_LENGTH:,} characters\n")
    header = f"{'patterns':>9} | {'naive s':>8} | {'regex s':>8} | {'missed by regex':>15} | {'aho build s':>11} | {'aho total s':>11} | {'matches':>8}"
    print(header)
    print("-" * len(header))
    for count in PATTERN_COUNTS:
        patterns, text = make_data(count, rng)
        naive_matches, naive_s = timed(naive, patterns, text)
        regex_matches, regex_s = timed(regex, patterns, text)
        (aho_matches, build_s), aho_s = timed(aho, patterns, text)
        assert aho_matches == naive_matches, "Aho–Corasick must agree with brute force"
        row = (len(patterns), naive_s, regex_s, naive_matches - regex_matches, build_s, aho_s, aho_matches)
        rows.append(row)
        print(f"{row[0]:>9,} | {row[1]:>8.3f} | {row[2]:>8.3f} | {row[3]:>15,} | {row[4]:>11.3f} | {row[5]:>11.3f} | {row[6]:>8,}")

    out = Path(__file__).parent / "results" / "benchmark.md"
    out.parent.mkdir(exist_ok=True)
    lines = [
        "# Benchmark results", "",
        f"Text: {TEXT_LENGTH:,} random characters with planted matches. Seed 35. "
        "Times in seconds (wall clock, single run). `aho total` includes building the automaton.", "",
        "| patterns | naive (str.find per pattern) | regex alternation | matches missed by regex | aho build | aho total | matches |",
        "|---:|---:|---:|---:|---:|---:|---:|",
    ]
    lines += [f"| {r[0]:,} | {r[1]:.3f} | {r[2]:.3f} | {r[3]:,} | {r[4]:.3f} | {r[5]:.3f} | {r[6]:,} |" for r in rows]
    out.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(f"\nwritten to {out}")


if __name__ == "__main__":
    main()
