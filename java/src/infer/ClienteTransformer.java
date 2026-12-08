package infer;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import tad.Muestra;
import tad.Prediccion;

public class ClienteTransformer implements AutoCloseable {
    private final Process proceso;
    private final BufferedWriter salida;
    private final BufferedReader entrada;

    public ClienteTransformer(List<String> comando) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(comando);
        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
        proceso = pb.start();
        salida = new BufferedWriter(new OutputStreamWriter(proceso.getOutputStream(), StandardCharsets.UTF_8));
        entrada = new BufferedReader(new InputStreamReader(proceso.getInputStream(), StandardCharsets.UTF_8));
        String linea;
        do {
            linea = entrada.readLine();
            if (linea == null) {
                proceso.destroy();
                throw new IOException("el servidor de inferencia termino antes de iniciar");
            }
        } while (!linea.trim().equals("READY"));
    }

    public Prediccion predecir(Muestra m) throws IOException {
        String texto = m.getTexto().replaceAll("[\\t\\r\\n]+", " ");
        salida.write(m.getId() + "\t" + texto + "\n");
        salida.flush();
        String r = entrada.readLine();
        if (r == null) {
            throw new IOException("el servidor de inferencia se cerro");
        }
        String[] c = r.split("\t");
        if (c.length < 3 || Integer.parseInt(c[0]) != m.getId()) {
            throw new IOException("respuesta invalida: " + r);
        }
        return new Prediccion(m.getId(), m.getLabel(), Integer.parseInt(c[1]), Double.parseDouble(c[2]));
    }

    @Override
    public void close() {
        try {
            salida.close();
        } catch (IOException e) {
            // el proceso se destruye igual
        }
        proceso.destroy();
    }
}
