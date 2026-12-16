# Biblioteca (arquitetura hexagonal)

API REST de biblioteca (Fase 1) em Java 25 com Quarkus 4.0.2, Hibernate ORM / Panache e H2 em memória.

## Estrutura

```
br.edu.biblioteca
├── domain            entidades, regras de negócio e exceções (sem frameworks)
├── application
│   ├── port.in       casos de uso (interfaces) e dados de entrada
│   ├── port.out      portas de saída (repositórios e relógio)
│   └── service       implementação dos casos de uso
└── adapter
    ├── in.rest       recursos JSON (JAX-RS), DTOs e mapeamento de erros
    └── out           persistência JPA/Panache e relógio do sistema
```

## Como rodar

Pré-requisitos: JDK 25 e Maven (ou use o wrapper `./mvnw`).

```
./mvnw quarkus:dev
```

A API sobe em `http://localhost:8080`. O banco H2 é recriado a cada inicialização.

## Como testar

```
./mvnw test -Dquarkus.http.test-port=0
```

A porta aleatória (`0`) evita conflito quando há outras execuções em paralelo.

Os testes cobrem as regras de negócio 1 a 9 e os caminhos de erro:
- `domain/`: testes unitários das entidades e da política de empréstimo.
- `adapter/in/rest/`: testes de integração com REST Assured. O relógio é substituído por `RelogioDeTeste` para simular atrasos.

## Endpoints

| Método | Caminho | Descrição |
|---|---|---|
| POST | `/livros` | Cria livro |
| GET | `/livros` | Lista livros |
| GET | `/livros/{id}` | Busca livro |
| PUT | `/livros/{id}` | Atualiza livro |
| DELETE | `/livros/{id}` | Exclui livro |
| POST | `/membros` | Cria membro |
| GET | `/membros` | Lista membros |
| GET | `/membros/{id}` | Busca membro |
| PUT | `/membros/{id}` | Atualiza membro |
| DELETE | `/membros/{id}` | Exclui membro |
| POST | `/membros/{id}/pagamento-multas` | Quita multas pendentes e retorna `totalPago` |
| POST | `/emprestimos` | Cria empréstimo (`livroId`, `membroId`) |
| GET | `/emprestimos` | Lista empréstimos |
| POST | `/emprestimos/{id}/devolucao` | Registra devolução e calcula multa |

Erros seguem o formato `{"mensagem": "..."}`. Violações de regra de negócio retornam 409.
