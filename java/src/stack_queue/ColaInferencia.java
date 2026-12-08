package stack_queue;

import tad.Muestra;

public class ColaInferencia {

    private static final class Nodo {
        final Muestra dato;
        Nodo siguiente;

        Nodo(Muestra dato) {
            this.dato = dato;
        }
    }

    private Nodo frente;
    private Nodo fin;
    private int tamano;

    public void encolar(Muestra solicitud) {
        if (solicitud == null) {
            throw new IllegalArgumentException("solicitud nula");
        }
        Nodo nuevo = new Nodo(solicitud);
        if (fin == null) {
            frente = nuevo;
        } else {
            fin.siguiente = nuevo;
        }
        fin = nuevo;
        tamano++;
    }

    public Muestra desencolar() {
        if (frente == null) {
            throw new IllegalStateException("cola vacia");
        }
        Muestra dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return dato;
    }

    public Muestra frente() {
        if (frente == null) {
            throw new IllegalStateException("cola vacia");
        }
        return frente.dato;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public int tamano() {
        return tamano;
    }
}
