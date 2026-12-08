package list;
import java.util.function.Consumer;
import tad.Muestra;
import tad.RepositorioMuestras;

public class ListaEnlazada implements RepositorioMuestras {

    private static final class Nodo {
        final Muestra dato;
        Nodo siguiente;

        Nodo(Muestra dato) {
            this.dato = dato;
        }
    }

    private Nodo inicio;
    private Nodo fin;
    private int cantidad;

    @Override
    public void insertar(Muestra m) {
        if (m == null) {
            throw new IllegalArgumentException("muestra nula");
        }
        if (buscar(m.getId()) != null) {
            throw new IllegalArgumentException("id duplicado: " + m.getId());
        }
        Nodo nuevo = new Nodo(m);
        if (inicio == null) {
            inicio = nuevo;
            fin = nuevo;
        } else {
            fin.siguiente = nuevo;
            fin = nuevo;
        }
        cantidad++;
    }

    public void insertarInicio(Muestra m) {
        if (m == null) {
            throw new IllegalArgumentException("muestra nula");
        }
        if (buscar(m.getId()) != null) {
            throw new IllegalArgumentException("id duplicado: " + m.getId());
        }
        Nodo nuevo = new Nodo(m);
        nuevo.siguiente = inicio;
        inicio = nuevo;
        if (fin == null) {
            fin = nuevo;
        }
        cantidad++;
    }

    @Override
    public boolean eliminar(int id) {
        Nodo previo = null;
        Nodo actual = inicio;
        while (actual != null && actual.dato.getId() != id) {
            previo = actual;
            actual = actual.siguiente;
        }
        if (actual == null) {
            return false;
        }
        if (previo == null) {
            inicio = actual.siguiente;
        } else {
            previo.siguiente = actual.siguiente;
        }
        if (actual == fin) {
            fin = previo;
        }
        cantidad--;
        return true;
    }

    @Override
    public Muestra buscar(int id) {
        Nodo actual = inicio;
        while (actual != null) {
            if (actual.dato.getId() == id) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    @Override
    public int cantidad() {
        return cantidad;
    }

    @Override
    public boolean estaVacio() {
        return cantidad == 0;
    }

    @Override
    public void recorrer(Consumer<Muestra> accion) {
        Nodo actual = inicio;
        while (actual != null) {
            accion.accept(actual.dato);
            actual = actual.siguiente;
        }
    }

    public Muestra obtener(int indice) {
        if (indice < 0 || indice >= cantidad) {
            throw new IndexOutOfBoundsException("indice " + indice);
        }
        Nodo actual = inicio;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    public boolean invariantesOk() {
        if (cantidad < 0) {
            return false;
        }
        if (cantidad == 0) {
            return inicio == null && fin == null;
        }
        int contados = 0;
        Nodo actual = inicio;
        Nodo ultimo = null;
        while (actual != null) {
            contados++;
            ultimo = actual;
            actual = actual.siguiente;
        }
        return contados == cantidad && ultimo == fin && fin.siguiente == null;
    }
}
