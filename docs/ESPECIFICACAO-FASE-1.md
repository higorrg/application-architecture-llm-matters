# Especificação — Sistema de Biblioteca (Fase 1)

Esta especificação é idêntica para os dois projetos. Qualquer diferença de comportamento entre eles é um erro.

Campo "obrigatório" significa não nulo e não vazio (após remover espaços).

## Stack

- Java 25, Quarkus 4.0.2, Maven (padrão gerado pelo Quarkus 4 com o JDK instalado)
- REST com JSON (Jackson)
- Persistência com Hibernate ORM / Panache
- Banco H2 em memória
- Testes com JUnit 5 e REST Assured

## Entidades

**Livro (Book)**
- `id` (Long, gerado)
- `titulo` (obrigatório)
- `autor` (obrigatório)
- `isbn` (obrigatório, único)
- `totalExemplares` (inteiro, mínimo 1)
- `exemplaresDisponiveis` (inteiro, calculado pelo sistema)

**Membro (Member)**
- `id` (Long, gerado)
- `nome` (obrigatório)
- `email` (obrigatório, único)

**Empréstimo (Loan)**
- `id` (Long, gerado)
- `livroId`, `membroId`
- `dataEmprestimo` (data de hoje no momento da criação)
- `dataPrevistaDevolucao` (`dataEmprestimo` + 14 dias)
- `dataDevolucao` (nula até a devolução)
- `multa` (decimal em reais, nula até a devolução)

## Regras de negócio (Fase 1)

1. Um livro só pode ser emprestado se houver pelo menos um exemplar disponível. Ao emprestar, `exemplaresDisponiveis` diminui em 1.
2. Um membro pode ter no máximo **3 empréstimos ativos** (sem devolução) ao mesmo tempo.
3. Um membro com **qualquer empréstimo ativo atrasado** (hoje > `dataPrevistaDevolucao`) não pode fazer novo empréstimo.
4. Na devolução, `exemplaresDisponiveis` aumenta em 1 e a data de devolução é registrada.
5. Na devolução atrasada, a multa é de **R$ 1,00 por dia de atraso**, sem teto. Devolução no prazo gera multa zero.
6. A multa fica pendente até o pagamento. Um membro com multa pendente pode emprestar normalmente nesta fase.
7. Pagar multas quita todas as multas pendentes do membro de uma vez.
8. Um livro com empréstimo ativo não pode ser excluído. Retorna erro de conflito.
9. Um livro não pode ter `totalExemplares` reduzido abaixo do número de empréstimos ativos dele. Retorna erro de conflito.

## Endpoints

| Método | Caminho | Descrição | Sucesso | Erro |
|---|---|---|---|---|
| POST | `/livros` | Cria livro | 201 | 400 dados inválidos; 409 ISBN duplicado |
| GET | `/livros` | Lista livros | 200 | — |
| GET | `/livros/{id}` | Busca livro | 200 | 404 |
| PUT | `/livros/{id}` | Atualiza livro | 200 | 400; 404; 409 ISBN duplicado ou regra 9 |
| DELETE | `/livros/{id}` | Exclui livro | 204 | 404; 409 regra 8 |
| POST | `/membros` | Cria membro | 201 | 400; 409 e-mail duplicado |
| GET | `/membros` | Lista membros | 200 | — |
| GET | `/membros/{id}` | Busca membro | 200 | 404 |
| PUT | `/membros/{id}` | Atualiza membro | 200 | 400; 404; 409 e-mail duplicado |
| DELETE | `/membros/{id}` | Exclui membro | 204 | 404; 409 se tiver empréstimo ativo |
| POST | `/emprestimos` | Cria empréstimo (body: `livroId`, `membroId`) | 201 | 400; 404; 409 regras 1, 2 ou 3 |
| GET | `/emprestimos` | Lista empréstimos | 200 | — |
| POST | `/emprestimos/{id}/devolucao` | Registra devolução e calcula multa | 200 | 404; 409 se já devolvido |
| POST | `/membros/{id}/pagamento-multas` | Quita multas pendentes | 200 (retorna total pago) | 404 |

Corpo de erro: `{"mensagem": "..."}`. Para violação de regra de negócio, usar HTTP 409.

## Critérios de aceite

- Testes automatizados cobrindo as regras 1 a 9 e os principais caminhos de erro.
- `mvn test` passa em cada projeto.
- `mvn quarkus:dev` ou `mvn quarkus:run` sobe a aplicação.
- Cada projeto tem README com como rodar e testar.
