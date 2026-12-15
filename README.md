# Arquitetura de Aplicação Ainda é Relevante em Desenvolvimento com IA?

Experimento que compara o custo, em tokens de LLM, de implementar e corrigir a mesma API em Java com Quarkus de duas formas: com boas práticas (Clean Code, SOLID, arquitetura hexagonal) e sem elas.

## Como navegar

| Branch | Conteúdo |
|---|---|
| `main` | Esta página, o [artigo](docs/ARTIGO.md), as [métricas](docs/METRICAS.md), a [especificação da fase 1](docs/ESPECIFICACAO-FASE-1.md) e o script de medição |
| `fase-1` | Os dois projetos implementados do zero pela LLM |
| `fase-2` | Os dois projetos depois da mudança de regras, com [o documento da mudança](docs/MUDANCA-FASE-2.md) |

Em cada branch de fase há duas pastas:

- `projeto-a-hexagonal/`: arquitetura hexagonal com boas práticas.
- `projeto-b-simples/`: implementação direta, sem boas práticas.

Para rodar um projeto, entre na pasta e execute `./mvnw quarkus:dev` (API em `http://localhost:8080`) ou `./mvnw test`.

## Conclusão resumida

Veja o [artigo](docs/ARTIGO.md) e os números completos em [docs/METRICAS.md](docs/METRICAS.md).
