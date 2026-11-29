"""
Análise estatística dos experimentos a partir dos CSVs gerados pela aplicação Java.

Lê resultados/execucoes.csv e resultados/resumo.csv e gera em resultados/:
  - anova_tukey.csv     ANOVA de um fator + teste de Tukey (Tukey-Kramer) por cenário/tamanho
  - tabela_ic.tex       tabela LaTeX (booktabs) com média e IC 95% da fase final, em microssegundos
  - tabela_n.tex        tabela LaTeX com n necessário calculado no piloto e n final executado
  - tempo_por_n.png     gráfico tempo médio x N por cenário (escala log), com barras de IC

Uso:  python analise/analise_estatistica.py [diretorio-resultados]
Requisitos: pandas, scipy (>= 1.8), matplotlib
"""

import sys
from pathlib import Path

import pandas as pd
from scipy import stats

DIRETORIO = Path(sys.argv[1] if len(sys.argv) > 1 else "resultados")
ALFA = 0.05

CENARIOS = {
    "aleatorio": "Aleatório",
    "ordenado": "Ordenado",
    "invertido": "Invertido",
    "quaseOrdenado": "Quase ordenado",
}
ALGORITMOS = ["Quick sort recursivo", "Quick sort iterativo", "Merge sort"]
SIGLAS = {"Quick sort recursivo": "QS rec.", "Quick sort iterativo": "QS it.", "Merge sort": "MS"}


def numero_br(valor, casas=4):
    """Formata com vírgula decimal para o LaTeX em português."""
    return f"{valor:.{casas}f}".replace(".", "{,}")


def casas_para(valor):
    """Casas decimais conforme a magnitude, para não exibir 0,0000 em entradas pequenas."""
    if valor < 1:
        return 3
    if valor < 100:
        return 2
    return 1


def inteiro_br(valor):
    return f"{int(valor):,}".replace(",", ".")


def anova_tukey(execucoes):
    linhas = []
    finais = execucoes[execucoes["fase"] == "final"]
    for (cenario, tamanho), grupo in finais.groupby(["cenario", "tamanho"], sort=False):
        amostras = [grupo.loc[grupo["algoritmo"] == a, "tempo_ms"].to_numpy() for a in ALGORITMOS]
        anova = stats.f_oneway(*amostras)
        tukey = stats.tukey_hsd(*amostras)
        for i in range(len(ALGORITMOS)):
            for j in range(i + 1, len(ALGORITMOS)):
                p = float(tukey.pvalue[i, j])
                diferenca = float(amostras[i].mean() - amostras[j].mean())
                if p < ALFA:
                    conclusao = (ALGORITMOS[i] if diferenca < 0 else ALGORITMOS[j]) + " mais rapido"
                else:
                    conclusao = "sem diferenca significativa"
                linhas.append({
                    "cenario": cenario,
                    "tamanho": tamanho,
                    "anova_F": anova.statistic,
                    "anova_p": anova.pvalue,
                    "algoritmo_a": ALGORITMOS[i],
                    "algoritmo_b": ALGORITMOS[j],
                    "diferenca_media_ms": diferenca,
                    "tukey_p": p,
                    "conclusao": conclusao,
                })
    return pd.DataFrame(linhas)


def tabela_ic(resumo):
    linhas = [
        r"\begin{table}[ht]",
        r"\centering",
        r"\caption{Tempo médio de execução e intervalo de confiança de 95\% (em $\mu$s)}",
        r"\label{tab:media_ic}",
        r"\small",
        r"\begin{tabular}{llrrr}",
        r"\toprule",
        r"Cenário & $N$ & QS (recursivo) & QS (iterativo) & MS \\",
        r"\midrule",
    ]
    for chave, nome in CENARIOS.items():
        bloco = resumo[resumo["cenario"] == chave]
        for k, tamanho in enumerate(sorted(bloco["tamanho"].unique())):
            celulas = []
            for algoritmo in ALGORITMOS:
                r = bloco[(bloco["tamanho"] == tamanho) & (bloco["algoritmo"] == algoritmo)].iloc[0]
                media_us = r["media_ms"] * 1000
                semi_us = (r["ic95_superior_ms"] - r["ic95_inferior_ms"]) / 2 * 1000
                casas = casas_para(media_us)
                celulas.append(f"${numero_br(media_us, casas)} \\pm {numero_br(semi_us, casas)}$")
            rotulo = nome if k == 0 else ""
            linhas.append(f"{rotulo} & {inteiro_br(tamanho)} & " + " & ".join(celulas) + r" \\")
        linhas.append(r"\midrule")
    linhas[-1] = r"\bottomrule"
    linhas += [r"\end{tabular}", r"\end{table}"]
    return "\n".join(linhas) + "\n"


def tabela_n(resumo):
    linhas = [
        r"\begin{table}[ht]",
        r"\centering",
        r"\caption{Execuções necessárias (piloto, erro de 5\% e 95\% de confiança) e executadas}",
        r"\label{tab:tamanho_amostra}",
        r"\small",
        r"\begin{tabular}{llrrrrrr}",
        r"\toprule",
        r" & & \multicolumn{2}{c}{QS (recursivo)} & \multicolumn{2}{c}{QS (iterativo)} & \multicolumn{2}{c}{MS} \\",
        r"\cmidrule(lr){3-4}\cmidrule(lr){5-6}\cmidrule(lr){7-8}",
        r"Cenário & $N$ & $n_{nec}$ & $n$ & $n_{nec}$ & $n$ & $n_{nec}$ & $n$ \\",
        r"\midrule",
    ]
    for chave, nome in CENARIOS.items():
        bloco = resumo[resumo["cenario"] == chave]
        for k, tamanho in enumerate(sorted(bloco["tamanho"].unique())):
            celulas = []
            for algoritmo in ALGORITMOS:
                r = bloco[(bloco["tamanho"] == tamanho) & (bloco["algoritmo"] == algoritmo)].iloc[0]
                marca = "$^*$" if str(r["limite_atingido"]).lower() == "true" else ""
                celulas += [inteiro_br(r["n_necessario"]), inteiro_br(r["n_final"]) + marca]
            rotulo = nome if k == 0 else ""
            linhas.append(f"{rotulo} & {inteiro_br(tamanho)} & " + " & ".join(celulas) + r" \\")
        linhas.append(r"\midrule")
    linhas[-1] = r"\bottomrule"
    linhas += [
        r"\end{tabular}",
        r"\\[2pt] {\footnotesize $^*$ limite de execuções atingido antes do erro de 5\%.}",
        r"\end{table}",
    ]
    return "\n".join(linhas) + "\n"


def grafico(resumo, arquivo):
    try:
        import matplotlib
        matplotlib.use("Agg")
        import matplotlib.pyplot as plt
    except ImportError:
        print("matplotlib não instalado; gráfico não gerado")
        return

    figura, eixos = plt.subplots(2, 2, figsize=(10, 7), sharex=True)
    for eixo, (chave, nome) in zip(eixos.flat, CENARIOS.items()):
        bloco = resumo[resumo["cenario"] == chave]
        for algoritmo in ALGORITMOS:
            dados = bloco[bloco["algoritmo"] == algoritmo].sort_values("tamanho")
            erro = (dados["ic95_superior_ms"] - dados["ic95_inferior_ms"]) / 2
            eixo.errorbar(dados["tamanho"], dados["media_ms"], yerr=erro, marker="o",
                          capsize=3, label=SIGLAS[algoritmo])
        eixo.set_xscale("log")
        eixo.set_yscale("log")
        eixo.set_title(nome)
        eixo.grid(True, which="both", alpha=0.3)
    for eixo in eixos[1]:
        eixo.set_xlabel("N (elementos)")
    for eixo in eixos[:, 0]:
        eixo.set_ylabel("Tempo médio (ms)")
    eixos[0, 0].legend()
    figura.tight_layout()
    figura.savefig(arquivo, dpi=200)
    print(f"gráfico salvo em {arquivo}")


def main():
    execucoes = pd.read_csv(DIRETORIO / "execucoes.csv")
    resumo = pd.read_csv(DIRETORIO / "resumo.csv")

    resultado = anova_tukey(execucoes)
    resultado.to_csv(DIRETORIO / "anova_tukey.csv", index=False)

    comparacao = pd.read_csv(DIRETORIO / "comparacao_ic.csv")
    inconclusivos = comparacao[comparacao["sobrepoem"].astype(str).str.lower() == "true"]
    print(f"Pares com ICs sobrepostos: {len(inconclusivos)}")
    for _, par in inconclusivos.iterrows():
        linha = resultado[(resultado["cenario"] == par["cenario"])
                          & (resultado["tamanho"] == par["tamanho"])
                          & (resultado["algoritmo_a"] == par["algoritmo_a"])
                          & (resultado["algoritmo_b"] == par["algoritmo_b"])].iloc[0]
        print(f"  {par['cenario']:<14} N={par['tamanho']:<7} {par['algoritmo_a']} x {par['algoritmo_b']}: "
              f"Tukey p={linha['tukey_p']:.4f} -> {linha['conclusao']}")

    (DIRETORIO / "tabela_ic.tex").write_text(tabela_ic(resumo), encoding="utf-8")
    (DIRETORIO / "tabela_n.tex").write_text(tabela_n(resumo), encoding="utf-8")
    grafico(resumo, DIRETORIO / "tempo_por_n.png")
    print(f"arquivos gerados em {DIRETORIO.resolve()}")


if __name__ == "__main__":
    main()
