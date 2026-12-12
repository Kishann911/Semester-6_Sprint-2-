"""
Render an automaton (built by the Python implementation) as a static SVG.

    python tools/draw_automaton.py he she his hers > docs/automaton_he_she_his_hers.svg
"""

import math
import sys
from html import escape
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
from aho_corasick import AhoCorasick  # noqa: E402

W, H, MARGIN, RADIUS = 820, 420, 60, 17


def layout(nodes):
    leaves, x = [], {}

    def visit(v):
        kids = sorted(nodes[v]["children"].items())
        if not kids:
            leaves.append(v)
        for _, child in kids:
            visit(child)
    visit(0)
    for i, v in enumerate(leaves):
        x[v] = i

    def centre(v):
        kids = list(nodes[v]["children"].values())
        if kids:
            for c in kids:
                centre(c)
            x[v] = sum(x[c] for c in kids) / len(kids)
    centre(0)
    depth = max(n["depth"] for n in nodes) or 1
    span = max(1, len(leaves) - 1)
    return {n["id"]: (MARGIN + (W - 2 * MARGIN) * x[n["id"]] / span,
                      40 + (H - 90) * n["depth"] / depth) for n in nodes}


def curve(a, b, bend):
    (x1, y1), (x2, y2) = a, b
    dx, dy = x2 - x1, y2 - y1
    length = math.hypot(dx, dy) or 1
    # stop the arrow at the target circle's edge
    x2, y2 = x2 - dx / length * (RADIUS + 3), y2 - dy / length * (RADIUS + 3)
    mx, my = (x1 + x2) / 2 - dy / length * bend, (y1 + y2) / 2 + dx / length * bend
    return f"M{x1:.1f},{y1:.1f} Q{mx:.1f},{my:.1f} {x2:.1f},{y2:.1f}"


def render(patterns):
    automaton = AhoCorasick(patterns).build()
    nodes = automaton.export()
    pos = layout(nodes)
    parent = {c: (v["id"], ch) for v in nodes for ch, c in v["children"].items()}
    out = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W + 60} {H + 40}" font-family="Helvetica, Arial, sans-serif">',
           '<rect width="100%" height="100%" fill="#ffffff"/>',
           '<defs><marker id="f" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto"><path d="M0,0L10,5L0,10z" fill="#8a918e"/></marker>'
           '<marker id="o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto"><path d="M0,0L10,5L0,10z" fill="#0b7f55"/></marker></defs>']
    for child, (par, ch) in parent.items():
        (x1, y1), (x2, y2) = pos[par], pos[child]
        out.append(f'<line x1="{x1:.1f}" y1="{y1:.1f}" x2="{x2:.1f}" y2="{y2:.1f}" stroke="#0b0c0c" stroke-width="1.6"/>')
        out.append(f'<text x="{(x1 + x2) / 2 + 8:.1f}" y="{(y1 + y2) / 2 + 4:.1f}" font-size="15" font-weight="700" fill="#0b0c0c" paint-order="stroke" stroke="#ffffff" stroke-width="4">{escape(ch)}</text>')
    for n in nodes[1:]:
        if n["fail"] != 0:
            out.append(f'<path d="{curve(pos[n["id"]], pos[n["fail"]], 34)}" fill="none" stroke="#8a918e" stroke-width="1.3" stroke-dasharray="5 4" marker-end="url(#f)"/>')
        if n["output_link"] != 0:
            out.append(f'<path d="{curve(pos[n["id"]], pos[n["output_link"]], -44)}" fill="none" stroke="#0b7f55" stroke-width="2" stroke-dasharray="2 4" stroke-linecap="round" marker-end="url(#o)"/>')
    for n in nodes:
        x, y = pos[n["id"]]
        if n["outputs"]:
            out.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{RADIUS + 4}" fill="none" stroke="#0b0c0c" stroke-width="1.3"/>')
            label = " ".join(f"#{i} {escape(patterns[i])}" for i in n["outputs"])
            out.append(f'<text x="{x + RADIUS + 9:.1f}" y="{y + 5:.1f}" font-size="13" font-weight="700" fill="#0b7f55" paint-order="stroke" stroke="#ffffff" stroke-width="4">{label}</text>')
        out.append(f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{RADIUS}" fill="#ffffff" stroke="#0b0c0c" stroke-width="1.6"/>')
        out.append(f'<text x="{x:.1f}" y="{y + 5:.1f}" text-anchor="middle" font-size="14" font-weight="700">{n["id"]}</text>')
    out.append(f'<text x="{MARGIN}" y="{H + 25}" font-size="13" fill="#5f6664">solid = goto edge   ·   grey dashed = failure link (links to root omitted)   ·   green dotted = output link   ·   double ring = pattern end</text>')
    out.append("</svg>")
    return "\n".join(out)


if __name__ == "__main__":
    print(render(sys.argv[1:] or ["he", "she", "his", "hers"]))
