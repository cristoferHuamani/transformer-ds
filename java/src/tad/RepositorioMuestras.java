package tad;

import java.util.function.Consumer;

public interface RepositorioMuestras {
    void insertar(Muestra m);
    boolean eliminar(int id);
    Muestra buscar(int id);
    int cantidad();
    boolean estaVacio();
    void recorrer(Consumer<Muestra> accion);
}
