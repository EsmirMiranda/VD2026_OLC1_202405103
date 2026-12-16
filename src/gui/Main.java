package gui;

import interprete.Interprete;
import interprete.Resultado;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Clase principal. Sin argumentos abre el IDE; con la ruta de un archivo
 * .csl lo ejecuta en la terminal e imprime la salida.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8.name());
            String codigo = new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8);
            Resultado r = Interprete.ejecutar(codigo);
            out.print(r.salida);
            if (args.length > 1 && args[1].equals("--ast") && r.ast != null) {
                out.print(r.ast.dibujar());
            }
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Se usa el aspecto por defecto.
            }
            new VentanaPrincipal().setVisible(true);
        });
    }
}
