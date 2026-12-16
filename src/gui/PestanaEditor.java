package gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;

/**
 * Pestaña del editor: área de texto con números de línea y el archivo
 * asociado.
 */
public class PestanaEditor extends JPanel {

    private final JTextArea area = new JTextArea();
    private File archivo;
    private String nombre;
    private boolean modificado;
    private Runnable alCambiarTitulo = () -> { };

    public PestanaEditor(String nombre) {
        super(new BorderLayout());
        this.nombre = nombre;
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        area.setTabSize(4);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setRowHeaderView(new NumerosLinea(area));
        add(scroll, BorderLayout.CENTER);
        area.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                marcarModificado();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                marcarModificado();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
    }

    public static PestanaEditor desdeArchivo(File archivo) throws IOException {
        PestanaEditor p = new PestanaEditor(archivo.getName());
        p.area.setText(new String(Files.readAllBytes(archivo.toPath()), StandardCharsets.UTF_8));
        p.area.setCaretPosition(0);
        p.archivo = archivo;
        p.modificado = false;
        return p;
    }

    private void marcarModificado() {
        if (!modificado) {
            modificado = true;
            alCambiarTitulo.run();
        }
    }

    public void guardarEn(File destino) throws IOException {
        Files.write(destino.toPath(), area.getText().getBytes(StandardCharsets.UTF_8));
        archivo = destino;
        nombre = destino.getName();
        modificado = false;
        alCambiarTitulo.run();
    }

    public void setAlCambiarTitulo(Runnable r) {
        this.alCambiarTitulo = r;
    }

    public String getTitulo() {
        return (modificado ? "*" : "") + nombre;
    }

    public JTextArea getArea() {
        return area;
    }

    public File getArchivo() {
        return archivo;
    }

    public boolean isModificado() {
        return modificado;
    }

    /** Devuelve {línea, columna} de la posición del cursor (desde 1). */
    public int[] posicionCursor() {
        try {
            int pos = area.getCaretPosition();
            int linea = area.getLineOfOffset(pos);
            int columna = pos - area.getLineStartOffset(linea);
            return new int[]{linea + 1, columna + 1};
        } catch (BadLocationException e) {
            return new int[]{1, 1};
        }
    }
}
