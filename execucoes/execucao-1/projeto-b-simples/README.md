# biblioteca-simples

API REST de biblioteca (Quarkus 4.0.2, Java 25, Hibernate ORM/Panache, H2 em memória).

## Como rodar

```
./mvnw quarkus:run
```

ou em modo dev: `./mvnw quarkus:dev`. A aplicação sobe na porta 8080.

## Como testar

```
./mvnw test -Dquarkus.http.test-port=0
```

Os testes (JUnit 5 + REST Assured) cobrem as regras 1 a 9 e os caminhos de erro da especificação.
