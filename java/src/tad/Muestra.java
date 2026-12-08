package tad;

public final class Muestra {
    private final int id;
    private final String texto;
    private final int label;

    public Muestra(int id, String texto, int label) {
        this.id = id;
        this.texto = texto;
        this.label = label;
    }

    public int getId() { return id; }
    public String getTexto() { return texto; }
    public int getLabel() { return label; }

    @Override
    public String toString() {
        return "Muestra{id=" + id + ", label=" + label + ", texto=" + texto + "}";
    }
}