import java.io.PrintWriter;
import java.util.Locale;

public class Experimentos {
    static final int[] RAIO_TABELA = {
        127, 98, 93, 74, 48, 84, 64, 55, 37, 20,
        59, 51, 35, 26, 18, 47, 39, 28, 18, 13,
        40, 38, 22, 15, 11, 38, 32, 18, 13, 9,
        30, 29, 15, 11, 30, 27, 15, 29, 23, 13
    };

    public static void main(String[] args) throws Exception {
        String pasta = args.length > 0 ? args[0] : "../instancias";
        long limite = args.length > 1 ? Long.parseLong(args[1]) * 1000L : 300_000L;
        String saida = args.length > 2 ? args[2] : "../resultados/resultados.csv";
        int primeira = args.length > 3 ? Integer.parseInt(args[3]) : 1;
        int ultima = args.length > 4 ? Integer.parseInt(args[4]) : 40;

        try (PrintWriter out = new PrintWriter(saida)) {
            out.println("instancia,n,m,k,raio_tabela,t_preparo_ms,raio_gz1,t_gz1_ms,raio_gzn,t_gzn_ms,raio_exato,otimo,limite_inferior,t_exato_ms,nos");
            for (int i = primeira; i <= ultima; i++) {
                long t0 = System.nanoTime();
                Instancia g = Instancia.ler(pasta + "/pmed" + i + ".txt");
                double preparo = (System.nanoTime() - t0) / 1e6;

                Gonzalez gz = new Gonzalez(g);
                int repeticoes = 200;
                Solucao a = null;
                long ta = System.nanoTime();
                for (int r = 0; r < repeticoes; r++) {
                    a = gz.executar(0);
                }
                double tGz1 = (System.nanoTime() - ta) / 1e6 / repeticoes;
                Solucao b = gz.executarTodosIniciais();
                Solucao e = new Exato(g).resolver(limite);

                String linha = String.format(Locale.ROOT, "%d,%d,%d,%d,%d,%.2f,%d,%.4f,%d,%.2f,%d,%d,%d,%.1f,%d",
                        i, g.n, g.m, g.k, RAIO_TABELA[i - 1], preparo, a.raio, tGz1, b.raio, b.tempoMs,
                        e.raio, e.otima ? 1 : 0, e.limiteInferior, e.tempoMs, e.nos);
                out.println(linha);
                out.flush();
                System.out.println(linha);
            }
        }
    }
}
