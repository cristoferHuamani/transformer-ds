package tree;

import java.util.function.Consumer;
import tad.Prediccion;

public class AVLResultados {

    private static final class Nodo {
        final int clave;
        Prediccion valor;
        int altura = 1;
        Nodo izq;
        Nodo der;

        Nodo(int clave, Prediccion valor) {
            this.clave = clave;
            this.valor = valor;
        }
    }

    private Nodo raiz;
    private int tamano;

    private static int altura(Nodo n) {
        return n == null ? 0 : n.altura;
    }

    private static void actualizar(Nodo n) {
        n.altura = 1 + Math.max(altura(n.izq), altura(n.der));
    }

    private static int balance(Nodo n) {
        return n == null ? 0 : altura(n.izq) - altura(n.der);
    }

    private static Nodo rotarDerecha(Nodo y) {
        Nodo x = y.izq;
        y.izq = x.der;
        x.der = y;
        actualizar(y);
        actualizar(x);
        return x;
    }

    private static Nodo rotarIzquierda(Nodo x) {
        Nodo y = x.der;
        x.der = y.izq;
        y.izq = x;
        actualizar(x);
        actualizar(y);
        return y;
    }

    private static Nodo rebalancear(Nodo n) {
        actualizar(n);
        int b = balance(n);
        if (b > 1) {
            if (balance(n.izq) < 0) {
                n.izq = rotarIzquierda(n.izq);
            }
            return rotarDerecha(n);
        }
        if (b < -1) {
            if (balance(n.der) > 0) {
                n.der = rotarDerecha(n.der);
            }
            return rotarIzquierda(n);
        }
        return n;
    }

    public void insertar(Prediccion p) {
        if (p == null) {
            throw new IllegalArgumentException("prediccion nula");
        }
        raiz = insertar(raiz, p);
    }

    private Nodo insertar(Nodo n, Prediccion p) {
        if (n == null) {
            tamano++;
            return new Nodo(p.getId(), p);
        }
        if (p.getId() < n.clave) {
            n.izq = insertar(n.izq, p);
        } else if (p.getId() > n.clave) {
            n.der = insertar(n.der, p);
        } else {
            n.valor = p;
            return n;
        }
        return rebalancear(n);
    }

    public Prediccion buscar(int id) {
        Nodo n = raiz;
        while (n != null) {
            if (id < n.clave) {
                n = n.izq;
            } else if (id > n.clave) {
                n = n.der;
            } else {
                return n.valor;
            }
        }
        return null;
    }

    public boolean eliminar(int id) {
        int antes = tamano;
        raiz = eliminar(raiz, id);
        return tamano < antes;
    }

    private Nodo eliminar(Nodo n, int id) {
        if (n == null) {
            return null;
        }
        if (id < n.clave) {
            n.izq = eliminar(n.izq, id);
        } else if (id > n.clave) {
            n.der = eliminar(n.der, id);
        } else {
            if (n.izq == null || n.der == null) {
                tamano--;
                return n.izq != null ? n.izq : n.der;
            }
            Nodo sucesor = n.der;
            while (sucesor.izq != null) {
                sucesor = sucesor.izq;
            }
            Nodo copia = new Nodo(sucesor.clave, sucesor.valor);
            copia.izq = n.izq;
            copia.der = eliminar(n.der, sucesor.clave);
            n = copia;
        }
        return rebalancear(n);
    }

    public void inorden(Consumer<Prediccion> accion) {
        inorden(raiz, accion);
    }

    private void inorden(Nodo n, Consumer<Prediccion> accion) {
        if (n == null) {
            return;
        }
        inorden(n.izq, accion);
        accion.accept(n.valor);
        inorden(n.der, accion);
    }

    public int altura() {
        return altura(raiz);
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacio() {
        return tamano == 0;
    }

    public boolean balanceado() {
        return balanceado(raiz);
    }

    private boolean balanceado(Nodo n) {
        if (n == null) {
            return true;
        }
        int b = balance(n);
        if (b < -1 || b > 1) {
            return false;
        }
        if (n.altura != 1 + Math.max(altura(n.izq), altura(n.der))) {
            return false;
        }
        if (n.izq != null && n.izq.clave >= n.clave) {
            return false;
        }
        if (n.der != null && n.der.clave <= n.clave) {
            return false;
        }
        return balanceado(n.izq) && balanceado(n.der);
    }
}