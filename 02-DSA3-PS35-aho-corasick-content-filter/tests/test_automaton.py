"""Tests for the Aho–Corasick automaton: normal, boundary, suffix-related,
randomised cross-checks against brute force, and large inputs.

Run:  python -m unittest discover -s tests -v
"""

import random
import time
import unittest

from aho_corasick import AhoCorasick, Match


def brute_force(patterns, text):
    """Reference answer: check every pattern at every position."""
    found = []
    for pid, pattern in enumerate(patterns):
        for start in range(len(text) - len(pattern) + 1):
            if text.startswith(pattern, start):
                found.append((pid, start, start + len(pattern)))
    return sorted(found)


def run(patterns, text):
    automaton = AhoCorasick(patterns).build()
    return sorted((m.pattern_id, m.start, m.end) for m in automaton.find_all(text))


class ClassicExamples(unittest.TestCase):
    def test_textbook_he_she_his_hers(self):
        # "ushers" contains she@1, he@2 and hers@2 – three overlapping matches.
        self.assertEqual(run(["he", "she", "his", "hers"], "ushers"),
                         [(0, 2, 4), (1, 1, 4), (3, 2, 6)])

    def test_matches_report_pattern_text_and_positions(self):
        automaton = AhoCorasick(["cat"]).build()
        self.assertEqual(list(automaton.find_all("a cat")), [Match(0, "cat", 2, 5)])

    def test_order_is_by_end_position_then_longest_first(self):
        automaton = AhoCorasick(["he", "she"]).build()
        self.assertEqual([m.pattern for m in automaton.find_all("she")], ["she", "he"])

    def test_custom_pattern_ids(self):
        automaton = AhoCorasick()
        automaton.add_pattern("spam", pattern_id=900)
        automaton.add_pattern("am", pattern_id=17)
        found = {(m.pattern_id, m.start) for m in automaton.find_all("spam")}
        self.assertEqual(found, {(900, 0), (17, 2)})


class SuffixRelatedPatterns(unittest.TestCase):
    """The core reason output links exist."""

    def test_chain_of_suffixes_all_reported(self):
        # every pattern is a suffix of the previous one
        result = run(["abcd", "bcd", "cd", "d"], "abcd")
        self.assertEqual(result, [(0, 0, 4), (1, 1, 4), (2, 2, 4), (3, 3, 4)])

    def test_terminal_node_still_reports_its_suffix_patterns(self):
        # 'hers' ends a pattern AND its failure link ('s') ends another one:
        # both must be reported at the same end position.
        self.assertEqual(run(["hers", "s"], "hers"), [(0, 0, 4), (1, 3, 4)])

    def test_output_link_skips_non_terminal_states(self):
        automaton = AhoCorasick(["abcx", "bc", "c"]).build()
        nodes = automaton.export()
        # node for "abc" is not terminal; its output link must reach "bc".
        abc = nodes[nodes[nodes[nodes[0]["children"]["a"]]["children"]["b"]]["children"]["c"]]
        self.assertEqual(nodes[abc["output_link"]]["outputs"], [1])

    def test_repeated_letters_overlap_completely(self):
        # a, aa, aaa on 'aaaa' -> 4 + 3 + 2 = 9 matches
        self.assertEqual(len(run(["a", "aa", "aaa"], "aaaa")), 9)

    def test_pattern_that_is_prefix_of_another(self):
        self.assertEqual(run(["ab", "abc"], "abc"), [(0, 0, 2), (1, 0, 3)])

    def test_failure_link_crosses_into_another_branch(self):
        # reading 'abcd': after 'abc' fails on 'd', it must land in 'bcd'
        self.assertEqual(run(["abce", "bcd"], "abcd"), [(1, 1, 4)])


class BoundaryCases(unittest.TestCase):
    def test_empty_text(self):
        self.assertEqual(run(["a"], ""), [])

    def test_no_patterns(self):
        self.assertEqual(run([], "anything"), [])

    def test_empty_pattern_rejected(self):
        with self.assertRaises(ValueError):
            AhoCorasick([""])

    def test_duplicate_id_rejected(self):
        automaton = AhoCorasick()
        automaton.add_pattern("x", 1)
        with self.assertRaises(ValueError):
            automaton.add_pattern("y", 1)

    def test_same_text_under_two_ids_reported_twice(self):
        self.assertEqual(run(["dup", "dup"], "dup"), [(0, 0, 3), (1, 0, 3)])

    def test_pattern_longer_than_text(self):
        self.assertEqual(run(["abcdef"], "abc"), [])

    def test_pattern_equals_text(self):
        self.assertEqual(run(["exact"], "exact"), [(0, 0, 5)])

    def test_single_character_text_and_pattern(self):
        self.assertEqual(run(["z"], "z"), [(0, 0, 1)])

    def test_case_sensitive_at_automaton_level(self):
        self.assertEqual(run(["abc"], "ABC"), [])

    def test_unicode_scripts_and_emoji(self):
        self.assertEqual(run(["पैसा", "💰"], "पैसा💰💰"), [(0, 0, 4), (1, 4, 5), (1, 5, 6)])

    def test_adding_after_build_rebuilds_automatically(self):
        automaton = AhoCorasick(["a"]).build()
        automaton.add_pattern("b")
        self.assertEqual(len(list(automaton.find_all("ab"))), 2)

    def test_contains_any_short_circuits(self):
        automaton = AhoCorasick(["needle"]).build()
        self.assertTrue(automaton.contains_any("hay needle hay"))
        self.assertFalse(automaton.contains_any("hay hay"))


class CountOccurrences(unittest.TestCase):
    def test_count_matches_find_all(self):
        patterns = ["a", "aa", "ab", "bab", "b"]
        text = "abababaab"
        automaton = AhoCorasick(patterns).build()
        expected = {pid: 0 for pid in range(len(patterns))}
        for m in automaton.find_all(text):
            expected[m.pattern_id] += 1
        self.assertEqual(automaton.count_occurrences(text), expected)

    def test_count_handles_quadratic_output_quickly(self):
        # patterns a, aa, ..., a^300 on a^20000: ~5.9 million matches,
        # but counting is linear.
        patterns = ["a" * k for k in range(1, 301)]
        automaton = AhoCorasick(patterns).build()
        start = time.perf_counter()
        counts = automaton.count_occurrences("a" * 20_000)
        self.assertLess(time.perf_counter() - start, 2.0)
        self.assertEqual(counts[0], 20_000)
        self.assertEqual(counts[299], 20_000 - 300 + 1)


class RandomisedCrossCheck(unittest.TestCase):
    def test_against_brute_force_on_random_small_alphabets(self):
        rng = random.Random(35)
        for _ in range(400):
            alphabet = "ab" if rng.random() < 0.5 else "abc"
            patterns = ["".join(rng.choice(alphabet) for _ in range(rng.randint(1, 5)))
                        for _ in range(rng.randint(1, 8))]
            text = "".join(rng.choice(alphabet) for _ in range(rng.randint(0, 60)))
            self.assertEqual(run(patterns, text), brute_force(patterns, text),
                             msg=f"patterns={patterns} text={text!r}")


class LargeInputs(unittest.TestCase):
    def test_thousands_of_patterns_on_large_text(self):
        rng = random.Random(7)
        alphabet = "abcdefghij"
        patterns = list({"".join(rng.choice(alphabet) for _ in range(rng.randint(3, 8)))
                         for _ in range(5_000)})
        text = "".join(rng.choice(alphabet) for _ in range(200_000))
        automaton = AhoCorasick(patterns).build()
        start = time.perf_counter()
        matches = list(automaton.find_all(text))
        elapsed = time.perf_counter() - start
        self.assertLess(elapsed, 10.0)
        # spot-check a sample of matches against the raw text
        for m in matches[:: max(1, len(matches) // 500)]:
            self.assertEqual(text[m.start:m.end], m.pattern)
        self.assertEqual(sum(automaton.count_occurrences(text).values()), len(matches))


if __name__ == "__main__":
    unittest.main()
