package matrix;

public class MatrizConfusion {
    private final int[][] m;
    private final String[] etiquetas;
    private int total;

    public MatrizConfusion(String[] etiquetas) {
        this.etiquetas = etiquetas.clone();
        this.m = new int[etiquetas.length][etiquetas.length];
    }

    public void agregar(int real, int predicho) {
        m[real][predicho]++;
        total++;
    }

    public int get(int real, int predicho) {
        return m[real][predicho];
    }

    public int total() {
        return total;
    }

    public double accuracy() {
        if (total == 0) {
            return 0.0;
        }
        int aciertos = 0;
        for (int i = 0; i < m.length; i++) {
            aciertos += m[i][i];
        }
        return (double) aciertos / total;
    }

    public double recall(int clase) {
        int fila = 0;
        for (int j = 0; j < m.length; j++) {
            fila += m[clase][j];
        }
        return fila == 0 ? 0.0 : (double) m[clase][clase] / fila;
    }

    public double precision(int clase) {
        int col = 0;
        for (int i = 0; i < m.length; i++) {
            col += m[i][clase];
        }
        return col == 0 ? 0.0 : (double) m[clase][clase] / col;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-12s", "real\\pred"));
        for (String e : etiquetas) {
            sb.append(String.format("%10s", e));
        }
        sb.append("\n");
        for (int i = 0; i < m.length; i++) {
            sb.append(String.format("%-12s", etiquetas[i]));
            for (int j = 0; j < m.length; j++) {
                sb.append(String.format("%10d", m[i][j]));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}