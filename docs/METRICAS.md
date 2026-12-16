# Métricas da rodada com subagentes

Três execuções independentes. Em cada uma, um subagente implementou o projeto A (hexagonal) e outro o projeto B (simples), e depois o mesmo subagente aplicou a mudança de regras da fase 2. Ver [PROTOCOLO.md](PROTOCOLO.md) para o desenho completo.

## Custo relativo por fase

O custo relativo pondera cada tipo de token pelo preço da API: input 1x, escrita de cache de 1 h 2x, leitura de cache 0,1x, saída 5x. Os valores estão em "tokens de input equivalentes".

| Execução | Projeto | Fase 1 (implementar) | Fase 2 (corrigir) | Total |
|---|---|---:|---:|---:|
| 1 | A (hexagonal) | 917.764 | 146.175 | 1.063.939 |
| 1 | B (simples) | 455.665 | 57.848 | 513.513 |
| 2 | A (hexagonal) | 921.944 | 130.641 | 1.052.585 |
| 2 | B (simples) | 448.002 | 143.042 | 591.044 |
| 3 | A (hexagonal) | 863.729 | 144.078 | 1.007.807 |
| 3 | B (simples) | 387.307 | 80.956 | 468.263 |

**Médias:**

| | A (hexagonal) | B (simples) | Razão A/B |
|---|---:|---:|---:|
| Fase 1 | 901.146 | 430.325 | 2,09 |
| Fase 2 | 140.298 | 93.949 | 1,49 |
| Total | 1.041.444 | 524.273 | 1,99 |

Na fase 2, a razão por execução varia de 0,91 a 2,53. Uma execução do B gastou mais na correção do que o A correspondente. Por isso a média da fase 2 não é conclusiva.

## Tokens brutos (novos)

"Novos" = input + escrita de cache + saída. Não inclui a leitura de cache, que é a parte mais barata e a que cresce com o contexto.

| Execução | A fase 1 | B fase 1 | A fase 2 | B fase 2 |
|---|---:|---:|---:|---:|
| 1 | 207.452 | 104.919 | 18.857 | 7.518 |
| 2 | 217.041 | 108.498 | 21.165 | 22.866 |
| 3 | 195.668 | 111.521 | 18.162 | 11.338 |

## Tamanho do código

| | A (hexagonal) | B (simples) |
|---|---:|---:|
| Código de produção, fase 1 (linhas Java, média) | 1.358 | 369 |
| Arquivos de produção, fase 1 (média) | 41 | 8 |
| Código de teste, fase 1 (linhas, média) | 916 | 521 |
| Testes passando, fim da fase 1 (execuções 1, 2, 3) | 64, 85, 77 | 35, 47, 47 |
| Testes passando, fim da fase 2 (execuções 1, 2, 3) | 65, 89, 78 | 37, 52, 49 |

Os números de testes da fase 1 vêm do relatório de cada subagente. Os da fase 2 foram conferidos com a execução independente.

## Tamanho da mudança da fase 2 (`git diff` entre as fases)

| Execução | Arquivos A | Linhas A | Arquivos B | Linhas B |
|---|---:|---:|---:|---:|
| 1 | 5 | 69 | 2 | 44 |
| 2 | 7 | 108 | 4 | 95 |
| 3 | 5 | 54 | 3 | 69 |

## Verificação independente

Os testes de todos os 12 projetos foram rodados de novo fora dos subagentes, com `./mvnw test -Dquarkus.http.test-port=0`. Todos passaram. As contagens batem com as relatadas pelos subagentes.

## Piloto

O piloto (uma execução, sem subagentes, na mesma sessão) está preservado na branch `piloto`. Ele mostrou o resultado oposto: o hexagonal saiu mais barato nas duas fases. A rodada com três execuções independentes não confirmou esse resultado. A diferença se deve, provavelmente, ao fato de o hexagonal ter sido feito depois do simples, no mesmo contexto, o que o favorecia.
