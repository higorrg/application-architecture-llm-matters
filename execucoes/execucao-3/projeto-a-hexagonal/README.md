# Biblioteca (arquitetura hexagonal)

API REST da Fase 1 do sistema de biblioteca, em Java 25 com Quarkus 4.0.2, Hibernate ORM / Panache e H2 em memória.

## Arquitetura

```
src/main/java/br/edu/biblioteca
├── domain/                 Modelo e regras puras (sem frameworks)
│   ├── model/              Livro, Membro, Emprestimo
│   └── exception/          Erros de domínio (não encontrado, conflito, dados inválidos)
├── application/
│   ├── port/in/            Casos de uso expostos (GerenciarLivrosUseCase, ...)
│   ├── port/out/           Portas de saída (repositórios, RelogioPort)
│   └── service/            Implementação dos casos de uso (orquestra regras entre agregados)
└── adapter/
    ├── in/rest/            Adaptador REST (recursos JAX-RS, DTOs, mapeamento de erros)
    └── out/                Adaptadores de saída (Panache/H2 e relógio do sistema)
```

O domínio não depende de Quarkus, JPA ou JAX-RS. As regras 1, 4, 5 e 9 vivem nos próprios objetos de domínio; as regras 2, 3 e 8 dependem de consultas e ficam nos serviços de aplicação.

## Como rodar

Pré-requisitos: JDK 25 e Maven (ou use o `./mvnw` incluído).

```bash
./mvnw quarkus:dev        # desenvolvimento, porta 8080
./mvnw quarkus:run        # após package, executa o jar
```

Endpoints: `/livros`, `/membros`, `/emprestimos`, `/membros/{id}/pagamento-multas`.

## Como testar

```bash
./mvnw test -Dquarkus.http.test-port=0
```

A porta `0` faz o Quarkus escolher uma porta livre, evitando conflito com outras execuções em paralelo.

Os testes cobrem:

- `domain/model`: testes unitários das entidades e das regras de domínio (multa, prazo, atraso, pagamento, invariantes do livro).
- `api/RegrasDeNegocioTest`: uma seção por regra de negócio (1 a 9), exercitada pela API.
- `api/*ApiTest`: CRUD e caminhos de erro de cada recurso (400, 404, 409).

Nos testes, o relógio é substituído por `RelogioDeTeste` (alternativa CDI), o que permite simular atrasos sem esperar dias.
