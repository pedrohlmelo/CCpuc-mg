import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class Instancia {
    public static final int INFINITO = Integer.MAX_VALUE / 4;

    public final String nome;
    public final int n;
    public final int m;
    public final int k;
    public final int[][] d;

    public Instancia(String nome, int n, int m, int k, int[][] d) {
        this.nome = nome;
        this.n = n;
        this.m = m;
        this.k = k;
        this.d = d;
    }

    public static Instancia ler(String caminho) throws IOException {
        try (Scanner in = new Scanner(new File(caminho))) {
            int n = in.nextInt();
            int m = in.nextInt();
            int k = in.nextInt();
            int[][] c = new int[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    c[i][j] = i == j ? 0 : INFINITO;
                }
            }
            for (int e = 0; e < m; e++) {
                int i = in.nextInt() - 1;
                int j = in.nextInt() - 1;
                int custo = in.nextInt();
                if (i != j) {
                    c[i][j] = custo;
                    c[j][i] = custo;
                }
            }
            floydWarshall(c);
            String nome = caminho.substring(caminho.lastIndexOf('/') + 1).replace(".txt", "");
            return new Instancia(nome, n, m, k, c);
        }
    }

    public static void floydWarshall(int[][] c) {
        int n = c.length;
        for (int x = 0; x < n; x++) {
            int[] cx = c[x];
            for (int i = 0; i < n; i++) {
                int cix = c[i][x];
                if (cix == INFINITO) {
                    continue;
                }
                int[] ci = c[i];
                for (int j = 0; j < n; j++) {
                    int s = cix + cx[j];
                    if (s < ci[j]) {
                        ci[j] = s;
                    }
                }
            }
        }
    }

    public int raio(int[] centros, int p) {
        int raio = 0;
        for (int v = 0; v < n; v++) {
            int melhor = INFINITO;
            for (int i = 0; i < p; i++) {
                int dv = d[v][centros[i]];
                if (dv < melhor) {
                    melhor = dv;
                }
            }
            if (melhor > raio) {
                raio = melhor;
            }
        }
        return raio;
    }

    public boolean conexo() {
        for (int v = 0; v < n; v++) {
            if (d[0][v] >= INFINITO) {
                return false;
            }
        }
        return true;
    }
}
