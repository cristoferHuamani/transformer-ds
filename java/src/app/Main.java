package app;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import list.ListaEnlazada;
import matrix.MatrizConfusion;
import stack_queue.ColaInferencia;
import stack_queue.PilaHistorial;
import tad.Muestra;
import tad.Prediccion;
import tree.AVLResultados;

public class Main {

    public static void main(String[] args) throws IOException {
        Path datos = Paths.get(args.length > 0 ? args[0] : "data");
        String[] etiquetas = leerEtiquetas(datos.resolve("labels.txt"));
        double[] scores = new double[1024];
        int[] preds = new int[1024];

        ListaEnlazada repo = new ListaEnlazada();
        try (BufferedReader br = Files.newBufferedReader(datos.resolve("predictions.tsv"), StandardCharsets.UTF_8)) {
            String linea = br.readLine();
            while ((linea = br.readLine()) != null) {
                String[] c = linea.split("\t", 5);
                if (c.length < 5) {
                    continue;
                }
                int id = Integer.parseInt(c[0]);
                int label = Integer.parseInt(c[1]);
                if (id >= preds.length) {
                    int n = Math.max(id + 1, preds.length * 2);
                    preds = java.util.Arrays.copyOf(preds, n);
                    scores = java.util.Arrays.copyOf(scores, n);
                }
                preds[id] = Integer.parseInt(c[2]);
                scores[id] = Double.parseDouble(c[3]);
                repo.insertar(new Muestra(id, c[4], label));
            }
        }
        System.out.println("muestras cargadas: " + repo.cantidad());

        ColaInferencia cola = new ColaInferencia();
        List<Muestra> orden = new ArrayList<>();
        repo.recorrer(orden::add);
        for (Muestra m : orden) {
            cola.encolar(m);
        }
        System.out.println("solicitudes en cola: " + cola.tamano());

        PilaHistorial historial = new PilaHistorial();
        AVLResultados indice = new AVLResultados();
        MatrizConfusion matriz = new MatrizConfusion(etiquetas);

        while (!cola.estaVacia()) {
            Muestra m = cola.desencolar();
            Prediccion p = new Prediccion(m.getId(), m.getLabel(), preds[m.getId()], scores[m.getId()]);
            historial.apilar(p);
            indice.insertar(p);
            matriz.agregar(p.getReal(), p.getPredicho());
        }

        System.out.println();
        System.out.println("matriz de confusion (filas = real, columnas = predicho):");
        System.out.print(matriz);
        System.out.println(String.format(Locale.ROOT, "accuracy: %.4f", matriz.accuracy()));

        System.out.println();
        System.out.println("avl: tamano=" + indice.tamano() + " altura=" + indice.altura()
                + " balanceado=" + indice.balanceado());

        System.out.println();
        System.out.println("ultimas 5 predicciones (pila):");
        for (int i = 0; i < 5 && !historial.estaVacia(); i++) {
            System.out.println("  " + historial.desapilar());
        }

        if (!orden.isEmpty()) {
            int id = orden.get(0).getId();
            System.out.println();
            System.out.println("buscar id " + id + ": " + indice.buscar(id));
            System.out.println("eliminar id " + id + ": " + indice.eliminar(id));
            System.out.println("buscar id " + id + ": " + indice.buscar(id));
            System.out.println("avl balanceado tras eliminar: " + indice.balanceado());
        }
    }

    private static String[] leerEtiquetas(Path p) throws IOException {
        List<String> out = new ArrayList<>();
        for (String l : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            if (!l.trim().isEmpty()) {
                out.add(l.trim());
            }
        }
        return out.toArray(new String[0]);
    }
}