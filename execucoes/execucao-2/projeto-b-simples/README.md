# biblioteca-simples

API REST de biblioteca (Fase 1) em Quarkus 4.0.2, Java 25, Hibernate ORM/Panache e H2 em memória.
Conforme a especificação em `ESPECIFICACAO.md`, sem camadas (tudo nos recursos JAX-RS e entidades).

## Como rodar

```bash
./mvnw package -DskipTests
java -jar target/quarkus-app/quarkus-run.jar
```

Alternativa em modo de desenvolvimento: `./mvnw quarkus:dev`.

A API sobe em `http://localhost:8080`. Exemplo: `curl -X POST localhost:8080/livros -H 'Content-Type: application/json' -d '{"titulo":"T","autor":"A","isbn":"1","totalExemplares":2}'`.

## Como testar

```bash
./mvnw test -Dquarkus.http.test-port=0
```

Os testes (JUnit 5 + REST Assured) cobrem as regras 1 a 9 e os caminhos de erro. A porta `0` evita conflito com outras execuções em paralelo.
