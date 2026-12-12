# Benchmark results

Text: 300,000 random characters with planted matches. Seed 35. Times in seconds (wall clock, single run). `aho total` includes building the automaton.

| patterns | naive (str.find per pattern) | regex alternation | matches missed by regex | aho build | aho total | matches |
|---:|---:|---:|---:|---:|---:|---:|
| 10 | 0.002 | 0.008 | 1 | 0.000 | 0.079 | 1,952 |
| 100 | 0.020 | 0.059 | 7 | 0.000 | 0.078 | 2,127 |
| 1,000 | 0.181 | 0.594 | 125 | 0.003 | 0.090 | 3,289 |
| 4,992 | 0.904 | 2.942 | 929 | 0.016 | 0.116 | 9,005 |
| 19,780 | 3.592 | 10.426 | 7,298 | 0.094 | 0.233 | 30,416 |
