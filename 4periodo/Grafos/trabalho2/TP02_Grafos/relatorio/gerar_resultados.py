import csv
import sys
from pathlib import Path

aqui = Path(__file__).resolve().parent
entrada = Path(sys.argv[1]) if len(sys.argv) > 1 else aqui.parent / "resultados" / "resultados.csv"
saida = aqui / "resultados.tex"

linhas = list(csv.DictReader(open(entrada)))
corrigidos = {13: 36}
for l in linhas:
    for c in l:
        l[c] = float(l[c]) if "." in l[c] else int(l[c])
    l["otimo_ref"] = corrigidos.get(l["instancia"], l["raio_tabela"])


def num(x, casas=1):
    s = f"{x:,.{casas}f}"
    return s.replace(",", "X").replace(".", "{,}").replace("X", ".")


def tempo(ms):
    if ms < 1:
        return num(ms, 3)
    if ms < 100:
        return num(ms, 1)
    return num(ms, 0)


tex = []
tex.append(r"\setlength{\tabcolsep}{4.5pt}")
tex.append(r"\begin{longtable}{rrrr|rr|rr|rcr}")
tex.append(r"\caption{Raios obtidos (eficácia). Raio* é o raio ótimo da Tabela~1 do enunciado, exceto na instância 13 ($^\ddagger$), em que a tabela informa 35 e o ótimo é 36 (Seção~\ref{sec:divergencia}). "
           r"A razão é o raio obtido dividido por Raio*. "
           r"Na coluna ``Status'', \checkmark{} indica otimalidade provada e \textdagger{} indica que o limite de tempo foi atingido; "
           r"nesse caso é mostrado o intervalo $[\mathrm{LI}, \mathrm{LS}]$ provado.}\label{tab:raios}\\")
tex.append(r"\toprule")
cab = (r" & & & & \multicolumn{2}{c|}{Gonzalez (1 início)} & \multicolumn{2}{c|}{Gonzalez ($n$ inícios)} & \multicolumn{3}{c}{Exato} \\"
       "\n" r"Inst. & $|V|$ & $k$ & Raio* & raio & razão & raio & razão & raio & status & intervalo \\ \midrule")
tex.append(cab + r"\endfirsthead")
tex.append(r"\toprule " + cab + r"\endhead")
tex.append(r"\bottomrule\endfoot")
for l in linhas:
    status = r"\checkmark" if l["otimo"] else r"\textdagger"
    intervalo = "--" if l["otimo"] else f"[{l['limite_inferior']}, {l['raio_exato']}]"
    tex.append(
        f"{l['instancia']:02d} & {l['n']} & {l['k']} & {l['otimo_ref']}{'$^\\ddagger$' if l['otimo_ref'] != l['raio_tabela'] else ''} & "
        f"{l['raio_gz1']} & {num(l['raio_gz1'] / l['otimo_ref'], 2)} & "
        f"{l['raio_gzn']} & {num(l['raio_gzn'] / l['otimo_ref'], 2)} & "
        f"{l['raio_exato']} & {status} & {intervalo} \\\\"
    )
tex.append(r"\end{longtable}")
(aqui / "tabela_raios.tex").write_text("\n".join(tex) + "\n")
tex = []

tex.append(r"\begin{longtable}{rrrr|r|r|r|rr}")
tex.append(r"\caption{Tempos de execução em milissegundos (eficiência). ``Preparo'' é a leitura do arquivo e o Floyd-Warshall; "
           r"``Gz 1'' é a média de 200 execuções de Gonzalez a partir do vértice 1; ``Gz $n$'' executa Gonzalez a partir de cada vértice; "
           r"o tempo do exato inclui o cálculo dos limites iniciais. ``Nós'' é o número de nós visitados pela busca do exato.}\label{tab:tempos}\\")
tex.append(r"\toprule")
cab = r"Inst. & $|V|$ & $|E|$ & $k$ & Preparo & Gz 1 & Gz $n$ & Exato & Nós \\ \midrule"
tex.append(cab + r"\endfirsthead")
tex.append(r"\toprule " + cab + r"\endhead")
tex.append(r"\bottomrule\endfoot")
for l in linhas:
    marca = "" if l["otimo"] else r"\textdagger"
    tex.append(
        f"{l['instancia']:02d} & {l['n']} & {l['m']} & {l['k']} & {tempo(l['t_preparo_ms'])} & "
        f"{tempo(l['t_gz1_ms'])} & {tempo(l['t_gzn_ms'])} & {tempo(l['t_exato_ms'])}{marca} & {num(l['nos'], 0)} \\\\"
    )
tex.append(r"\end{longtable}")
(aqui / "tabela_tempos.tex").write_text("\n".join(tex) + "\n")
tex = []

resolvidas = [l for l in linhas if l["otimo"]]
corretas = [l for l in resolvidas if l["raio_exato"] == l["otimo_ref"]]
abertas = [l for l in linhas if not l["otimo"]]
r1 = [l["raio_gz1"] / l["otimo_ref"] for l in linhas]
rn = [l["raio_gzn"] / l["otimo_ref"] for l in linhas]
iguais_exato_abertas = [l for l in abertas if l["raio_exato"] == l["otimo_ref"]]


def macro(nome, valor):
    tex.append(f"\\newcommand{{\\{nome}}}{{{valor}}}")


macro("nResolvidas", len(resolvidas))
macro("nCorretas", len(corretas))
macro("nAbertas", len(abertas))
macro("nAbertasComOtimo", len(iguais_exato_abertas))
macro("razaoUmMedia", num(sum(r1) / len(r1), 2))
macro("razaoUmMax", num(max(r1), 2))
macro("razaoNMedia", num(sum(rn) / len(rn), 2))
macro("razaoNMax", num(max(rn), 2))
macro("razaoNMin", num(min(rn), 2))
macro("razaoUmMin", num(min(r1), 2))
macro("nGzUmOtimo", sum(1 for l in linhas if l["raio_gz1"] == l["otimo_ref"]))
gap = [l["raio_exato"] / l["otimo_ref"] for l in abertas]
macro("razaoAbertasMax", num(max(gap), 2) if gap else "1{,}00")
macro("tempoExatoMaxResolvida", tempo(max((l["t_exato_ms"] for l in resolvidas), default=0)))
macro("nResolvidasRapidas", sum(1 for l in resolvidas if l["t_exato_ms"] < 1000))
q = sum(1 for l in linhas if l["raio_gzn"] == l["otimo_ref"])
macro("nGznOtimoTexto", "nenhuma das 40 instâncias" if q == 0 else f"apenas {q} das 40 instâncias")
macro("listaAbertas", ", ".join(f"{l['instancia']:02d}" for l in abertas) if abertas else "nenhuma")
macro("maiorResolvida", max((l["n"] for l in resolvidas), default=0))
macro("tempoExatoTotal", num(sum(l["t_exato_ms"] for l in linhas) / 60000, 1))
macro("tempoGznMax", tempo(max(l["t_gzn_ms"] for l in linhas)))
macro("tempoGzUmMax", tempo(max(l["t_gz1_ms"] for l in linhas)))
macro("tempoPreparoMax", tempo(max(l["t_preparo_ms"] for l in linhas)))
tex.append("")


def coords(campo_x, campo_y, filtro=lambda l: True):
    return " ".join(f"({l[campo_x]},{max(l[campo_y], 1e-3)})" for l in linhas if filtro(l))


tex.append(r"\newcommand{\graficoTempos}{")
tex.append(r"\begin{tikzpicture}")
tex.append(r"\begin{semilogyaxis}[width=0.95\textwidth, height=8cm, xlabel={Instância}, ylabel={Tempo (ms)}, "
           r"xmin=0, xmax=41, xtick={1,5,10,15,20,25,30,35,40}, grid=major, legend style={at={(0.5,-0.15)}, anchor=north, legend columns=2}, legend cell align=left]")
tex.append(r"\addplot[only marks, mark=*, blue] coordinates {" + coords("instancia", "t_exato_ms", lambda l: l["otimo"]) + "};")
tex.append(r"\addlegendentry{Exato (ótimo provado)}")
if abertas:
    tex.append(r"\addplot[only marks, mark=x, red, thick, mark size=3pt] coordinates {" + coords("instancia", "t_exato_ms", lambda l: not l["otimo"]) + "};")
    tex.append(r"\addlegendentry{Exato (limite de tempo)}")
tex.append(r"\addplot[only marks, mark=square*, orange] coordinates {" + coords("instancia", "t_gzn_ms") + "};")
tex.append(r"\addlegendentry{Gonzalez ($n$ inícios)}")
tex.append(r"\addplot[only marks, mark=triangle*, green!50!black] coordinates {" + coords("instancia", "t_gz1_ms") + "};")
tex.append(r"\addlegendentry{Gonzalez (1 início)}")
tex.append(r"\end{semilogyaxis}")
tex.append(r"\end{tikzpicture}}")
tex.append("")

tex.append(r"\newcommand{\graficoRazao}{")
tex.append(r"\begin{tikzpicture}")
tex.append(r"\begin{axis}[width=0.95\textwidth, height=7cm, xlabel={Instância}, ylabel={Raio obtido / raio ótimo}, "
           r"xmin=0, xmax=41, ymin=0.9, ymax=2.1, xtick={1,5,10,15,20,25,30,35,40}, grid=major, legend pos=north west, legend cell align=left]")
tex.append(r"\addplot[dashed, gray, domain=0:41] {2};")
tex.append(r"\addlegendentry{Garantia teórica (2)}")
tex.append(r"\addplot[only marks, mark=triangle*, green!50!black] coordinates {" + " ".join(f"({l['instancia']},{l['raio_gz1'] / l['otimo_ref']:.4f})" for l in linhas) + "};")
tex.append(r"\addlegendentry{Gonzalez (1 início)}")
tex.append(r"\addplot[only marks, mark=square*, orange] coordinates {" + " ".join(f"({l['instancia']},{l['raio_gzn'] / l['otimo_ref']:.4f})" for l in linhas) + "};")
tex.append(r"\addlegendentry{Gonzalez ($n$ inícios)}")
tex.append(r"\addplot[only marks, mark=*, blue] coordinates {" + " ".join(f"({l['instancia']},{l['raio_exato'] / l['otimo_ref']:.4f})" for l in linhas) + "};")
tex.append(r"\addlegendentry{Exato}")
tex.append(r"\end{axis}")
tex.append(r"\end{tikzpicture}}")
tex.append("")

tex.append(r"\newcommand{\graficoGonzalezN}{")
tex.append(r"\begin{tikzpicture}")
tex.append(r"\begin{loglogaxis}[width=0.7\textwidth, height=6.5cm, xlabel={$n \cdot |V| \cdot k$}, ylabel={Tempo de Gonzalez ($n$ inícios) em ms}, grid=major]")
tex.append(r"\addplot[only marks, mark=square*, orange] coordinates {" + " ".join(f"({l['n'] * l['n'] * l['k']},{l['t_gzn_ms']})" for l in linhas) + "};")
tex.append(r"\end{loglogaxis}")
tex.append(r"\end{tikzpicture}}")

saida.write_text("\n".join(tex) + "\n")
print(f"{saida} gerado: {len(resolvidas)} resolvidas ({len(corretas)} iguais à tabela), {len(abertas)} no limite")
