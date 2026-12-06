public class Gonzalez {
    private final Instancia g;
    private final int[] dist;

    public Gonzalez(Instancia g) {
        this.g = g;
        this.dist = new int[g.n];
    }

    public int[] resolver(int inicial, int k) {
        int n = g.n;
        int[] centros = new int[k];
        centros[0] = inicial;
        int[] d0 = g.d[inicial];
        for (int v = 0; v < n; v++) {
            dist[v] = d0[v];
        }
        for (int i = 1; i < k; i++) {
            int longe = 0;
            for (int v = 1; v < n; v++) {
                if (dist[v] > dist[longe]) {
                    longe = v;
                }
            }
            centros[i] = longe;
            int[] dl = g.d[longe];
            for (int v = 0; v < n; v++) {
                if (dl[v] < dist[v]) {
                    dist[v] = dl[v];
                }
            }
        }
        return centros;
    }

    public int raioAtual() {
        int r = 0;
        for (int v = 0; v < g.n; v++) {
            if (dist[v] > r) {
                r = dist[v];
            }
        }
        return r;
    }

    public Solucao executar(int inicial) {
        long t0 = System.nanoTime();
        int[] centros = resolver(inicial, g.k);
        int raio = raioAtual();
        double ms = (System.nanoTime() - t0) / 1e6;
        return new Solucao(centros, raio, false, 0, g.k, ms);
    }

    public Solucao executarTodosIniciais() {
        long t0 = System.nanoTime();
        int melhorRaio = Integer.MAX_VALUE;
        int[] melhor = null;
        for (int s = 0; s < g.n; s++) {
            int[] c = resolver(s, g.k);
            int r = raioAtual();
            if (r < melhorRaio) {
                melhorRaio = r;
                melhor = c;
            }
        }
        double ms = (System.nanoTime() - t0) / 1e6;
        return new Solucao(melhor, melhorRaio, false, 0, (long) g.n * g.k, ms);
    }

    public int limiteInferior() {
        if (g.k >= g.n) {
            return 0;
        }
        resolver(0, g.k);
        int longe = 0;
        for (int v = 1; v < g.n; v++) {
            if (dist[v] > dist[longe]) {
                longe = v;
            }
        }
        return (dist[longe] + 1) / 2;
    }
}
