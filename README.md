# MiniRust

Analisadores léxico e sintático de MiniRust, desenvolvidos em Java 21 para a primeira VA de Compiladores (UFAPE). A linguagem é inspirada em Rust, mas segue exclusivamente a especificação em [GRAMMAR.md](GRAMMAR.md).

## Requisitos e execução

Java 21 e Maven 3.9.16. Com Mise instalado:

```bash
mise install
mise exec -- mvn clean verify
mise exec -- java -jar target/minirust.jar examples/valid/complete.mr
```

Sem Mise, configure o JDK 21 e Maven no ambiente e execute `mvn clean verify` e `java -jar target/minirust.jar examples/valid/complete.mr`.

O JAR é autocontido em relação às dependências de execução. Lombok é usado durante a compilação; JUnit 5 é utilizado nos testes.

## IntelliJ IDEA

Abra o projeto pelo `pom.xml` e importe o projeto Maven. Em **File > Project Structure > Project SDK**, selecione um JDK 21. Se o SDK ainda não estiver cadastrado na IDE, adicione o JDK instalado pelo Mise (o comando `mise where java` informa seu caminho) com o nome `21`.

As configurações compartilhadas estão em `.idea/runConfigurations/` e aparecem no seletor de execução da IDE:

| Grupo | Perfis |
|---|---|
| Programas válidos | Programa completo, funções, expressões e sintaxe válida com erros semânticos |
| Programas inválidos | Erros léxicos, erros sintáticos com recuperação, sintaxe não suportada e comentário não fechado |
| Inspeção | Tokens e símbolos, FIRST/FOLLOW, tabela LL(1), rastreamento, árvore de derivação e inspeção completa |
| Testes | Todos os testes JUnit |

Os perfis de aplicação executam a classe `Main` diretamente, permitindo usar Run ou Debug sem gerar o JAR manualmente. Os programas inválidos devem encerrar com código 1; isso é o resultado esperado. O exemplo com erros exclusivamente semânticos deve encerrar com código 0 nesta VA.

## Inspeção

```bash
mise exec -- java -jar target/minirust.jar examples/valid/complete.mr --tokens --symbols
mise exec -- java -jar target/minirust.jar examples/valid/functions.mr --first --follow --table
mise exec -- java -jar target/minirust.jar examples/valid/expressions.mr --trace --derivation-tree
mise exec -- java -jar target/minirust.jar examples/invalid/syntax-error.mr --trace
```

| Opção | Exibe |
|---|---|
| `--tokens` | Tokens, lexemas e posições |
| `--symbols` | Identificadores e ocorrências |
| `--first` | Conjuntos FIRST |
| `--follow` | Conjuntos FOLLOW |
| `--table` | Células preenchidas da tabela LL(1) |
| `--trace` | Pilha, lookahead e ação a cada passo |
| `--derivation-tree` | Árvore de derivação (parcial em caso de recuperação) |
| `--help` | Ajuda |

A opção `--cst` permanece disponível como alias de `--derivation-tree`.

As opções podem ser combinadas. Por padrão, são exibidos apenas os resultados das análises e diagnósticos. Códigos de saída: 0 (aceito), 1 (erro léxico/sintático), 2 (uso ou falha de configuração/leitura). A extensão .mr é apenas uma convenção.

## Escopo

A primeira VA implementa lexer por expressões regulares, tabela preliminar de identificadores, parser preditivo tabular LL(1), árvore de derivação, diagnósticos e recuperação de erros. Não há AST, análise semântica, execução, interpretação ou geração de código. Programas sintaticamente válidos podem apresentar erros semânticos.

## Documentação

- [Gramática oficial](GRAMMAR.md)
- [Arquitetura](docs/architecture.md)
- [Análise léxica](docs/lexer.md)
- [Análise sintática](docs/parser.md)
- [Requisitos da avaliação](docs/assessment.md)
- [Instruções para agentes](AGENTS.md)
