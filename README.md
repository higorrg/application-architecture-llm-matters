# Arquitetura de Aplicação Ainda é Relevante em Desenvolvimento com IA?

Experimento que compara o custo, em tokens de LLM, de implementar e corrigir a mesma API em Java com Quarkus, com boas práticas (Clean Code, SOLID, arquitetura hexagonal) e sem elas.

## Como navegar

| Branch | Conteúdo |
|---|---|
| `main` | Esta página, o [artigo](docs/ARTIGO.md), as [métricas](docs/METRICAS.md), o [protocolo](docs/PROTOCOLO.md), a especificação e o script de medição |
| `fase-1` | Três execuções, cada uma com um projeto hexagonal e um simples, implementados por subagentes isolados |
| `fase-2` | As mesmas execuções depois da mudança de regras |
| `piloto` | A execução piloto, sem subagentes isolados (ver aviso no artigo) |

Em `fase-1` e `fase-2`, cada execução fica em `execucoes/execucao-N/`, com as pastas `projeto-a-hexagonal/` e `projeto-b-simples/`.

Para rodar um projeto, entre na pasta e execute `./mvnw quarkus:dev` (API em `http://localhost:8080`) ou `./mvnw test -Dquarkus.http.test-port=0`.
