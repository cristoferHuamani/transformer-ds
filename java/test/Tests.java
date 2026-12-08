package test;

import list.ListaEnlazada;
import matrix.MatrizConfusion;
import stack_queue.ColaInferencia;
import stack_queue.PilaHistorial;
import tad.Muestra;
import tad.Prediccion;
import tree.AVLResultados;

public class Tests {
    private static int ok = 0;
    private static int fail = 0;

    private static void check(String nombre, boolean cond) {
        if (cond) {
            ok++;
        } else {
            fail++;
            System.out.println("FAIL: " + nombre);
        }
    }

    private static boolean lanza(Runnable r) {
        try {
            r.run();
            return false;
        } catch (RuntimeException e) {
            return true;
        }
    }

    private static Muestra m(int id) {
        return new Muestra(id, "t" + id, id % 4);
    }

    private static Prediccion p(int id) {
        return new Prediccion(id, id % 4, id % 4, 0.9);
    }

    private static Prediccion pr(int id) {
        return new Prediccion(id, id % 4, id % 4, id / 2000.0);
    }

    public static void main(String[] args) {
        ListaEnlazada l = new ListaEnlazada();
        check("lista vacia", l.estaVacio() && l.cantidad() == 0 && l.invariantesOk());
        check("buscar en vacia", l.buscar(1) == null);
        check("eliminar en vacia", !l.eliminar(1));
        l.insertar(m(1));
        l.insertar(m(2));
        l.insertar(m(3));
        check("cantidad 3", l.cantidad() == 3 && l.invariantesOk());
        check("id duplicado", lanza(() -> l.insertar(m(2))));
        check("null", lanza(() -> l.insertar(null)));
        check("buscar 2", l.buscar(2) != null && l.buscar(2).getId() == 2);
        check("eliminar medio", l.eliminar(2) && l.buscar(2) == null && l.cantidad() == 2 && l.invariantesOk());
        check("eliminar fin", l.eliminar(3) && l.cantidad() == 1 && l.invariantesOk());
        l.insertar(m(9));
        check("insertar tras eliminar fin", l.obtener(1).getId() == 9 && l.invariantesOk());
        check("eliminar inicio", l.eliminar(1) && l.obtener(0).getId() == 9 && l.invariantesOk());
        check("eliminar ultimo", l.eliminar(9) && l.estaVacio() && l.invariantesOk());
        l.insertarInicio(m(5));
        l.insertarInicio(m(6));
        check("insertar inicio", l.obtener(0).getId() == 6 && l.invariantesOk());
        final int[] suma = {0};
        l.recorrer(x -> suma[0] += x.getId());
        check("recorrer", suma[0] == 11);

        ColaInferencia c = new ColaInferencia();
        check("cola vacia", c.estaVacia() && lanza(c::desencolar));
        c.encolar(m(1));
        c.encolar(m(2));
        c.encolar(m(3));
        check("fifo", c.desencolar().getId() == 1 && c.frente().getId() == 2 && c.tamano() == 2);
        c.desencolar();
        c.desencolar();
        check("cola vuelve a vacia", c.estaVacia());
        c.encolar(m(7));
        check("cola reusable", c.desencolar().getId() == 7 && c.estaVacia());

        PilaHistorial h = new PilaHistorial();
        check("pila vacia", h.estaVacia() && lanza(h::desapilar));
        h.apilar(p(1));
        h.apilar(p(2));
        check("lifo", h.tope().getId() == 2 && h.desapilar().getId() == 2 && h.desapilar().getId() == 1 && h.estaVacia());

        AVLResultados t = new AVLResultados();
        check("avl vacio", t.estaVacio() && t.altura() == 0 && t.minimo() == null && t.maximo() == null
                && !t.eliminar(pr(1)) && t.mayores(3).length == 0 && !t.contiene(pr(1)));
        for (int i = 1; i <= 1023; i++) {
            t.insertar(pr(i));
        }
        check("avl secuencial balanceado", t.balanceado() && t.tamano() == 1023);
        check("avl altura minima", t.altura() == 10);
        check("avl min y max", t.minimo().getId() == 1 && t.maximo().getId() == 1023);
        Prediccion[] top = t.mayores(3);
        check("avl mayores", top.length == 3 && top[0].getId() == 1023 && top[1].getId() == 1022 && top[2].getId() == 1021);
        check("avl mayores k grande", t.mayores(5000).length == 1023);
        check("avl contiene", t.contiene(pr(500)) && !t.contiene(pr(5000)));
        final int[] cnt = {0};
        t.enRango(0.1, 0.2, x -> cnt[0]++);
        check("avl en rango", cnt[0] == 201);
        for (int i = 1; i <= 1023; i += 2) {
            check("avl eliminar " + i, t.eliminar(pr(i)));
        }
        check("avl tras eliminar", t.balanceado() && t.tamano() == 511 && !t.contiene(pr(3)) && t.contiene(pr(4)));
        check("avl eliminar inexistente", !t.eliminar(pr(3)));

        AVLResultados t2 = new AVLResultados();
        t2.insertar(new Prediccion(1, 0, 0, 0.5));
        t2.insertar(new Prediccion(2, 0, 0, 0.5));
        check("avl scores iguales distinto id", t2.tamano() == 2 && t2.mayores(1)[0].getId() == 2);
        t2.insertar(new Prediccion(2, 0, 3, 0.5));
        check("avl reemplaza mismo score e id", t2.tamano() == 2 && t2.mayores(1)[0].getPredicho() == 3);

        AVLResultados t3 = new AVLResultados();
        double[] zig = {0.50, 0.20, 0.70, 0.10, 0.30, 0.25, 0.28, 0.27};
        for (int k = 0; k < zig.length; k++) {
            t3.insertar(new Prediccion(k, 0, 0, zig[k]));
        }
        check("avl rotaciones dobles", t3.balanceado() && t3.tamano() == 8);
        final double[] prev = {-1.0};
        final boolean[] ordenado = {true};
        t3.inorden(x -> {
            if (x.getScore() < prev[0]) {
                ordenado[0] = false;
            }
            prev[0] = x.getScore();
        });
        check("avl inorden", ordenado[0]);

        MatrizConfusion mc = new MatrizConfusion(new String[] {"a", "b"});
        mc.agregar(0, 0);
        mc.agregar(0, 1);
        mc.agregar(1, 1);
        mc.agregar(1, 1);
        check("matriz", mc.get(0, 1) == 1 && mc.total() == 4 && Math.abs(mc.accuracy() - 0.75) < 1e-9);
        check("recall precision", Math.abs(mc.recall(0) - 0.5) < 1e-9 && Math.abs(mc.precision(1) - 2.0 / 3.0) < 1e-9);

        System.out.println("tests ok=" + ok + " fail=" + fail);
        if (fail > 0) {
            System.exit(1);
        }
    }
}
