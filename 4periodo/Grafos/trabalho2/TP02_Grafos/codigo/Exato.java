import java.util.Arrays;

public class Exato {
    private static final int SUCESSO = 0;
    private static final int FALHA = 1;
    private static final int RAMIFICA = 2;

    private final Instancia g;
    private final int n;
    private final int k;

    private int[][] viz;
    private final int[] cobertura;
    private int cobertos;
    private final int[] proibido;

    private final int[] fVertice;
    private final int[][] fCand;
    private final int[] fIdx;
    private final int[] fCentro;
    private int topo;

    private final int[] marca;
    private int carimbo;
    private int[] ordemVertices;
    private final int[] ganho;
    private final Integer[] ordem;

    private long nos;
    private long prazo;
    private boolean esgotou;

    public Exato(Instancia g) {
        this.g = g;
        this.n = g.n;
        this.k = g.k;
        cobertura = new int[n];
        proibido = new int[n];
        fVertice = new int[k + 1];
        fCand = new int[k + 1][];
        fIdx = new int[k + 1];
        fCentro = new int[k + 1];
        marca = new int[n];
        ganho = new int[n];
        ordem = new Integer[n];
    }

    public Solucao resolver(long limiteMs) {
        long t0 = System.nanoTime();
        prazo = limiteMs <= 0 ? Long.MAX_VALUE : t0 + limiteMs * 1_000_000L;
        nos = 0;
        esgotou = false;

        Gonzalez gz = new Gonzalez(g);
        Solucao inicial = gz.executarTodosIniciais();
        int[] melhor = inicial.centros;
        int[] valores = valoresDistintos();
        int lo = indice(valores, gz.limiteInferior());
        int hi = indice(valores, inicial.raio);

        while (lo < hi) {
            int meio = (lo + hi) / 2;
            int[] c = decidir(valores[meio]);
            if (esgotou) {
                break;
            }
            if (c != null) {
                melhor = c;
                hi = indice(valores, g.raio(c, c.length));
            } else {
                lo = meio + 1;
            }
        }
        double ms = (System.nanoTime() - t0) / 1e6;
        int raio = g.raio(melhor, melhor.length);
        return new Solucao(melhor, raio, !esgotou, valores[lo], nos, ms);
    }

    private int[] valoresDistintos() {
        int[] todos = new int[n * (n - 1) / 2 + 1];
        int t = 0;
        todos[t++] = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                todos[t++] = g.d[i][j];
            }
        }
        Arrays.sort(todos, 0, t);
        int u = 0;
        for (int i = 0; i < t; i++) {
            if (u == 0 || todos[i] != todos[u - 1]) {
                todos[u++] = todos[i];
            }
        }
        return Arrays.copyOf(todos, u);
    }

    private static int indice(int[] valores, int x) {
        int i = Arrays.binarySearch(valores, x);
        if (i < 0) {
            i = -i - 1;
        }
        return Math.min(i, valores.length - 1);
    }

    public int[] decidir(int r) {
        montarVizinhancas(r);
        Arrays.fill(cobertura, 0);
        Arrays.fill(proibido, 0);
        Arrays.fill(marca, 0);
        carimbo = 0;
        eliminarDominados();
        cobertos = 0;
        topo = 0;
        while (true) {
            nos++;
            if ((nos & 1023) == 0 && System.nanoTime() > prazo) {
                esgotou = true;
                return null;
            }
            int estado = avaliar(r);
            if (estado == SUCESSO) {
                return Arrays.copyOf(fCentro, topo);
            }
            if (!avancar()) {
                return null;
            }
        }
    }

    private void montarVizinhancas(int r) {
        viz = new int[n][];
        int[] tmp = new int[n];
        for (int u = 0; u < n; u++) {
            int t = 0;
            int[] du = g.d[u];
            for (int v = 0; v < n; v++) {
                if (du[v] <= r) {
                    tmp[t++] = v;
                }
            }
            viz[u] = Arrays.copyOf(tmp, t);
        }
        Integer[] ord = new Integer[n];
        for (int u = 0; u < n; u++) {
            ord[u] = u;
        }
        Arrays.sort(ord, (a, b) -> viz[a].length - viz[b].length);
        ordemVertices = new int[n];
        for (int i = 0; i < n; i++) {
            ordemVertices[i] = ord[i];
        }
    }

    private void eliminarDominados() {
        int palavras = (n + 63) / 64;
        long[][] conj = new long[n][palavras];
        for (int c = 0; c < n; c++) {
            for (int v : viz[c]) {
                conj[c][v >> 6] |= 1L << (v & 63);
            }
        }
        for (int c = 0; c < n; c++) {
            for (int v : viz[c]) {
                if (v == c || viz[v].length < viz[c].length) {
                    continue;
                }
                if (proibido[v] > 0) {
                    continue;
                }
                if (viz[v].length == viz[c].length && v > c) {
                    continue;
                }
                long[] a = conj[c];
                long[] b = conj[v];
                boolean contido = true;
                for (int w = 0; w < palavras; w++) {
                    if ((a[w] & ~b[w]) != 0) {
                        contido = false;
                        break;
                    }
                }
                if (contido) {
                    proibido[c] = 1;
                    break;
                }
            }
        }
    }

    private int avaliar(int r) {
        if (cobertos == n) {
            return SUCESSO;
        }
        if (topo == k) {
            return FALHA;
        }
        int escolhido = -1;
        int menor = Integer.MAX_VALUE;
        for (int u = 0; u < n; u++) {
            if (cobertura[u] > 0) {
                continue;
            }
            int livres = 0;
            for (int c : viz[u]) {
                if (proibido[c] == 0) {
                    livres++;
                }
            }
            if (livres < menor) {
                menor = livres;
                escolhido = u;
                if (livres == 0) {
                    return FALHA;
                }
            }
        }
        if (empacotamento(k - topo) > k - topo) {
            return FALHA;
        }
        int[] cand = new int[menor];
        int t = 0;
        for (int c : viz[escolhido]) {
            if (proibido[c] == 0) {
                int ganhoC = 0;
                for (int v : viz[c]) {
                    if (cobertura[v] == 0) {
                        ganhoC++;
                    }
                }
                ganho[c] = ganhoC;
                ordem[t] = c;
                t++;
            }
        }
        Arrays.sort(ordem, 0, t, (a, b) -> ganho[b] - ganho[a]);
        for (int i = 0; i < t; i++) {
            cand[i] = ordem[i];
        }
        fVertice[topo] = escolhido;
        fCand[topo] = cand;
        fIdx[topo] = 0;
        fCentro[topo] = -1;
        topo++;
        return RAMIFICA;
    }

    private int empacotamento(int restante) {
        carimbo++;
        int tam = 0;
        for (int v : ordemVertices) {
            if (cobertura[v] > 0) {
                continue;
            }
            boolean livre = true;
            for (int c : viz[v]) {
                if (proibido[c] == 0 && marca[c] == carimbo) {
                    livre = false;
                    break;
                }
            }
            if (livre) {
                for (int c : viz[v]) {
                    marca[c] = carimbo;
                }
                tam++;
                if (tam > restante) {
                    return tam;
                }
            }
        }
        return tam;
    }

    private boolean avancar() {
        while (topo > 0) {
            int f = topo - 1;
            if (fCentro[f] != -1) {
                remover(fCentro[f]);
                proibido[fCentro[f]]++;
                fCentro[f] = -1;
            }
            if (fIdx[f] < fCand[f].length) {
                int c = fCand[f][fIdx[f]++];
                adicionar(c);
                fCentro[f] = c;
                return true;
            }
            for (int i = 0; i < fIdx[f]; i++) {
                proibido[fCand[f][i]]--;
            }
            fCand[f] = null;
            topo--;
        }
        return false;
    }

    private void adicionar(int c) {
        for (int v : viz[c]) {
            if (cobertura[v]++ == 0) {
                cobertos++;
            }
        }
    }

    private void remover(int c) {
        for (int v : viz[c]) {
            if (--cobertura[v] == 0) {
                cobertos--;
            }
        }
    }

    public long nos() {
        return nos;
    }
}
