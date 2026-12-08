package tree;

import java.util.function.Consumer;
import tad.Prediccion;

public class AVLResultados {

    private static final class Nodo {
        Prediccion valor;
        int altura = 1;
        Nodo izq;
        Nodo der;

        Nodo(Prediccion valor) {
            this.valor = valor;
        }
    }

    private Nodo raiz;
    private int tamano;

    private static int comparar(Prediccion a, Prediccion b) {
        int c = Double.compare(a.getScore(), b.getScore());
        return c != 0 ? c : Integer.compare(a.getId(), b.getId());
    }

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
            return new Nodo(p);
        }
        int c = comparar(p, n.valor);
        if (c < 0) {
            n.izq = insertar(n.izq, p);
        } else if (c > 0) {
            n.der = insertar(n.der, p);
        } else {
            n.valor = p;
            return n;
        }
        return rebalancear(n);
    }

    public boolean contiene(Prediccion p) {
        Nodo n = raiz;
        while (n != null) {
            int c = comparar(p, n.valor);
            if (c == 0) {
                return true;
            }
            n = c < 0 ? n.izq : n.der;
        }
        return false;
    }

    public boolean eliminar(Prediccion p) {
        if (p == null) {
            return false;
        }
        int antes = tamano;
        raiz = eliminar(raiz, p);
        return tamano < antes;
    }

    private Nodo eliminar(Nodo n, Prediccion p) {
        if (n == null) {
            return null;
        }
        int c = comparar(p, n.valor);
        if (c < 0) {
            n.izq = eliminar(n.izq, p);
        } else if (c > 0) {
            n.der = eliminar(n.der, p);
        } else {
            if (n.izq == null || n.der == null) {
                tamano--;
                return n.izq != null ? n.izq : n.der;
            }
            Nodo sucesor = n.der;
            while (sucesor.izq != null) {
                sucesor = sucesor.izq;
            }
            n.valor = sucesor.valor;
            n.der = eliminar(n.der, sucesor.valor);
        }
        return rebalancear(n);
    }

    public Prediccion minimo() {
        if (raiz == null) {
            return null;
        }
        Nodo n = raiz;
        while (n.izq != null) {
            n = n.izq;
        }
        return n.valor;
    }

    public Prediccion maximo() {
        if (raiz == null) {
            return null;
        }
        Nodo n = raiz;
        while (n.der != null) {
            n = n.der;
        }
        return n.valor;
    }

    public Prediccion[] mayores(int k) {
        if (k < 0) {
            throw new IllegalArgumentException("k negativo");
        }
        Prediccion[] r = new Prediccion[Math.min(k, tamano)];
        mayores(raiz, r, new int[] {0});
        return r;
    }

    private void mayores(Nodo n, Prediccion[] r, int[] cont) {
        if (n == null || cont[0] >= r.length) {
            return;
        }
        mayores(n.der, r, cont);
        if (cont[0] < r.length) {
            r[cont[0]++] = n.valor;
        }
        mayores(n.izq, r, cont);
    }

    public void enRango(double min, double max, Consumer<Prediccion> accion) {
        enRango(raiz, min, max, accion);
    }

    private void enRango(Nodo n, double min, double max, Consumer<Prediccion> accion) {
        if (n == null) {
            return;
        }
        double s = n.valor.getScore();
        if (s >= min) {
            enRango(n.izq, min, max, accion);
        }
        if (s >= min && s <= max) {
            accion.accept(n.valor);
        }
        if (s <= max) {
            enRango(n.der, min, max, accion);
        }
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
        if (n.izq != null && comparar(n.izq.valor, n.valor) >= 0) {
            return false;
        }
        if (n.der != null && comparar(n.der.valor, n.valor) <= 0) {
            return false;
        }
        return balanceado(n.izq) && balanceado(n.der);
    }
}