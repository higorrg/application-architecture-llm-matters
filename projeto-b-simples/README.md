# Projeto B — Implementação simples, sem boas práticas

Implementação da [especificação da fase 1](../docs/ESPECIFICACAO-FASE-1.md) da forma mais direta possível: entidades, regras e endpoints juntos em um único arquivo de recurso.

## Estrutura

```
src/main/java/br/edu/biblioteca/
├── Livro.java
├── Membro.java
├── Emprestimo.java
└── BibliotecaResource.java   todos os endpoints e regras
```

## Executar

```bash
./mvnw quarkus:dev      # sobe a API em http://localhost:8080
./mvnw test             # roda os testes
```
