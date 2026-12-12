"""Tests for normalisation, multi-language rules, word boundaries and masking."""

import unittest
from pathlib import Path

from aho_corasick import ContentFilter, Rule, TextNormalizer

BLOCKLIST = Path(__file__).resolve().parent.parent / "data" / "blocklist.csv"


def ids(report):
    return [m.rule.rule_id for m in report.matches]


class NormalizerTests(unittest.TestCase):
    def setUp(self):
        self.normalizer = TextNormalizer()

    def test_case_and_fullwidth_fold_to_same_text(self):
        self.assertEqual(self.normalizer.normalize("ＦＲＥＥ").text, "free")

    def test_zero_width_characters_removed_but_positions_kept(self):
        normalized = self.normalizer.normalize("a​b")
        self.assertEqual(normalized.text, "ab")
        self.assertEqual(normalized.to_original_span(0, 2), (0, 3))

    def test_precomposed_and_combining_accents_are_equal(self):
        self.assertEqual(self.normalizer.normalize("café").text,
                         self.normalizer.normalize("café").text)

    def test_expanding_character_maps_back_to_one_original_char(self):
        normalized = self.normalizer.normalize("Straße")     # ß -> ss
        self.assertEqual(normalized.text, "strasse")
        self.assertEqual(normalized.to_original_span(4, 6), (4, 5))

    def test_leetspeak_is_opt_in(self):
        self.assertEqual(TextNormalizer().normalize("fr33").text, "fr33")
        self.assertEqual(TextNormalizer(leetspeak=True).normalize("fr33").text, "free")


class FilterTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.filter = ContentFilter.from_csv(BLOCKLIST)

    def test_clean_post_is_allowed(self):
        report = self.filter.scan("See you at the library at 5.")
        self.assertEqual(report.matches, [])
        self.assertEqual(report.verdict, "ALLOW")

    def test_overlapping_phrase_and_keyword_both_reported(self):
        report = self.filter.scan("FREE money")
        self.assertEqual(ids(report), [101, 102])
        self.assertEqual(report.verdict, "BLOCK")

    def test_positions_refer_to_original_text(self):
        post = "xx fr​ee MONEY"
        match = self.filter.scan(post).matches[0]
        self.assertEqual(post[match.start:match.end], "fr​ee MONEY")

    def test_hindi_odia_marathi_and_chinese(self):
        self.assertIn(201, ids(self.filter.scan("आज मुफ्त इनाम लो")))
        self.assertIn(401, ids(self.filter.scan("ମାଗଣା ପୁରସ୍କାର")))
        self.assertIn(301, ids(self.filter.scan("मोफत बक्षीस")))
        self.assertIn(801, ids(self.filter.scan("现在免费领取")))   # no spaces in Chinese

    def test_german_sharp_s_matches_both_spellings(self):
        self.assertIn(701, ids(self.filter.scan("GROSSER GEWINN")))
        self.assertIn(701, ids(self.filter.scan("großer Gewinn")))

    def test_accent_variants_match(self):
        self.assertIn(501, ids(self.filter.scan("DINERO FÁCIL")))

    def test_whole_word_rule_ignores_substrings(self):
        self.assertNotIn(106, ids(self.filter.scan("hotpot")))
        self.assertIn(106, ids(self.filter.scan("send otp now")))

    def test_whole_word_respects_indic_vowel_signs(self):
        # combining marks count as letters, so the boundary check is script aware
        rule = Rule(1, "कम", "hi", whole_word=True)
        content_filter = ContentFilter([rule])
        self.assertEqual(ids(content_filter.scan("कमा")), [])      # कमा = earn, not कम
        self.assertEqual(ids(content_filter.scan("बहुत कम है")), [1])

    def test_overlapping_emoji_rule(self):
        report = self.filter.scan("💰💰💰")
        self.assertEqual([(m.start, m.end) for m in report.matches], [(0, 2), (1, 3)])

    def test_mask_covers_union_of_overlaps_and_keeps_spaces(self):
        self.assertEqual(self.filter.mask("get FREE money now"), "get **** ***** now")

    def test_mask_respects_min_severity(self):
        self.assertEqual(self.filter.mask("money talks", min_severity=3), "money talks")

    def test_duplicate_rule_ids_rejected(self):
        with self.assertRaises(ValueError):
            ContentFilter([Rule(1, "a"), Rule(1, "b")])

    def test_rule_empty_after_normalisation_rejected(self):
        with self.assertRaises(ValueError):
            ContentFilter([Rule(1, "​")])


if __name__ == "__main__":
    unittest.main()
