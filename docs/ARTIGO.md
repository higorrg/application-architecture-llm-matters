# Arquitetura de Aplicação Ainda é Relevante em Desenvolvimento com IA?

Eu fiz um experimento com uma execução e ele me deu um resultado. Depois refiz com três execuções independentes, cada projeto feito por um subagente isolado, e o resultado mudou.

A pergunta é simples: quando uma LLM escreve o código, vale a pena gastar tokens com arquitetura (Clean Code, SOLID, hexagonal), ou sai mais barato fazer direto, sem boas práticas?

## O experimento

Uma API em Java com Quarkus 4: uma biblioteca com livros, membros e empréstimos, com CRUD e regras de negócio. Em cada execução, dois projetos com a mesma especificação e a mesma exigência de testes:

- **Projeto A:** arquitetura hexagonal com boas práticas.
- **Projeto B:** a forma mais simples possível, sem boas práticas.

Cada projeto foi feito por um subagente com contexto novo. Depois da entrega, a mesma conversa recebeu uma mudança de regra: multa com teto e bloqueio de empréstimo para quem tem multa pendente. A pergunta era: quanto custa corrigir cada um?

Medi os tokens do registro de uso de cada subagente. O custo relativo pondera leitura e escrita de cache pelos preços da API, porque a leitura de cache domina o total bruto.

## Resultados (três execuções)

| | Projeto A (hexagonal) | Projeto B (simples) | Razão A/B |
|---|---:|---:|---:|
| Fase 1: implementar | 901k | 430k | 2,1x |
| Fase 2: corrigir | 140k | 94k | 1,5x |
| **Total** | **1.041k** | **524k** | **2,0x** |

Os números são custo relativo, em tokens de input equivalentes.

Dois pontos importantes:

1. **A implementação do simples foi mais barata nas três execuções.** O projeto A tem quase quatro vezes mais código de produção (cerca de 1.360 linhas, contra 370).

2. **A correção também saiu mais barata no simples, em média, mas com variação grande.** Em uma das execuções, a correção do simples custou mais que a do hexagonal (143k contra 131k). Nas outras duas, o simples foi bem mais barato. Com três execuções não dá para afirmar nada sobre a correção.

## A resposta

A hipótese era que o código sem boas práticas sai mais barato de começar e mais caro de corrigir.

Nesta rodada, o primeiro lado se confirmou: o simples foi cerca de metade do custo na implementação. O segundo não se confirmou: na média, o simples também foi mais barato na correção. Não encontrei evidência de que a falta de arquitetura encareça a mudança de regra, pelo menos para uma API pequena e uma mudança de duas regras.

## Um aviso sobre o piloto

Antes da rodada com subagentes, fiz uma execução só, sem isolamento. O hexagonal foi feito depois do simples, no mesmo contexto, e saiu mais barato nas duas fases. Esse resultado é o oposto do que as três execuções isoladas mostraram. A diferença provavelmente vem da ordem e do contexto compartilhado, não da arquitetura. Uma execução não serve para conclusão, e o piloto está preservado para quem quiser comparar.

## Limitações

- **Três execuções por projeto.** É pouco para estimar a variação com precisão.
- **Verificação só pelos testes escritos pelos próprios subagentes.** Não auditei cada regra contra a especificação, nem medi defeitos que sobraram.
- **Uma mudança pequena.** Duas regras. Uma mudança maior ou mais espalhada pode favorecer mais a separação de responsabilidades.
- **Um modelo, uma API, um domínio.** O resultado vale para este caso.

## Para inspecionar

Especificação, protocolo, código das três execuções nas duas fases e o script de medição estão no GitHub:

https://github.com/higorrg/application-architecture-llm-matters

As métricas completas estão em `docs/METRICAS.md` e o protocolo, com os prompts usados, em `docs/PROTOCOLO.md`.

Se você usa LLM para gerar código de produção, vale medir antes de decidir: o custo de começar e o custo de mudar podem pesar em direções diferentes.

#IA #Arquitetura #Quarkus #Java #DesenvolvimentoDeSoftware
