# Trabalho Prático 02 – Teoria dos Grafos e Computabilidade

Problema dos k-centros: método exato (busca binária + branch-and-bound não recursivo) e método aproximado (Gonzalez, 2-aproximação), testados nas 40 instâncias pmed da OR-Library.

Grupo: Bernardo Barbosa Heronville, Luiz Felipe Volpi, Pedro Henrique Lopes de Melo.

| Pasta | Conteúdo |
|---|---|
| `codigo/` | Fontes Java: `Instancia` (leitura + Floyd-Warshall), `Gonzalez`, `Exato`, `Solucao`, `Main`, `Experimentos`, `Testes` |
| `instancias/` | `pmed1.txt` … `pmed40.txt`, como baixados da OR-Library |
| `resultados/` | `resultados.csv` (todas as medições), `testes.txt` (saída de `Testes`) e `verificacao_pli.txt` |
| `validacao/` | `verifica_pli.py`: verificação independente dos raios ótimos por programação linear inteira (SciPy/HiGHS) |
| `relatorio/` | `relatorio.tex` e demais fontes TeX, `gerar_resultados.py` e `relatorio.pdf` |

```
cd codigo
javac *.java
java Testes
java Main ../instancias/pmed1.txt 60
java Experimentos ../instancias 300 ../resultados/resultados.csv

cd ../relatorio
python3 gerar_resultados.py
tectonic relatorio.tex        # ou pdflatex relatorio.tex (duas vezes)
```

O segundo argumento de `Main` e de `Experimentos` é o limite de tempo do método exato, em segundos.
