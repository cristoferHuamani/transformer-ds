package app;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import infer.ClienteTransformer;
import list.ListaEnlazada;
import matrix.MatrizConfusion;
import stack_queue.ColaInferencia;
import stack_queue.PilaHistorial;
import tad.Muestra;
import tad.Prediccion;
import tree.AVLResultados;

public class Main {

    public static void main(String[] args) throws IOException {
        String dir = "data";
        int live = 0;
        boolean stub = false;
        String python = "python";
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--live")) {
                live = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--stub")) {
                stub = true;
            } else if (args[i].equals("--python")) {
                python = args[++i];
            } else {
                dir = args[i];
            }
        }
        Path datos = Paths.get(dir).toAbsolutePath().normalize();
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
                    preds = Arrays.copyOf(preds, n);
                    scores = Arrays.copyOf(scores, n);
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
        int limite = live > 0 ? Math.min(live, orden.size()) : orden.size();
        for (int i = 0; i < limite; i++) {
            cola.encolar(orden.get(i));
        }
        System.out.println("solicitudes en cola: " + cola.tamano()
                + (live > 0 ? " (inferencia en vivo con el Transformer)" : " (predicciones precalculadas)"));

        ClienteTransformer cliente = null;
        if (live > 0) {
            Path script = datos.getParent().resolve("python").resolve("infer_server.py");
            List<String> cmd = new ArrayList<>();
            cmd.add(python);
            cmd.add(script.toString());
            if (stub) {
                cmd.add("--stub");
            }
            System.out.println("iniciando servidor de inferencia...");
            cliente = new ClienteTransformer(cmd);
        }

        PilaHistorial historial = new PilaHistorial();
        AVLResultados ranking = new AVLResultados();
        MatrizConfusion matriz = new MatrizConfusion(etiquetas);
        int coinciden = 0;

        try {
            while (!cola.estaVacia()) {
                Muestra m = cola.desencolar();
                Prediccion p;
                if (cliente != null) {
                    p = cliente.predecir(m);
                    if (p.getPredicho() == preds[m.getId()]) {
                        coinciden++;
                    }
                } else {
                    p = new Prediccion(m.getId(), m.getLabel(), preds[m.getId()], scores[m.getId()]);
                }
                historial.apilar(p);
                ranking.insertar(p);
                matriz.agregar(p.getReal(), p.getPredicho());
            }
        } finally {
            if (cliente != null) {
                cliente.close();
            }
        }

        if (live > 0) {
            System.out.println("coinciden con las predicciones precalculadas: " + coinciden + " de " + limite);
        }

        System.out.println();
        System.out.println("matriz de confusion (filas = real, columnas = predicho):");
        System.out.print(matriz);
        System.out.println(String.format(Locale.ROOT, "accuracy: %.4f", matriz.accuracy()));

        System.out.println();
        System.out.println("avl por confianza: tamano=" + ranking.tamano() + " altura=" + ranking.altura()
                + " balanceado=" + ranking.balanceado());
        System.out.println("top 5 predicciones mas confiables:");
        for (Prediccion p : ranking.mayores(5)) {
            System.out.println("  " + p);
        }
        int[] bajas = {0};
        ranking.enRango(0.0, 0.5, x -> bajas[0]++);
        System.out.println("predicciones con confianza <= 0.5 (para revision): " + bajas[0]);
        Prediccion menor = ranking.minimo();
        System.out.println("menos confiable: " + menor);
        System.out.println("eliminar menos confiable: " + ranking.eliminar(menor)
                + " | balanceado: " + ranking.balanceado());

        System.out.println();
        System.out.println("ultimas 5 predicciones (pila):");
        for (int i = 0; i < 5 && !historial.estaVacia(); i++) {
            System.out.println("  " + historial.desapilar());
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