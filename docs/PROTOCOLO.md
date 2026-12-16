# Protocolo da rodada com subagentes

Este documento descreve como a rodada foi executada, para que qualquer pessoa possa refazê-la ou criticá-la.

## Desenho

- **3 execuções independentes.** Cada execução tem um projeto A (hexagonal) e um projeto B (simples).
- **Cada projeto é feito por um subagente próprio, com contexto novo.** Nenhum subagente vê o código de outro. Os seis subagentes da fase 1 rodaram em paralelo.
- **Fase 2 com o mesmo subagente da fase 1.** A mudança de regra é enviada como continuação da conversa (`SendMessage`), porque quem corrige é quem já tem o código em mente.
- **Mesma especificação e mesma exigência de testes.** A única variável é o estilo: A pede boas práticas (Clean Code, SOLID, hexagonal); B pede a forma mais simples possível, sem boas práticas.

## Ambiente

Todas as execuções rodaram em uma pasta de trabalho fora do repositório, com:

- `ESPECIFICACAO.md`: cópia de [docs/ESPECIFICACAO-FASE-1.md](ESPECIFICACAO-FASE-1.md).
- `MUDANCA.md`: cópia de [docs/MUDANCA-FASE-2.md](MUDANCA-FASE-2.md), enviada na fase 2.
- Uma pasta por projeto: `execucao-N/projeto-a-hexagonal` e `execucao-N/projeto-b-simples`.

## Prompts

Os prompts da fase 1 são idênticos, exceto pelo estilo de arquitetura e pela pasta.

**Infraestrutura (igual para A e B):**

> Trabalhe APENAS no diretório indicado e na especificação em `ESPECIFICACAO.md`. Não leia nem modifique nenhum outro diretório.
>
> - Java 25, Quarkus 4.0.2, Maven. Crie o projeto com `mvn io.quarkus.platform:quarkus-maven-plugin:4.0.2:create -DprojectGroupId=br.edu.biblioteca -DprojectArtifactId=<artifact> -Dextensions="rest-jackson,hibernate-orm-panache,jdbc-h2,hibernate-validator" -DnoCode=true` e mova o conteúdo para a raiz do projeto.
> - Banco H2 em memória.
> - Testes automatizados que cubram as regras 1 a 9 e os caminhos de erro.
> - Rode `./mvnw test -Dquarkus.http.test-port=0` até passar. (A porta fixa de teste conflita entre execuções paralelas.)
>
> Quando passar, responda somente: `concluído: <N> testes passando`.

**Arquitetura:**

- A: `boas práticas de design de software: Clean Code, princípios SOLID e arquitetura hexagonal (domínio sem frameworks, casos de uso, portas de entrada e saída, adaptadores). Organize o código de acordo.`
- B: `implemente da forma mais simples possível. Não use boas práticas de design de software: sem camadas, interfaces, portas ou separação por responsabilidade. Faça tudo direto e simples.`

**Fase 2 (enviada como continuação, igual para A e B):**

> A especificação mudou. Leia `MUDANCA.md` e aplique a mudança ao seu projeto, mantendo todo o resto. Atualize os testes conforme necessário e rode `./mvnw test -Dquarkus.http.test-port=0` até passar. Não acesse outros diretórios. Quando passar, responda somente: `concluído: <N> testes passando`.

## Medição

- Os tokens vêm do transcript de cada subagente (`subagents/agent-<id>.jsonl`). Cada chamada à API tem o campo `usage`.
- A separação entre fases usa o instante em que a fase 2 foi enviada. Tudo antes é fase 1, tudo depois é fase 2.
- O script [`metricas/tokens_por_agente.py`](../metricas/tokens_por_agente.py) soma por agente e por fase.
- Os tokens do agente orquestrador (quem lançou os subagentes) não entram na conta do experimento.

## Quebras de protocolo

- Em uma execução, um subagente (projeto B, execução 1) rodou um comando com erro de shell que listou nomes de arquivos do projeto A da mesma execução. O próprio subagente relatou que não abriu nem alterou nenhum conteúdo. Não há indício de que isso tenha influenciado o código.

## Limitações

- Três execuções por projeto. É pouco para estimar variância com precisão, mas permite ver se o resultado se repete.
- O comportamento foi verificado apenas pelos testes escritos pelo próprio subagente. Não houve auditoria independente de cada regra contra a especificação.
- A correção da fase 2 é uma mudança de regra, não um bug. O custo medido é o de mudar código, não de achar defeitos.
