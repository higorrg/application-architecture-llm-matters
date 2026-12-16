# biblioteca-hexagonal

Sistema de biblioteca (Fase 1) em Java 25 e Quarkus 4.0.2, organizado em arquitetura hexagonal.

## Estrutura

- `domain`: entidades e regras de negócio (Livro, Membro, Empréstimo, política de empréstimo). Sem frameworks.
- `application`: portas de entrada (casos de uso), portas de saída (repositórios e relógio) e serviços que as implementam.
- `adaptador.entrada.rest`: endpoints REST, DTOs e mapeamento de erros de domínio para HTTP.
- `adaptador.saida.persistencia`: entidades Panache e repositórios JPA (H2 em memória).
- `adaptador.saida.tempo`: relógio do sistema.

## Como rodar

```shell script
./mvnw quarkus:dev
```

A aplicação sobe em `http://localhost:8080`. Ou, para gerar o jar e executar:

```shell script
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```

## Como testar

```shell script
./mvnw test -Dquarkus.http.test-port=0
```

Os testes de domínio (`DominioTest`) são unitários puros. Os testes de API (`api/*ApiTest`) sobem a aplicação com REST Assured e cobrem as regras 1 a 9 e os caminhos de erro. A classe `RelogioDeTeste` substitui a data atual para simular atrasos.

## Endpoints

Consulte a especificação em `ESPECIFICACAO.md`. Erros retornam `{"mensagem": "..."}`; violações de regra de negócio retornam 409.
