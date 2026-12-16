# Arquitetura de Aplicação Ainda é Relevante em Desenvolvimento com IA?

Muita gente hoje acredita que, com uma LLM escrevendo o código, arquitetura deixou de importar. Se a IA gera a aplicação em minutos, para que separar camadas, criar portas e adaptadores?

Eu quis medir isso. Pelo menos para um caso pequeno.

## O experimento

Construí a mesma API em Java com Quarkus 4: uma biblioteca com livros, membros e empréstimos, com CRUD e regras de negócio. Fiz duas versões, com a mesma especificação e os mesmos testes de comportamento:

- **Projeto A:** boas práticas. Clean Code, SOLID e arquitetura hexagonal, com domínio puro, casos de uso e adaptadores separados.
- **Projeto B:** a forma mais simples possível. Entidades, regras e endpoints juntos em um único arquivo.

Depois, simulei uma correção de regra de negócio que chega após a entrega: multa com teto e bloqueio de empréstimo para quem tem multa pendente. A mesma correção foi aplicada aos dois projetos.

A pergunta era: codificar com LLM é mais barato sem boas práticas, e a correção compensa a economia?

## Como medi

Medi os tokens a partir do registro de uso do próprio Claude Code, etapa por etapa. Usei o custo relativo, que pondera leitura e escrita de cache pelos preços da API. Sem essa ponderação, a leitura de cache domina o total.

## O que os números mostram

| | Projeto B (simples) | Projeto A (hexagonal) |
|---|---:|---:|
| Fase 1: implementar | 379k | 293k |
| Fase 2: corrigir | 101k | 37k |
| **Total** | **480k** | **330k** |

*Custo relativo em "tokens de input equivalentes".*

Dois resultados me surpreenderam:

1. **O projeto com boas práticas saiu mais barato também na implementação.** Ele tem quase quatro vezes mais código de produção (1.168 linhas contra 307). Mas o projeto simples consumiu mais tokens, porque precisou de mais iterações. Errei a propriedade de schema do Quarkus 4, a configuração de `@Consumes` e algumas asserções de teste. São erros de framework, não de arquitetura, mas entraram na conta.

2. **Na correção, a diferença foi de 101k para 37k.** Só que a mudança de código foi parecida: 57 linhas no simples e 81 no hexagonal, espalhadas em mais arquivos. A diferença veio do número de iterações, não do tamanho da mudança.

## A resposta, com cautela

Neste experimento, **não**. A hipótese de que o código sem boas práticas sai mais barato na implementação e mais caro na correção não se confirmou. O projeto simples custou mais nas duas fases.

Mas tenho que ser honesto sobre o que esses números significam:

- **É uma execução por projeto.** Não há repetição, então não há margem de erro.
- **A ordem importa.** Fiz o simples primeiro. O hexagonal se beneficiou do contexto e da especificação já presentes na sessão.
- **Os erros do simples foram acidentais.** Se eu tivesse acertado a configuração na primeira tentativa, a diferença de custo na fase 1 seria outra.
- **A correção foi pequena.** Duas regras. Uma mudança maior, espalhada por muitas partes do sistema, pode favorecer ainda mais a separação de responsabilidades.

O que eu concluo é mais modesto: para uma API pequena, com uma LLM capaz e um contexto bem preparado, a arquitetura não ficou mais cara de gerar. Ela também não ficou mais cara de corrigir. A economia de começar sem boas práticas não apareceu aqui.

## Para inspecionar

Todo o código, a especificação, a mudança da fase 2 e o script de medição estão no GitHub:

https://github.com/higorrg/application-architecture-llm-matters

Cada fase é uma branch (`fase-1` e `fase-2`), com as duas implementações lado a lado. Os números completos estão em `docs/METRICAS.md`.

Se você já usa LLM para gerar código de produção, vale a pergunta: quanto do seu custo está na geração e quanto está na correção?

#IA #Arquitetura #Quarkus #Java #DesenvolvimentoDeSoftware
