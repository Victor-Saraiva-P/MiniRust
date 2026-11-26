# Análise léxica

O lexer utiliza expressões regulares compiladas com Pattern. Para cada posição, Matcher.region e lookingAt verificam os padrões que começam no cursor. Seleciona-se o maior lexema válido (maximal munch); em empate, a ordem de declaração prioriza palavras-chave sobre IDENT.

| Categoria | Padrão |
|---|---|
| IDENT | `[A-Za-z][A-Za-z0-9_]*` |
| NUM | `[0-9]+` |
| FORMATO | literal `"{}"` |
| Palavras-chave e operadores | Pattern.quote do literal |
| Espaços e quebras de linha | `[ \\t\\r\\n]+` |
| Comentário de linha | `//[^\\r\\n]*` |
| Comentário de bloco | `/\\*[\\s\\S]*?\\*/` |

A classe TokenType lista o vocabulário léxico. Operadores compostos como >=, != e -> vencem os prefixos menores. Palavras reservadas só vencem IDENT no empate de comprimento, portanto ifElse é um identificador.

Tokens armazenam categoria, lexema, linha e coluna (a partir de 1). CRLF é uma única quebra de linha; tabulação conta como uma coluna. O EOF é acrescentado no final. NUM preserva o texto, sem conversão ou validação de limite de i32.

Espaços e comentários não produzem tokens. Comentários não se aninham. Comentário de bloco sem fechamento gera erro. Caracteres não reconhecidos e strings diferentes do formato fixo são diagnosticados; o lexer continua quando possível. A tabela de símbolos registra identificadores distintos e suas ocorrências, sem tipos ou escopos.

## Exemplo

`let x: i32 = 10;` produz LET, IDENT, COLON, I32, ASSIGN, NUM, SEMICOLON e EOF.

Os padrões correspondem a linguagens regulares; o reconhecimento é realizado pelas expressões regulares do Java, não por um gerador de analisadores.
