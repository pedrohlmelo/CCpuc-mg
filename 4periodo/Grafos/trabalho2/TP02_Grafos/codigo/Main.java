public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("uso: java Main <arquivo pmed> [limite do exato em segundos]");
            return;
        }
        long limite = args.length > 1 ? Long.parseLong(args[1]) * 1000L : 0;
        Instancia g = Instancia.ler(args[0]);
        System.out.println(g.nome + ": |V| = " + g.n + ", |E| = " + g.m + ", k = " + g.k);

        Gonzalez gz = new Gonzalez(g);
        Solucao a = gz.executar(0);
        System.out.println("Gonzalez (inicio no vertice 1): raio = " + a.raio + " em " + String.format("%.3f", a.tempoMs) + " ms");
        System.out.println("  centros: " + a.centrosTexto());
        Solucao b = gz.executarTodosIniciais();
        System.out.println("Gonzalez (melhor de " + g.n + " inicios): raio = " + b.raio + " em " + String.format("%.3f", b.tempoMs) + " ms");
        System.out.println("  centros: " + b.centrosTexto());

        Solucao e = new Exato(g).resolver(limite);
        String situacao = e.otima ? "otimo" : "limite de tempo atingido, otimo entre " + e.limiteInferior + " e " + e.raio;
        System.out.println("Exato: raio = " + e.raio + " (" + situacao + ") em " + String.format("%.1f", e.tempoMs) + " ms, " + e.nos + " nos");
        System.out.println("  centros: " + e.centrosTexto());
    }
}
