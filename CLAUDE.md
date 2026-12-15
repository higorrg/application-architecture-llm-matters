# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Estrutura

Repositório do experimento do artigo "Arquitetura de Aplicação Ainda é Relevante em Desenvolvimento com IA?". Cada fase é uma branch:

- `fase-1`: os dois projetos implementados do zero (ver `docs/ESPECIFICACAO-FASE-1.md` na `main`).
- `fase-2`: os mesmos projetos com a mudança de regras (ver `docs/MUDANCA-FASE-2.md`, só na `fase-2`).
- `main`: artigo, métricas, especificação e o script de medição.

Dentro de cada fase há dois projetos Maven independentes: `projeto-a-hexagonal/` e `projeto-b-simples/`. Eles precisam ter o mesmo comportamento (mesma API, mesmas regras, mesmas mensagens de erro e mesmos códigos HTTP). Diferença de comportamento entre eles é bug do experimento.

## Comandos

Dentro de cada projeto (Java 25, Quarkus 4.0.2, wrapper Maven incluso):

```bash
./mvnw test                                   # todos os testes
./mvnw test -Dtest=BibliotecaResourceTest#membroNaoPodeTerMaisDeTresEmprestimosAtivos
./mvnw test -Dtest='domain.*'                 # só testes unitários de domínio (só no projeto A)
./mvnw quarkus:dev                            # API em http://localhost:8080
```

Não há lint configurado.

## Arquitetura

- **Projeto A (`adapter/`, `application/`, `domain/`):** o domínio (`Livro`, `Membro`, `Emprestimo`) não importa framework e contém as regras. `application/port/in` define os casos de uso, `application/port/out` os repositórios e o relógio, e `application/service` os implementa. Os adaptadores ficam em `adapter/in/rest` (DTOs e exception mappers) e `adapter/out/persistence` (entidades JPA separadas do domínio).
- **Projeto B:** tudo em `BibliotecaResource.java`. As entidades Panache são o próprio modelo. As regras e a validação ficam inline nos endpoints.
- Os dois usam H2 em memória com `quarkus.hibernate-orm.schema-management.strategy=drop-and-create`. No Quarkus 4 a propriedade antiga `database.generation` é ignorada silenciosamente.

## Pontos de atenção

- Os testes de API são idênticos nos dois projetos, exceto pela forma de inserir o empréstimo atrasado (entidade direta no B, porta de saída no A).
- Valores monetários saem como `5.0` no JSON. Os testes comparam com `equalTo(5.0f)` ou com `getDouble`.
- Um `POST` sem corpo não pode herdar `@Consumes` de classe, senão responde 415.

## Métricas

Os tokens são medidos a partir do transcript da sessão com `metricas/tokens_por_etapa.py`. Detalhes e limitações em `docs/METRICAS.md`.
