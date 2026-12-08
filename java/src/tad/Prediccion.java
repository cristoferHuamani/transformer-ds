package tad;

public final class Prediccion {
    private final int id;
    private final int real;
    private final int predicho;
    private final double score;

    public Prediccion(int id, int real, int predicho, double score) {
        this.id = id;
        this.real = real;
        this.predicho = predicho;
        this.score = score;
    }

    public int getId() { return id; }
    public int getReal() { return real; }
    public int getPredicho() { return predicho; }
    public double getScore() { return score; }

    @Override
    public String toString() {
        return "Prediccion{id=" + id + ", real=" + real + ", pred=" + predicho
                + ", score=" + String.format(java.util.Locale.ROOT, "%.4f", score) + "}";
    }
}
