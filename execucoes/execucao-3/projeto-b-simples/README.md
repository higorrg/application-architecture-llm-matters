# biblioteca-simples

API REST de biblioteca (Fase 1) em Quarkus 4.0.2, Java 25, Hibernate ORM/Panache e H2 em memória.

## Como rodar

```bash
./mvnw quarkus:dev
```

A aplicação sobe em `http://localhost:8080`.

## Como testar

```bash
./mvnw test -Dquarkus.http.test-port=0
```

Os testes (JUnit 5 + REST Assured) cobrem as regras 1 a 9 e os caminhos de erro da especificação.
