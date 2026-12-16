# MiniRust — instruções para agentes

- Java 21 via Mise; Maven; JUnit 5; Lombok apenas quando reduz boilerplate.
- Execute `mise exec -- mvn clean verify` antes de concluir mudanças.
- GRAMMAR.md é a fonte de verdade sintática; não duplique produções no Java.
- Lexer manual com expressões regulares Java, maximal munch, posição 1-based e EOF.
- Parser preditivo tabular LL(1) manual, FIRST/FOLLOW calculados, conflito explícito,
  pilha, árvore de derivação e recuperação em modo pânico. Não utilizar geradores de analisadores.
- Mantenha lexer, gramática, parser, símbolos, diagnósticos e CLI separados.
- Records para dados imutáveis; Lombok em classes tradicionais quando útil.
- Injeção via construtor, Composition Root na CLI; sem Spring.
- Código Java em inglês; BNF original, diagnósticos, documentação e comentários em português.
- Primeira VA: somente análise léxica/sintática, árvore de derivação e tabela preliminar de identificadores.
  Não antecipar AST, análise semântica, execução ou geração de código.
- Teste todos os requisitos do enunciado e casos negativos; preserve a distinção
  entre erros léxicos, sintáticos e futuros erros semânticos.
- Evite abstrações e dependências desnecessárias. Não faça commits sem solicitação.
