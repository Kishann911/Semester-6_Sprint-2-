"""
Aho–Corasick automaton: find every occurrence of many patterns in one pass.

The automaton has three kinds of edges:

* goto (trie) edges     – child[c] of a node; the trie spells every pattern.
* failure links         – fail[v] = the node for the LONGEST proper suffix of
path(v) that is also a prefix of some pattern.
Followed when the next character has no goto edge.
* output (dictionary)   – out_link[v] = the nearest node reachable through
links                   failure links that ENDS a pattern. Following this
chain at every position reports overlapping and
suffix-related matches (e.g. "hers", "ers", "rs")
without walking failure links that carry no output.

Complexities (n = text length, L = total pattern length, z = matches):
    build  : O(L)        (amortised; children are hash maps -> any alphabet)
    search : O(n + z)
    count  : O(n + L)    (counts every pattern without listing matches)
    memory : O(L)        (at most L + 1 nodes)
"""

from __future__ import annotations

from collections import deque
from dataclasses import dataclass
from typing import Iterable, Iterator

ROOT = 0


@dataclass(frozen=True, slots=True)
class Match:
    """One occurrence of a pattern. ``start`` is inclusive, ``end`` exclusive."""

    pattern_id: int
    pattern: str
    start: int
    end: int


@dataclass(frozen=True, slots=True)
class TraceStep:
    """What the automaton did while reading one character (used for demos)."""

    position: int
    char: str
    failure_hops: tuple[int, ...]   # states visited while falling back
    state: int                      # state after consuming ``char``
    matches: tuple[Match, ...]


class AhoCorasick:
    """Multi-pattern matcher. Add patterns, call :meth:`build`, then search."""

    def __init__(self, patterns: Iterable[str] | None = None) -> None:
        self._children: list[dict[str, int]] = [{}]
        self._fail: list[int] = [ROOT]
        self._out_link: list[int] = [ROOT]      # ROOT doubles as "no link"
        self._own_outputs: list[list[int]] = [[]]
        self._depth: list[int] = [0]
        self._pattern_text: dict[int, str] = {}
        self._pattern_node: dict[int, int] = {}
        self._bfs_order: list[int] = []
        self._built = False
        for pattern in patterns or ():
            self.add_pattern(pattern)

    # ------------------------------------------------------------------ build
    def add_pattern(self, pattern: str, pattern_id: int | None = None) -> int:
        """Insert ``pattern`` into the trie and return its id.

        Ids default to 0, 1, 2 ... in insertion order. The same text may be
        added under several ids; each id is reported separately.
        """
        if not isinstance(pattern, str) or pattern == "":
            raise ValueError("patterns must be non-empty strings")
        if pattern_id is None:
            pattern_id = len(self._pattern_text)
            while pattern_id in self._pattern_text:
                pattern_id += 1
        if pattern_id in self._pattern_text:
            raise ValueError(f"duplicate pattern id {pattern_id}")

        node = ROOT
        for char in pattern:
            child = self._children[node].get(char)
            if child is None:
                child = self._new_node(depth=self._depth[node] + 1)
                self._children[node][char] = child
            node = child
        self._own_outputs[node].append(pattern_id)
        self._pattern_text[pattern_id] = pattern
        self._pattern_node[pattern_id] = node
        self._built = False
        return pattern_id

    def build(self) -> "AhoCorasick":
        """Compute failure and output links with a breadth-first traversal.

        BFS guarantees that when node v (depth d) is processed, every node of
        depth < d already has its failure link, which is all the recurrence
        needs:  fail[v] = goto(fail[parent], c), falling back until it exists.
        """
        self._bfs_order = []
        queue: deque[int] = deque()
        for child in self._children[ROOT].values():
            self._fail[child] = ROOT
            self._out_link[child] = ROOT
            queue.append(child)

        while queue:
            node = queue.popleft()
            self._bfs_order.append(node)
            for char, child in self._children[node].items():
                fallback = self._fail[node]
                while fallback != ROOT and char not in self._children[fallback]:
                    fallback = self._fail[fallback]
                self._fail[child] = self._children[fallback].get(char, ROOT)
                target = self._fail[child]
                # Output link: the failure target itself if it ends a pattern,
                # otherwise whatever the failure target's output link points to.
                self._out_link[child] = target if self._own_outputs[target] else self._out_link[target]
                queue.append(child)
        self._built = True
        return self

    # ----------------------------------------------------------------- search
    def find_all(self, text: str) -> Iterator[Match]:
        """Yield every (possibly overlapping) match, ordered by end position.

        Matches that end at the same position come out longest first.
        """
        self._ensure_built()
        state = ROOT
        for index, char in enumerate(text):
            state = self._next_state(state, char)
            yield from self._matches_ending_at(state, index + 1)

    def count_occurrences(self, text: str) -> dict[int, int]:
        """Count occurrences of every pattern in O(n + L), even when the number
        of matches is huge (e.g. patterns a, aa, aaa ... on 'aaaa...').

        Idea: count how often each state is visited, then push the counts up
        the failure tree (deepest nodes first), because visiting v also means
        every failure-ancestor of v occurs ending at that position.
        """
        self._ensure_built()
        visits = [0] * len(self._children)
        state = ROOT
        for char in text:
            state = self._next_state(state, char)
            visits[state] += 1
        for node in reversed(self._bfs_order):
            visits[self._fail[node]] += visits[node]
        return {pid: visits[node] for pid, node in self._pattern_node.items()}

    def contains_any(self, text: str) -> bool:
        """Early-exit check: stop at the first match."""
        return next(self.find_all(text), None) is not None

    def trace(self, text: str) -> Iterator[TraceStep]:
        """Step-by-step execution, including failure-link fallbacks."""
        self._ensure_built()
        state = ROOT
        for index, char in enumerate(text):
            hops = []
            while state != ROOT and char not in self._children[state]:
                state = self._fail[state]
                hops.append(state)
            state = self._children[state].get(char, ROOT)
            yield TraceStep(index, char, tuple(hops), state,
                            tuple(self._matches_ending_at(state, index + 1)))

    # ------------------------------------------------------------ inspection
    @property
    def node_count(self) -> int:
        return len(self._children)

    @property
    def pattern_count(self) -> int:
        return len(self._pattern_text)

    def pattern(self, pattern_id: int) -> str:
        return self._pattern_text[pattern_id]

    def export(self) -> list[dict]:
        """Plain-data view of every node (for visualisers and debugging)."""
        self._ensure_built()
        return [
            {
                "id": node,
                "depth": self._depth[node],
                "children": dict(self._children[node]),
                "fail": self._fail[node],
                "output_link": self._out_link[node],
                "outputs": list(self._own_outputs[node]),
            }
            for node in range(len(self._children))
        ]

    # --------------------------------------------------------------- helpers
    def _new_node(self, depth: int) -> int:
        self._children.append({})
        self._fail.append(ROOT)
        self._out_link.append(ROOT)
        self._own_outputs.append([])
        self._depth.append(depth)
        return len(self._children) - 1

    def _next_state(self, state: int, char: str) -> int:
        children = self._children
        while state != ROOT and char not in children[state]:
            state = self._fail[state]
        return children[state].get(char, ROOT)

    def _matches_ending_at(self, state: int, end: int) -> Iterator[Match]:
        node = state if self._own_outputs[state] else self._out_link[state]
        while node != ROOT:
            for pattern_id in self._own_outputs[node]:
                length = self._depth[node]
                yield Match(pattern_id, self._pattern_text[pattern_id], end - length, end)
            node = self._out_link[node]

    def _ensure_built(self) -> None:
        if not self._built:
            self.build()
