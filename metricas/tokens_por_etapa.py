"""Soma o uso de tokens de uma sessão do Claude Code por etapa do experimento.

Uso:
    python3 tokens_por_etapa.py <arquivo-transcript.jsonl>

As etapas são janelas de tempo (UTC) registradas durante a execução do experimento.
Pesos de custo relativo (preço por milhão de tokens relativo ao input base, conforme
https://platform.claude.com/docs/en/about-claude/pricing): escrita de cache de 1 h = 2x,
leitura de cache = 0,1x, saída = 5x.
"""
import json
import sys
from collections import OrderedDict

JANELAS = [
    ("0 Setup: CLAUDE.md, decisões, especificação", "2000-01-01T00:00:00", "2026-12-15T23:42:32"),
    ("1 Fase 1 - projeto B (simples)", "2026-12-15T23:42:32", "2026-12-15T23:49:42"),
    ("2 Fase 1 - projeto A (hexagonal)", "2026-12-15T23:49:42", "2026-12-15T23:51:58"),
    ("3a Fase 2 - projeto B (regras)", "2026-12-15T23:51:58", "2026-12-15T23:52:57"),
    ("3b Fase 2 - projeto A (regras)", "2026-12-15T23:52:57", "2026-12-15T23:53:33"),
    ("4 Fechamento (commits, relatório)", "2026-12-15T23:53:33", "2099-01-01T00:00:00"),
]
PESO = dict(inp=1.0, cw=2.0, cr=0.1, out=5.0)


def main(caminho):
    rows = [json.loads(l) for l in open(caminho)]
    first, usage = {}, {}
    for r in rows:
        if r.get("type") != "assistant":
            continue
        m = r["message"]
        mid = m["id"]
        ts = r["timestamp"].replace("Z", "")
        if mid not in first or ts < first[mid]:
            first[mid] = ts
        usage.setdefault(mid, m.get("usage", {}))

    agg = OrderedDict((j[0], dict(calls=0, inp=0, cw=0, cr=0, out=0)) for j in JANELAS)
    for mid, ts in first.items():
        for nome, ini, fim in JANELAS:
            if ini <= ts < fim:
                u, t = usage[mid], agg[nome]
                t["calls"] += 1
                t["inp"] += u.get("input_tokens", 0)
                t["cw"] += u.get("cache_creation_input_tokens", 0)
                t["cr"] += u.get("cache_read_input_tokens", 0)
                t["out"] += u.get("output_tokens", 0)
                break

    print(f"{'etapa':42s}{'chamadas':>9s}{'novos':>10s}{'cache_r':>13s}{'custo_rel':>12s}")
    for nome, t in agg.items():
        novos = t["inp"] + t["cw"] + t["out"]
        custo = t["inp"] * PESO["inp"] + t["cw"] * PESO["cw"] + t["cr"] * PESO["cr"] + t["out"] * PESO["out"]
        print(f"{nome:42s}{t['calls']:>9d}{novos:>10d}{t['cr']:>13d}{custo:>12.0f}")


if __name__ == "__main__":
    main(sys.argv[1])
