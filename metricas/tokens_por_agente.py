"""Soma o uso de tokens de cada subagente do experimento, separado por fase.

Uso:
    python3 tokens_por_agente.py <pasta-subagents> <agentes.csv> <instante-de-corte-UTC>

<pasta-subagents>: pasta com os transcripts agent-<id>.jsonl do Claude Code
<agentes.csv>: linhas "execucao,projeto,agentId"
<instante-de-corte-UTC>: AAAA-MM-DDTHH:MM:SS, momento em que a fase 2 começou.
Tokens antes do corte são a fase 1; depois, a fase 2.

Custo relativo (preço relativo ao input base, tabela da API da Anthropic):
escrita de cache de 1 h = 2x, leitura de cache = 0,1x, saída = 5x.
"""
import csv
import json
import os
import sys

PESO = dict(inp=1.0, cw=2.0, cr=0.1, out=5.0)


def agregar(rows, cond):
    first, usage = {}, {}
    for r in rows:
        m = r.get("message")
        if not isinstance(m, dict) or m.get("role") != "assistant" or "usage" not in m:
            continue
        mid, ts = m["id"], r["timestamp"].replace("Z", "")
        if mid not in first or ts < first[mid]:
            first[mid] = ts
        usage.setdefault(mid, m["usage"])
    t = dict(calls=0, inp=0, cw=0, cr=0, out=0)
    for mid, ts in first.items():
        if cond(ts):
            u = usage[mid]
            t["calls"] += 1
            t["inp"] += u.get("input_tokens", 0)
            t["cw"] += u.get("cache_creation_input_tokens", 0)
            t["cr"] += u.get("cache_read_input_tokens", 0)
            t["out"] += u.get("output_tokens", 0)
    t["novos"] = t["inp"] + t["cw"] + t["out"]
    t["custo"] = t["inp"] * PESO["inp"] + t["cw"] * PESO["cw"] + t["cr"] * PESO["cr"] + t["out"] * PESO["out"]
    return t


def main(pasta, csv_path, corte):
    print(f"{'execucao':12s}{'projeto':22s}{'fase':6s}{'chamadas':>9s}{'novos':>10s}{'cache_r':>12s}{'custo_rel':>12s}")
    with open(csv_path) as f:
        for execucao, projeto, agent in csv.reader(f):
            rows = [json.loads(l) for l in open(os.path.join(pasta, f"agent-{agent}.jsonl"))]
            for fase, cond in (("1", lambda t: t < corte), ("2", lambda t: t >= corte)):
                t = agregar(rows, cond)
                print(f"{execucao:12s}{projeto:22s}{fase:6s}{t['calls']:>9d}{t['novos']:>10d}{t['cr']:>12d}{t['custo']:>12.0f}")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], sys.argv[3])
