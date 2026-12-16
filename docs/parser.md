# Análise sintática — LL(1)

O parser utiliza uma pilha explícita e um token de lookahead. A gramática é lida de GRAMMAR.md, incluindo alternativas em linhas subsequentes. O primeiro não terminal é o símbolo inicial; ε é armazenado como lado direito vazio. O marcador de fim de entrada é $.

## FIRST

FIRST(X) reúne os terminais que podem iniciar uma derivação de X, incluindo ε se X for anulável. Para uma sequência, os conjuntos FIRST são unidos da esquerda para a direita, excluindo ε, até encontrar um símbolo não anulável; se todos forem anuláveis, inclui-se ε. As produções são processadas até um ponto fixo.

## FOLLOW

FOLLOW(A) reúne os terminais que podem ocorrer imediatamente após A. FOLLOW do símbolo inicial contém $. Para cada produção A → α B β, acrescenta-se FIRST(β) sem ε a FOLLOW(B). Se β for anulável, também se acrescenta FOLLOW(A). Repete-se até não haver alterações.

## Tabela sintática

Para cada A → α, registra-se a produção em M[A, a] para cada terminal a de FIRST(α). Se ε pertencer a FIRST(α), registram-se também as células correspondentes a FOLLOW(A). Duas produções distintas na mesma célula caracterizam um conflito LL(1), reportado na construção da tabela.

Exemplos de consulta no MiniRust:

- M[<tipo>, i32] = <tipo> ::= i32
- M[<parametros_opt>, )] = <parametros_opt> ::= ε
- M[<tipo>, fn] não tem produção e corresponde a erro.

Os conjuntos e a tabela reais podem ser exibidos com --first, --follow e --table. Não são armazenados manualmente.

## Reconhecimento

1. Inicializa a pilha com $ e o símbolo inicial no topo.
2. Se topo e lookahead são terminais iguais, desempilha e avança na entrada.
3. Se o topo é não terminal, consulta M[topo, lookahead].
4. Quando há produção, substitui o topo pelos símbolos da produção em ordem inversa.
5. Quando não há correspondência, registra diagnóstico e tenta recuperar.
6. Ao encontrar $ no topo e na entrada, conclui. Só aceita se não houve erros.

Cada expansão gera filhos na árvore de derivação em ordem gramatical, inclusive ε. Cada terminal consumido recebe seu token. O trace opcional guarda o estado da pilha antes de cada ação.

## Recuperação em modo pânico

Células vazias e terminais incompatíveis geram diagnóstico com token encontrado, conjunto esperado e posição. O parser procura um ponto de sincronização baseado em FOLLOW, nos símbolos restantes na pilha e em EOF. Descarta tokens ou desempilha símbolos até retomar o reconhecimento; não modifica o código-fonte e nunca aceita uma entrada recuperada como válida.

A recuperação é heurística: pode gerar diagnósticos adicionais e a árvore de derivação resultante é parcial. Diagnósticos em cascata no mesmo token são agrupados, priorizando símbolos obrigatórios quando a recuperação atravessa produções opcionais. A análise semântica não é realizada.
