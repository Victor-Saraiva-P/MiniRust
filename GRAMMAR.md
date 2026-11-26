# Gramática MiniRust

Especificação oficial da linguagem, baseada na BNF entregue na disciplina de Compiladores.
O primeiro não terminal é o símbolo inicial. Os terminais literais estão entre aspas;
`IDENT`, `NUM` e `FORMATO` são categorias léxicas. `ε` representa a produção vazia.

```bnf
<programa> ::= <funcao> <outras_funcoes>
<outras_funcoes> ::= <funcao> <outras_funcoes> | ε
<funcao> ::= "fn" IDENT "(" <parametros_opt> ")" <tipo_retorno_opt> <bloco>
<parametros_opt> ::= <parametros> | ε
<parametros> ::= <parametro> <parametros_resto>
<parametros_resto> ::= "," <parametro> <parametros_resto> | ε
<parametro> ::= IDENT ":" <tipo>
<tipo> ::= "i32" | "bool"
<tipo_retorno_opt> ::= "->" <tipo> | ε
<bloco> ::= "{" <lista_comandos> "}"
<lista_comandos> ::= <comando> <lista_comandos> | ε
<comando> ::= "let" IDENT ":" <tipo> "=" <expressao> ";"
            | IDENT <apos_ident_comando> ";"
            | "if" <expressao> <bloco> <else_opt>
            | "while" <expressao> <bloco>
            | "return" <expressao> ";"
            | "break" ";"
            | "continue" ";"
            | "println!" "(" FORMATO "," <imprimivel> ")" ";"
<apos_ident_comando> ::= "=" <expressao> | "(" <argumentos_opt> ")"
<else_opt> ::= "else" <bloco> | ε
<imprimivel> ::= IDENT | NUM | "true" | "false"
<argumentos_opt> ::= <argumentos> | ε
<argumentos> ::= <expressao> <argumentos_resto>
<argumentos_resto> ::= "," <expressao> <argumentos_resto> | ε
<expressao> ::= <soma> <comparacao_opt>
<comparacao_opt> ::= <operador_relacional> <soma> | ε
<operador_relacional> ::= "==" | "!=" | ">" | ">=" | "<" | "<="
<soma> ::= <produto> <soma_resto>
<soma_resto> ::= "+" <produto> <soma_resto>
               | "-" <produto> <soma_resto> | ε
<produto> ::= <primario> <produto_resto>
<produto_resto> ::= "*" <primario> <produto_resto>
                  | "/" <primario> <produto_resto> | ε
<primario> ::= IDENT <apos_ident_expressao> | NUM
             | "true" | "false" | "(" <expressao> ")"
<apos_ident_expressao> ::= "(" <argumentos_opt> ")" | ε
```

## Convenções léxicas

- IDENT: `[A-Za-z][A-Za-z0-9_]*`; distinção entre maiúsculas e minúsculas.
- NUM: `[0-9]+`; o lexema não é convertido para inteiro nesta etapa.
- FORMATO: exatamente `"{}"`, incluindo as aspas.
- Palavras-chave não são identificadores. `println!` é um único token.
- Espaços, tabulações, quebras de linha, comentários `//` e `/* ... */` são descartados. Comentários de bloco não se aninham; ausência do delimitador final é erro léxico.
- EOF é o marcador de fim de entrada ($), não um símbolo escrito no programa.

## Limites da linguagem

Não há operadores unários, operadores lógicos, strings genéricas, inferência de tipos,
`else if`, comparação encadeada, declaração sem inicialização ou exigência de função main.
A gramática descreve sintaxe, não regras de tipos, escopo ou fluxo de controle.
