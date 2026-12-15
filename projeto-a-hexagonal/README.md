# Projeto A — Arquitetura hexagonal com boas práticas

Implementação da [especificação da fase 1](../docs/ESPECIFICACAO-FASE-1.md) com Clean Code, SOLID e arquitetura hexagonal.

## Estrutura

```
src/main/java/br/edu/biblioteca/
├── domain/                 regras de negócio puras (sem framework)
├── application/
│   ├── port/in/            casos de uso (entrada)
│   ├── port/out/           repositórios e relógio (saída)
│   └── service/            implementação dos casos de uso
└── adapter/
    ├── in/rest/            endpoints REST e DTOs
    ├── out/persistence/    JPA com H2
    └── out/sistema/        relógio do sistema
```

## Executar

```bash
./mvnw quarkus:dev      # sobe a API em http://localhost:8080
./mvnw test             # roda os testes
```
