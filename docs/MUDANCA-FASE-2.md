# Mudança de regras — Fase 2

Após a entrega da fase 1, o responsável pela biblioteca pediu duas correções de regra de negócio. Elas são aplicadas da mesma forma aos dois projetos. Todas as outras regras e endpoints da [especificação da fase 1](ESPECIFICACAO-FASE-1.md) permanecem.

## Regra 5 (corrigida): multa com teto

- Antes: R$ 1,00 por dia de atraso, sem limite.
- Depois: **R$ 2,00 por dia de atraso, com teto de R$ 20,00 por empréstimo**.

## Regra 6 (corrigida): membro com multa pendente não empresta

- Antes: membro com multa pendente podia fazer novos empréstimos.
- Depois: membro com multa pendente recebe **HTTP 409** ao tentar emprestar, com a mensagem `membro possui multa pendente`. A multa deixa de ser pendente após `POST /membros/{id}/pagamento-multas`.

## Ordem das verificações em `POST /emprestimos`

1. Exemplar disponível (regra 1)
2. Limite de 3 empréstimos ativos (regra 2)
3. Empréstimo ativo em atraso (regra 3)
4. Multa pendente (regra 6, nova ordem)
