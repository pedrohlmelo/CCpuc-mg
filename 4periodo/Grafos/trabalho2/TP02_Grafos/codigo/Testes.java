import java.util.Random;

public class Testes {
    public static void main(String[] args) {
        Random rnd = new Random(42);
        int casos = 0;
        int falhas = 0;
        for (int t = 0; t < 2000; t++) {
            int n = 2 + rnd.nextInt(13);
            int k = 1 + rnd.nextInt(Math.min(n, 5));
            Instancia g = aleatoria(rnd, n, k);
            int bruto = forcaBruta(g);
            Solucao e = new Exato(g).resolver(0);
            Solucao gz = new Gonzalez(g).executarTodosIniciais();
            boolean ok = e.otima && e.raio == bruto && e.centros.length <= k
                    && g.raio(e.centros, e.centros.length) == e.raio
                    && gz.raio >= bruto && gz.raio <= 2 * bruto;
            casos++;
            if (!ok) {
                falhas++;
                System.out.println("FALHA: n = " + n + ", k = " + k + ", bruto = " + bruto + ", exato = " + e.raio + ", gonzalez = " + gz.raio);
            }
        }
        System.out.println(casos + " casos aleatorios, " + falhas + " falhas");
    }

    static Instancia aleatoria(Random rnd, int n, int k) {
        int[][] c = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                c[i][j] = i == j ? 0 : Instancia.INFINITO;
            }
        }
        for (int v = 1; v < n; v++) {
            int u = rnd.nextInt(v);
            int w = 1 + rnd.nextInt(50);
            c[u][v] = w;
            c[v][u] = w;
        }
        int extras = rnd.nextInt(2 * n);
        for (int e = 0; e < extras; e++) {
            int u = rnd.nextInt(n);
            int v = rnd.nextInt(n);
            if (u != v) {
                int w = 1 + rnd.nextInt(50);
                c[u][v] = w;
                c[v][u] = w;
            }
        }
        Instancia.floydWarshall(c);
        return new Instancia("aleatoria", n, n - 1 + extras, k, c);
    }

    static int forcaBruta(Instancia g) {
        int n = g.n;
        int k = g.k;
        int[] comb = new int[k];
        for (int i = 0; i < k; i++) {
            comb[i] = i;
        }
        int melhor = Integer.MAX_VALUE;
        while (true) {
            int r = g.raio(comb, k);
            if (r < melhor) {
                melhor = r;
            }
            int i = k - 1;
            while (i >= 0 && comb[i] == n - k + i) {
                i--;
            }
            if (i < 0) {
                return melhor;
            }
            comb[i]++;
            for (int j = i + 1; j < k; j++) {
                comb[j] = comb[j - 1] + 1;
            }
        }
    }
}
