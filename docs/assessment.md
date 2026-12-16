# Rastreabilidade — 1ª VA de Compiladores

O enunciado da professora Maria Sibaldo solicita a implementação dos analisadores léxico e sintático para a gramática construída.

| Requisito | Produção principal | Exemplo |
|---|---|---|
| Variáveis inteiras e booleanas | comando, tipo | let x: i32 = 0; / let b: bool = true; |
| Procedimentos e funções com/sem parâmetros | funcao, parametros_opt, tipo_retorno_opt | fn iniciar() {} / fn calcular(a: i32, b: i32) -> i32 |
| Atribuição | apos_ident_comando | x = x + 1; |
| Chamadas | apos_ident_comando, apos_ident_expressao | imprimir(x); / calcular(4, 3) |
| If e else | comando, else_opt | if x >= 8 { break; } else { imprimir(x); } |
| While | comando | while x < limite {} |
| Return | comando | return true; |
| Break e continue | comando | break; / continue; |
| Impressão de variável/constante | comando, imprimivel | println!("{}", x); / println!("{}", 42); |
| Expressões aritméticas | soma, produto, primario | (a + b) * 2 - 4 / 2 |
| Expressões relacionais | expressao, operador_relacional | ==, !=, >, >=, <, <= |

O programa examples/valid/complete.mr reúne todas as construções. ParserTest contém testes parametrizados por comando e operador; CompilerIntegrationTest testa os exemplos e a CLI. LexerTest verifica padrões, maximal munch, comentários e diagnósticos. Os testes de gramática verificam FIRST, FOLLOW, tabela e conflitos.

A tabela de símbolos preliminar, a árvore de derivação, os diagnósticos e o trace complementam a entrega. A análise semântica pertence à segunda VA, portanto o analisador aceita sintaticamente, por exemplo, let x: i32 = true;.

## Demonstração

1. Executar mvn clean verify.
2. Executar o JAR com complete.mr e --tokens --symbols.
3. Exibir --first --follow --table para demonstrar a geração LL(1).
4. Demonstrar --trace --derivation-tree com um programa curto.
5. Executar lexical-error.mr e syntax-error.mr para mostrar os diagnósticos e a recuperação.
