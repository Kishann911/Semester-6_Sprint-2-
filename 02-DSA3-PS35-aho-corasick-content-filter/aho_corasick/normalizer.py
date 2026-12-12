"""
Unicode-aware text normalisation that remembers where every character came from.

Multi-language posts defeat naive matching in several ways:

* case            "FREE Money"         vs "free money"
* compatibility   "ｆｒｅｅ" (full-width) vs "free";  "ﬁ" ligature vs "fi"
* composition     "café" (1 code point) vs "cafe" + U+0301 (2 code points)
* invisible chars "fr​ee" (zero-width space) used to dodge filters
* leetspeak       "fr33 m0ney"  (optional, off by default)

Patterns and posts go through the *same* per-character mapping (NFKD + casefold),
so matching is consistent. Because one original character may become several
(or zero) normalised characters, we keep ``origin[i]`` = index in the original
text of normalised character i, and translate match spans back. That way the
filter always reports positions in the text the user actually wrote.
"""

from __future__ import annotations

import unicodedata
from dataclasses import dataclass
from functools import lru_cache

INVISIBLE_CHARS = frozenset({
    "­",  # soft hyphen
    "​",  # zero-width space
    "‌",  # zero-width non-joiner
    "‍",  # zero-width joiner
    "⁠",  # word joiner
    "﻿",  # zero-width no-break space / BOM
})

LEET_MAP = {"0": "o", "1": "i", "3": "e", "4": "a", "5": "s", "7": "t", "@": "a", "$": "s"}


@dataclass(frozen=True, slots=True)
class NormalizedText:
    text: str
    origin: tuple[int, ...]   # origin[i] -> index in the original string

    def to_original_span(self, start: int, end: int) -> tuple[int, int]:
        """Map a [start, end) span of ``text`` back to the original string."""
        return self.origin[start], self.origin[end - 1] + 1


class TextNormalizer:
    def __init__(self, *, casefold: bool = True, strip_invisible: bool = True,
                 compatibility: bool = True, leetspeak: bool = False) -> None:
        self.casefold = casefold
        self.strip_invisible = strip_invisible
        self.compatibility = compatibility
        self.leetspeak = leetspeak
        self._map_char = lru_cache(maxsize=65536)(self._map_char_uncached)

    def normalize(self, text: str) -> NormalizedText:
        pieces: list[str] = []
        origin: list[int] = []
        for index, char in enumerate(text):
            mapped = self._map_char(char)
            if mapped:
                pieces.append(mapped)
                origin.extend([index] * len(mapped))
        return NormalizedText("".join(pieces), tuple(origin))

    def normalize_pattern(self, pattern: str) -> str:
        return self.normalize(pattern).text

    def _map_char_uncached(self, char: str) -> str:
        if self.strip_invisible and char in INVISIBLE_CHARS:
            return ""
        if self.leetspeak and char in LEET_MAP:
            char = LEET_MAP[char]
        if self.compatibility:
            char = unicodedata.normalize("NFKD", char)
        if self.casefold:
            char = char.casefold()
        return char


def is_word_char(char: str) -> bool:
    """Letters, combining marks (Indic vowel signs!) and digits count as word chars."""
    return unicodedata.category(char)[0] in "LMN"
