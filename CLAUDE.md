# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Estrutura

Repositório do experimento do artigo "Arquitetura de Aplicação Ainda é Relevante em Desenvolvimento com IA?".

- `main`: documentação (artigo, métricas, protocolo, especificação, mudança da fase 2) e `metricas/tokens_por_agente.py`.
- `fase-1` e `fase-2`: código das três execuções em `execucoes/execucao-N/{projeto-a-hexagonal,projeto-b-simples}/`. A `fase-2` é a `fase-1` com a mudança de regras aplicada.
- `piloto`: execução anterior, sem subagentes isolados. Não usar como base de resultados.

Cada projeto A e B deve ter o mesmo comportamento (API, regras, códigos HTTP). A diferença deve ser só o estilo de arquitetura.

## Comandos

Dentro de cada projeto (Java 25, Quarkus 4.0.2, wrapper Maven incluso):

```bash
./mvnw test -Dquarkus.http.test-port=0
./mvnw test -Dquarkus.http.test-port=0 -Dtest=NomeDaClasseTest#metodo
./mvnw quarkus:dev
```

Use `-Dquarkus.http.test-port=0` ao rodar execuções em paralelo. Não há lint configurado.

## Pontos de atenção

- No Quarkus 4 a chave de schema é `quarkus.hibernate-orm.schema-management.strategy`. A antiga `database.generation` é ignorada.
- Não altere o código das execuções: é o registro do experimento. Mudanças vão em novas execuções.

## Métricas

Os tokens são somados por subagente com `metricas/tokens_por_agente.py`. Protocolo e limitações em `docs/PROTOCOLO.md` e `docs/METRICAS.md`.
