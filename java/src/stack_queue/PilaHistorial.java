package stack_queue;
import tad.Prediccion;

public class PilaHistorial {

    private static final class Nodo {
        final Prediccion dato;
        final Nodo debajo;

        Nodo(Prediccion dato, Nodo debajo) {
            this.dato = dato;
            this.debajo = debajo;
        }
    }

    private Nodo tope;
    private int tamano;

    public void apilar(Prediccion p) {
        if (p == null) {
            throw new IllegalArgumentException("prediccion nula");
        }
        tope = new Nodo(p, tope);
        tamano++;
    }

    public Prediccion desapilar() {
        if (tope == null) {
            throw new IllegalStateException("pila vacia");
        }
        Prediccion dato = tope.dato;
        tope = tope.debajo;
        tamano--;
        return dato;
    }

    public Prediccion tope() {
        if (tope == null) {
            throw new IllegalStateException("pila vacia");
        }
        return tope.dato;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int tamano() {
        return tamano;
    }
}
