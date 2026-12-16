# Arquitetura

O projeto separa a análise léxica da sintática, conforme os materiais da disciplina.

```mermaid
flowchart TD
    A[Código-fonte] --> L[Lexer]
    L --> T[Tokens]
    L --> S[Tabela de identificadores]
    T --> P[Parser LL1]
    G[GRAMMAR.md] --> F[FIRST e FOLLOW]
    F --> M[Tabela sintática]
    M --> P
    P --> C[Árvore de derivação]
    L --> D[Diagnósticos]
    P --> D
```

| Pacote | Responsabilidade |
|---|---|
| lexer | Reconhecimento de lexemas, classificação e posição |
| symbols | Identificadores e suas ocorrências |
| grammar | Carregamento da BNF, FIRST, FOLLOW e tabela |
| parser | Reconhecimento tabular, árvore de derivação, trace e recuperação |
| diagnostics | Dados e formatação de erros |
| cli | Leitura de arquivo, opções, saída e composição |

O Compiler coordena as fases. Se houver erro léxico, a análise sintática não é iniciada. O Parser recebe a gramática e suas estruturas de análise por construtor; o algoritmo de reconhecimento não possui produções MiniRust codificadas diretamente.

O Main é o Composition Root e coordena a leitura do código-fonte, a montagem do compilador, a compilação e a apresentação dos resultados. CliOptions interpreta os argumentos da linha de comando; CliOutput apresenta as estruturas da gramática, os resultados e os diagnósticos. Essas classes pertencem ao pacote cli, sem dependência do núcleo do compilador em relação à CLI. Não há Spring ou outros frameworks de execução. Records representam dados; Lombok reduz construtores e getters. Estado de análise (pilha, tabela de identificadores, tokens e erros) é criado a cada execução.

A árvore de derivação mantém a estrutura gramatical, os terminais com seus tokens e as produções vazias. Em caso de erro, a árvore parcial tem nós marcados como recuperados. A AST e as regras semânticas ficam para uma avaliação posterior.
