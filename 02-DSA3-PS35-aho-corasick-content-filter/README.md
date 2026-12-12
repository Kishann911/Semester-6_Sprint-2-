<div align="center">

<img src="docs/hero-stream-filter.jpg" alt="Multi-Language Content Filter Hero Illustration" width="100%" />

# Case Study 35 — Multi-Language Content Filter (Aho–Corasick)

### **Deterministic `O(n + z)` Scanning Across 10 Languages & Scripts With Zero Missed Overlaps**

[![Theme](https://img.shields.io/badge/PDF%20Dossier-Neo--Brutalism-FFE600?style=for-the-badge&labelColor=111111)](DSA3-PS35-Aho-Corasick-Content-Filter.pdf)
[![Python](https://img.shields.io/badge/Python-3.10%2B%20Stdlib%20Only-1D4ED8?style=for-the-badge&logo=python&logoColor=white)](aho_corasick/)
[![Tests](https://img.shields.io/badge/Tests-44%20%2F%2044%20Passing-10B981?style=for-the-badge)](tests/)
[![Student](https://img.shields.io/badge/Kishan%20Ravindranath%20Ojha-1500096724160-111111?style=for-the-badge)](../README.md)

[Open PDF Dossier](DSA3-PS35-Aho-Corasick-Content-Filter.pdf) &bull; [Interactive Step-by-Step Visualizer](visualizer/index.html) &bull; [Benchmark Data](results/benchmark.md) &bull; [Back to Sprint 2 Hub](../README.md)

</div>

---

> **Core Idea:** A content platform stores thousands of blocked phrases and scans millions of user posts for **every match — including overlapping ones** (e.g., `"free money"` *and* `"money"`). Because the blocklist changes rarely while posts stream constantly, we index the **patterns** into an Aho–Corasick automaton once in `O(L)` and scan each post in **`O(n + z)`**, completely independent of blocklist size *k*.

---

## 1. Problem Analysis & Algorithm Selection

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>Why Naive &amp; Regex Approaches Fail</h3>
      <ul>
        <li><strong>Naive / KMP per pattern:</strong> <code>O(k&middot;n + L)</code> multiplies by blocklist size <em>k</em> — too slow for 5,000–20,000 phrases.</li>
        <li><strong>Big Regex Alternation (<code>a|b|c...</code>):</strong> Engine backtracking degrades AND Python's <code>finditer</code> is <em>non-overlapping</em> — missing <strong>7,298 matches</strong> in our 300k-char benchmark!</li>
        <li><strong>Suffix Tree on the post:</strong> Indexes the wrong side — rebuilding <code>O(n)</code> per post wastes time.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>Why Aho–Corasick + Unicode Hardening Wins</h3>
      <ul>
        <li><strong>Single-Pass Automaton:</strong> Generalizes KMP onto a hash-mapped Trie with BFS-built <strong>failure links</strong> and <strong>output links</strong>.</li>
        <li><strong>Script-Agnostic Unicode:</strong> Supports all 1.1M Unicode code points without blowing up memory to <code>O(L&middot;&sigma;)</code>.</li>
        <li><strong>Adversarial Normalization:</strong> Defeats full-width (<code>ＦＲＥＥ</code>), zero-width spaces (<code>fr&#8203;ee</code>), accents, and <code>ß &rarr; ss</code> while mapping spans back to original text!</li>
      </ul>
    </td>
  </tr>
</table>

<div align="center">
  <img src="docs/dsa-trie-network.jpg" alt="Multi-Script Character Streams Converging into Trie Automaton" width="90%" />
</div>

---

## 2. How the Automaton Works

<div align="center">
  <img src="docs/automaton_he_she_his_hers.svg" alt="Aho-Corasick Automaton for he, she, his, hers" width="92%" />
</div>

1. **Goto Edges (`children[v][c]`):** Hash-mapped trie transitions keep space `O(L)` across arbitrary Unicode scripts.
2. **Failure Links (`fail[v]`):** Built in BFS order; points to the longest proper suffix of `path(v)` that exists in the trie. On mismatch, the automaton follows failure links without ever moving backwards in the text.
3. **Output / Dictionary-Suffix Links (`out[v]`):** Jump directly to the nearest terminal ancestor along the failure chain (e.g., `5 "she" ⇢ 2 "he"`), reporting overlaps in `O(1)` per emitted match.
4. **Bonus `O(n + L)` Counting (`count_occurrences`):** For adversarial inputs like `a, aa, ..., a³⁰⁰` on `a²⁰⁰⁰⁰` (~5.9 million matches), visit counts are pushed bottom-up along the failure tree in under **2 seconds** without materializing millions of spans!

---

## 3. Multi-Language & Evasion Engineering

| Evasion / Script Challenge | How `TextNormalizer` &amp; `ContentFilter` Solve It |
| :--- | :--- |
| `FREE`, `ＦＲＥＥ` (full-width), `ﬁ` ligature | Per-character **NFKD + `casefold()`** applied uniformly to patterns and posts |
| `café` (1 cp) vs `cafe´` (2 cp) | NFKD decomposes both into identical base + combining mark sequences |
| `Straße` vs `STRASSE` (`ß → ss`) | **Offset map `origin[i]`** translates 1&rarr;2 expansions back to exact user-typed indices |
| `fr[ZWSP]ee money` (zero-width spaces) | Invisible characters stripped during matching; reported spans still cover them for clean masking |
| `"otp"` inside `"hotpot"` | Per-rule `whole_word` flag treats Unicode categories **L, M, N** as word chars (preserving Indic vowel signs!) |
| Chinese / Japanese (no spaces) | Configured with `whole_word=false` in `data/blocklist.csv` across **10 languages + emoji** |

---

## 4. Measured Benchmark (300,000-Char Text, Seed 35)

<div align="center">
  <img src="docs/benchmark-chart.svg" alt="300,000-Char Runtime Scaling Benchmark" width="100%" />
</div>

| Patterns (*k*) | Naive `str.find` (C) | Regex Alternation | Missed by Regex | Aho Build | **Aho Total (Pure Python)** | Total Matches |
| ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 10 | 0.002 s | 0.008 s | 1 | 0.000 s | 0.079 s | 1,952 |
| 100 | 0.020 s | 0.059 s | 7 | 0.000 s | 0.078 s | 2,127 |
| 1,000 | 0.181 s | 0.594 s | 125 | 0.003 s | **0.090 s** | 3,289 |
| 4,992 | 0.904 s | 2.942 s | 929 | 0.016 s | **0.116 s** | 9,005 |
| 19,780 | 3.592 s | 10.426 s | **7,298** | 0.094 s | **0.233 s** | 30,416 |

> Even pure-Python Aho–Corasick overtakes C-implemented `str.find` around 1,000 patterns and runs **15.4&times; faster** at 19,780 patterns (**44.7&times; faster** than regex, with zero missed overlaps). Below ~100 patterns, a simple loop suffices.

---

## 5. Quick Start, Trace & Code Map

```bash
cd 02-DSA3-PS35-aho-corasick-content-filter
python3 -m aho_corasick demo                                  # 7 multi-language sample posts
python3 -m aho_corasick scan "Click HERE for FREE money" --mask
python3 -m aho_corasick trace --patterns he she his hers --text ushers
python3 -m unittest discover -s tests -v                      # 44 / 44 tests passing
python3 benchmark.py                                          # Reproduce 300k-char scaling benchmark
open visualizer/index.html                                    # Live interactive automaton explorer
```

<details>
<summary><strong>Live Trace Output, Complexity Table &amp; Honest Limitations</strong></summary>

```text
$ python3 -m aho_corasick trace --patterns he she his hers --text ushers
pos  char fail hops      state  matches
  0  'u'  -                  0
  1  's'  -                  3
  2  'h'  -                  4
  3  'e'  -                  5  #1 'she'@[1,4), #0 'he'@[2,4)      <- overlap via output link
  4  'r'  2                  8                                       <- failure hop 5 -> 2
  5  's'  -                  9  #3 'hers'@[2,6)
```

| Operation | Time Complexity | Space Complexity |
| :--- | :--- | :--- |
| Build Trie + Fail + Output Links | `O(L)` amortized | `<= L + 1` nodes (`O(L)`) |
| `find_all()` | **`O(n + z)`** | `O(1)` extra (generator) |
| `count_occurrences()` | **`O(n + L)`** | `O(L)` |
| `TextNormalizer` + Masking | `O(n)` | `O(n)` offset map |

- **Limitations:** Exact normalized substring matching only (typos/spaced letters need separator stripping or edit-distance automata; Cyrillic homoglyphs require Unicode UTS #39 confusables; contextual phrases like *"Never share your OTP"* rely on severity tiers + ML re-scoring). For 10M+ patterns, move from Python dicts (~200+ B/node) to a double-array trie or Rust/C extension.

</details>
