# [análise de algoritmos] trabalho 2

Análise experimental de três algoritmos de ordenação em Java:
**Quick Sort recursivo**, **Quick Sort iterativo** e **Merge Sort**.

## Algoritmos

| Algoritmo | Classe | Detalhes |
|---|---|---|
| Quick Sort recursivo | `ordenacao/impl/QuickSortRecursivo` | pivô = elemento central, partição de Hoare |
| Quick Sort iterativo | `ordenacao/impl/QuickSortIterativo` | mesma partição, pilha explícita de intervalos (`int[]`) |
| Merge Sort | `ordenacao/impl/MergeSort` | top-down, aloca vetores auxiliares a cada divisão |

## Entradas

Geradas de forma determinística (`entrada/ConjuntosDados`, seed 42), para que todos os
algoritmos recebam exatamente os mesmos valores. Cada execução ordena uma cópia nova do vetor.

- Tamanhos: N = 10, 100, 1.000, 10.000 e 100.000
- Cenários: `aleatorio`, `ordenado`, `invertido` e `quaseOrdenado` (5% de N em trocas aleatórias de posições)

## Metodologia estatística

1. **Aquecimento da JVM:** cada algoritmo ordena 300 vezes um vetor aleatório de 10.000 elementos
   antes das medições, e cada configuração tem mais 20 execuções de aquecimento não medidas.
2. **Amostragem inicial (piloto):** 10 execuções por algoritmo × cenário × N.
3. **Tamanho da amostra:** a partir do piloto, n = (t · s / (e · x̄))², com e = 5% de erro relativo,
   95% de confiança e t de Student com n₀ − 1 graus de liberdade.
4. **Fase final:** n execuções (mínimo 10, máximo 5.000). Se o erro obtido ainda passar de 5%
   (o piloto pode subestimar a variância por causa de pausas do GC), o *n* é recalculado com a amostra
   acumulada e as execuções são complementadas até atingir 5% ou o limite.
5. **Intervalo de confiança de 95%** da média: x̄ ± t · s / √n.
6. **Comparação dos ICs** dois a dois: se não se sobrepõem, há diferença significativa.
7. **ANOVA + Tukey** (desafio extra): para os pares com ICs sobrepostos.

O tempo é medido com `System.nanoTime()` e cada resultado é conferido (vetor ordenado e com os mesmos elementos).

**Medição em lote.** No Windows, `System.nanoTime()` avança de 100 em 100 ns, e ordenar 10 elementos
leva menos que isso. Por isso cada execução medida cronometra um lote de *k* ordenações de cópias
idênticas da entrada (copiadas antes de iniciar o cronômetro) e registra o tempo médio por ordenação.
O *k* é calibrado por configuração, dobrando até o lote levar pelo menos 100 µs (1000× a resolução).
Para N ≥ 10.000, *k* = 1.

## Como executar

Requisitos: JDK 17+ e Maven. Para a análise: Python 3 com `pandas`, `scipy` e `matplotlib`.

```bash
# 1. compilar e rodar os experimentos (grava os CSVs em resultados/)
mvn -q compile
java -cp target/classes br.com.windisch.App resultados

# 2. ANOVA + Tukey, tabelas LaTeX e gráfico
pip install pandas scipy matplotlib
python analise/analise_estatistica.py resultados
```

Testes: `mvn test`.

## Arquivos de resultados (`resultados/`)

| Arquivo | Conteúdo |
|---|---|
| `execucoes.csv` | uma linha por execução medida (`fase` = piloto/final): *k* do lote, tempo total do lote em ns e tempo médio por ordenação em ns e ms |
| `resumo.csv` | por algoritmo/cenário/N: *k* do lote, estatísticas do piloto, n necessário, n final, mín., máx., mediana, média, desvio, IC 95% e erro relativo obtido |
| `comparacao_ic.csv` | comparação dois a dois dos ICs (sobreposição e conclusão) |
| `anova_tukey.csv` | ANOVA (F, p) e Tukey (p) por cenário/N e par de algoritmos |
| `tabela_ic.tex`, `tabela_n.tex` | tabelas prontas para o relatório (média ± IC em µs; n necessário/executado) |
| `tempo_por_n.png` | tempo médio × N por cenário (escala log-log) |

Os CSVs usam vírgula como separador e ponto como separador decimal.
