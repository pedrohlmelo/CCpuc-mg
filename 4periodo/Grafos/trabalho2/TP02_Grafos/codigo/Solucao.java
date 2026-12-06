public class Solucao {
    public final int[] centros;
    public final int raio;
    public final boolean otima;
    public final int limiteInferior;
    public final long nos;
    public final double tempoMs;

    public Solucao(int[] centros, int raio, boolean otima, int limiteInferior, long nos, double tempoMs) {
        this.centros = centros;
        this.raio = raio;
        this.otima = otima;
        this.limiteInferior = limiteInferior;
        this.nos = nos;
        this.tempoMs = tempoMs;
    }

    public String centrosTexto() {
        int[] c = centros.clone();
        java.util.Arrays.sort(c);
        String s = "";
        for (int i = 0; i < c.length; i++) {
            s += (i == 0 ? "" : " ") + (c[i] + 1);
        }
        return s;
    }
}
