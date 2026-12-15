# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Estado do repositório

Em 2026-12-15 o repositório está vazio: não há código, build, nem README. Nenhum comando de build/teste existe ainda. Quando o projeto Quarkus for criado, adicione aqui os comandos reais (Maven ou Gradle, como rodar testes únicos, como subir o app) em vez de presumi-los.

## Propósito

Experimento para sustentar a tese e gerar um artigo para o LinkedIn com o título "Arquitetura de Aplicação Ainda é Relevante em Desenvolvimento com IA?".

A pergunta central do artigo: codificar com LLM é mais econômico com ou sem boas práticas de design (Clean Code, SOLID, arquitetura hexagonal), considerando também o custo de correção? A hipótese a testar é que desenvolver sem boas práticas pode ser mais barato na implementação, mas mais caro na correção.

## Os dois projetos

Ambos são APIs REST simples em Java com Quarkus, com CRUD e regras de negócio. Precisam implementar o mesmo escopo funcional para que a comparação seja justa.

- **Projeto A (com boas práticas):** Clean Code, SOLID e arquitetura hexagonal (portas e adaptadores).
- **Projeto B (sem boas práticas):** a forma mais simples possível, evitando deliberadamente boas práticas de design.

## Fases do experimento

1. **Fase 1:** implementação dos dois projetos do zero pela LLM.
2. **Fase 2:** correção de lógica de regra de negócio nos dois projetos (a mesma correção aplicada a ambos).

Em cada fase, o consumo de tokens precisa ser monitorado e registrado por tarefa, para que o artigo compare custo de implementação e custo de correção. O formato desse registro ainda não foi definido.

## Entregáveis

- Código dos dois projetos nas duas fases, hospedado no GitHub para que leitores possam inspecionar e navegar pelas fases.
- Artigo em português, pronto para publicar no LinkedIn, com a conclusão sobre custo com e sem boas práticas.

## Decisões pendentes (não decidir sozinho)

- Organização no GitHub: uma branch por fase ou uma pasta por fase.
- Domínio da API CRUD e as regras de negócio.
- Versões de Java e Quarkus, e ferramenta de build.
- Persistência (banco de dados e forma de executá-lo).
- Formato e local do registro de tokens.
- Local de saída do artigo.
