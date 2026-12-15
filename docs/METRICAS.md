# Métricas do experimento

Este documento registra o consumo de tokens e o tamanho do código em cada etapa do experimento. Ele é a base da conclusão do [artigo](ARTIGO.md).

## Como os tokens foram medidos

Os números vêm do registro de uso que o Claude Code grava para cada chamada à API (`usage`: input, escrita e leitura de cache, saída). O script [`metricas/tokens_por_etapa.py`](../metricas/tokens_por_etapa.py) soma esses valores por etapa, usando as janelas de tempo registradas durante a execução.

Duas grandezas são reportadas:

- **Novos** = input + escrita de cache + saída. É o que a LLM processou de conteúdo novo.
- **Custo relativo** = input × 1 + escrita de cache × 2 + leitura de cache × 0,1 + saída × 5. Os pesos vêm da [tabela de preços da API](https://platform.claude.com/docs/en/about-claude/pricing): escrita de cache de 1 h custa 2x o input base, leitura 0,1x e saída 5x. Os pesos são proporcionais entre os modelos da família 5.5, então a comparação entre etapas se mantém. O custo relativo é expresso em "tokens de input equivalentes".

A leitura de cache é a maior parcela bruta, porque cada chamada relê o contexto inteiro da sessão. Por isso o custo relativo é a medida mais justa.

## Consumo por etapa

| Etapa | Chamadas à API | Novos | Leitura de cache | Custo relativo |
|---|---:|---:|---:|---:|
| 0. Setup: CLAUDE.md, decisões, especificação | 6 | 36.431 | 238.715 | 121k |
| 1. Fase 1, projeto B (simples) | 19 | 73.225 | 1.305.131 | 379k |
| 2. Fase 1, projeto A (hexagonal) | 8 | 64.396 | 872.378 | 293k |
| 3a. Fase 2, projeto B (regras) | 3 | 16.622 | 379.479 | 101k |
| 3b. Fase 2, projeto A (regras) | 1 | 7.579 | 131.493 | 37k |
| 4. Fechamento (commits, relatório) | 1 | 3.762 | 136.055 | 22k |
| **Total** | **38** | **202.015** | **3.063.251** | **953k** |

A etapa 3a inclui o commit de documentação da fase 2. A etapa 2 inclui o README e o commit de documentação da `main`.

## Consumo por projeto

| | Projeto B (simples) | Projeto A (hexagonal) |
|---|---:|---:|
| Fase 1 (custo relativo) | 379k | 293k |
| Fase 2 (custo relativo) | 101k | 37k |
| **Total dos dois projetos** | **480k** | **330k** |

## Tamanho do código

| | Projeto B (simples) | Projeto A (hexagonal) |
|---|---:|---:|
| Código de produção, fase 1 (linhas Java) | 307 em 4 arquivos | 1.168 em 32 arquivos |
| Código de teste, fase 1 (linhas) | 170 | 252 |
| Testes, fase 1 | 10 (API) | 19 (10 API + 9 domínio) |
| Testes, fase 2 | 12 (API) | 23 (12 API + 11 domínio) |
| Mudança da fase 2 (`git diff`) | 2 arquivos, +46 / -11 | 4 arquivos, +67 / -14 |

## Limitações

- **Uma execução por projeto.** Não há repetição, portanto não há intervalo de confiança.
- **Ordem fixa.** O projeto B foi feito antes do A na mesma sessão. O A se beneficiou do contexto e da especificação já presentes, o que favorece o A no custo medido.
- **Tentativas e erros contam.** Parte do custo do B vem de correções de configuração do framework (nome da propriedade de schema do Quarkus 4) e de asserções de teste. Esses erros não são de arquitetura, mas entram no custo.
- **Mesma sessão, mesmo modelo.** Todas as chamadas usaram o mesmo modelo e o mesmo contexto acumulado. Uma sessão nova por projeto poderia mudar os números.
- **Correção pequena.** A mudança da fase 2 tem duas regras. Mudanças maiores ou espalhadas podem favorecer mais a arquitetura com responsabilidades separadas.
