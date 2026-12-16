package gui;

import interprete.Interprete;
import interprete.Resultado;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import reportes.GeneradorReportes;

/**
 * Ventana principal del IDE de C#Lite: editor con pestañas, consola,
 * menú de archivos, ejecución y reportes.
 */
public class VentanaPrincipal extends JFrame {

    private final JTabbedPane pestanas = new JTabbedPane();
    private final JTextArea consola = new JTextArea();
    private final JLabel estado = new JLabel(" Línea 1, Columna 1");
    private final JFileChooser selector = new JFileChooser(new File("."));
    private Resultado ultimo;
    private int contadorNuevos = 1;

    public VentanaPrincipal() {
        super("C#Lite IDE - Organización de Lenguajes y Compiladores 1");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        selector.setFileFilter(new FileNameExtensionFilter("Archivos C#Lite (*.csl)", "csl"));

        Action nuevo = accion("Nuevo", KeyEvent.VK_N, e -> nuevoArchivo());
        Action abrir = accion("Abrir", KeyEvent.VK_O, e -> abrirArchivo());
        Action guardar = accion("Guardar", KeyEvent.VK_S, e -> guardar(false));
        Action guardarComo = accion("Guardar como", 0, e -> guardar(true));
        Action cerrar = accion("Cerrar pestaña", KeyEvent.VK_W, e -> cerrarPestana());
        Action ejecutar = new AbstractAction("Ejecutar") {
            @Override
            public void actionPerformed(ActionEvent e) {
                ejecutar();
            }
        };
        ejecutar.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
        Action repErrores = accion("Reporte de errores", 0, e -> mostrarReporte("errores"));
        Action repTokens = accion("Reporte de tokens", 0, e -> mostrarReporte("tokens"));
        Action repSimbolos = accion("Tabla de símbolos", 0, e -> mostrarReporte("simbolos"));
        Action repAst = accion("Reporte de AST", 0, e -> mostrarReporte("ast"));

        JMenuBar barra = new JMenuBar();
        JMenu mArchivo = new JMenu("Archivo");
        mArchivo.add(nuevo);
        mArchivo.add(abrir);
        mArchivo.add(guardar);
        mArchivo.add(guardarComo);
        mArchivo.addSeparator();
        mArchivo.add(cerrar);
        mArchivo.addSeparator();
        mArchivo.add(accion("Salir", 0, e -> salir()));
        JMenu mHerramientas = new JMenu("Herramientas");
        mHerramientas.add(ejecutar);
        mHerramientas.add(accion("Limpiar consola", 0, e -> consola.setText("")));
        JMenu mReportes = new JMenu("Reportes");
        mReportes.add(repErrores);
        mReportes.add(repTokens);
        mReportes.add(repSimbolos);
        mReportes.add(repAst);
        barra.add(mArchivo);
        barra.add(mHerramientas);
        barra.add(mReportes);
        setJMenuBar(barra);

        JToolBar herramientas = new JToolBar();
        herramientas.setFloatable(false);
        herramientas.add(nuevo);
        herramientas.add(abrir);
        herramientas.add(guardar);
        herramientas.addSeparator();
        JButton bEjecutar = herramientas.add(ejecutar);
        bEjecutar.setForeground(new Color(0, 120, 0));
        bEjecutar.setFont(bEjecutar.getFont().deriveFont(Font.BOLD));
        herramientas.addSeparator();
        herramientas.add(repErrores);
        herramientas.add(repTokens);
        herramientas.add(repSimbolos);
        herramientas.add(repAst);

        consola.setEditable(false);
        consola.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        consola.setBackground(new Color(30, 30, 30));
        consola.setForeground(new Color(220, 220, 220));
        consola.setCaretColor(Color.WHITE);
        JScrollPane scrollConsola = new JScrollPane(consola);
        scrollConsola.setBorder(BorderFactory.createTitledBorder("Consola"));

        JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pestanas, scrollConsola);
        division.setResizeWeight(0.65);

        JPanel barraEstado = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        barraEstado.add(estado);

        getContentPane().add(herramientas, BorderLayout.NORTH);
        getContentPane().add(division, BorderLayout.CENTER);
        getContentPane().add(barraEstado, BorderLayout.SOUTH);

        pestanas.addChangeListener(e -> actualizarEstado());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        nuevoArchivo();
    }

    private interface Accion {
        void ejecutar(ActionEvent e);
    }

    private Action accion(String nombre, int tecla, Accion accion) {
        Action a = new AbstractAction(nombre) {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.ejecutar(e);
            }
        };
        if (tecla != 0) {
            a.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(tecla, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        }
        return a;
    }

    private PestanaEditor actual() {
        return (PestanaEditor) pestanas.getSelectedComponent();
    }

    private void agregarPestana(PestanaEditor p) {
        pestanas.addTab(p.getTitulo(), p);
        pestanas.setSelectedComponent(p);
        p.setAlCambiarTitulo(() -> {
            int i = pestanas.indexOfComponent(p);
            if (i >= 0) {
                pestanas.setTitleAt(i, p.getTitulo());
            }
        });
        p.getArea().addCaretListener(e -> actualizarEstado());
        p.getArea().requestFocusInWindow();
        actualizarEstado();
    }

    private void actualizarEstado() {
        PestanaEditor p = actual();
        if (p == null) {
            estado.setText(" Sin archivos abiertos");
            return;
        }
        int[] pos = p.posicionCursor();
        String ruta = p.getArchivo() == null ? "(sin guardar)" : p.getArchivo().getAbsolutePath();
        estado.setText(" Línea " + pos[0] + ", Columna " + pos[1] + "    |    " + ruta);
    }

    private void nuevoArchivo() {
        agregarPestana(new PestanaEditor("nuevo" + (contadorNuevos++) + ".csl"));
    }

    private void abrirArchivo() {
        selector.setMultiSelectionEnabled(true);
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        for (File f : selector.getSelectedFiles()) {
            try {
                agregarPestana(PestanaEditor.desdeArchivo(f));
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo abrir " + f + ": " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean guardar(boolean comoNuevo) {
        PestanaEditor p = actual();
        if (p == null) {
            return false;
        }
        File destino = p.getArchivo();
        if (comoNuevo || destino == null) {
            selector.setMultiSelectionEnabled(false);
            selector.setSelectedFile(new File(p.getTitulo().replace("*", "")));
            if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                return false;
            }
            destino = selector.getSelectedFile();
            if (!destino.getName().toLowerCase().endsWith(".csl")) {
                destino = new File(destino.getParentFile(), destino.getName() + ".csl");
            }
        }
        try {
            p.guardarEn(destino);
            actualizarEstado();
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Pregunta si se guardan los cambios. Devuelve false si se cancela. */
    private boolean confirmarCierre(PestanaEditor p) {
        if (!p.isModificado()) {
            return true;
        }
        pestanas.setSelectedComponent(p);
        int r = JOptionPane.showConfirmDialog(this, "¿Guardar los cambios de " + p.getTitulo().replace("*", "") + "?",
                "Cambios sin guardar", JOptionPane.YES_NO_CANCEL_OPTION);
        if (r == JOptionPane.CANCEL_OPTION || r == JOptionPane.CLOSED_OPTION) {
            return false;
        }
        return r == JOptionPane.NO_OPTION || guardar(false);
    }

    private void cerrarPestana() {
        PestanaEditor p = actual();
        if (p != null && confirmarCierre(p)) {
            pestanas.remove(p);
            actualizarEstado();
        }
    }

    private void salir() {
        for (int i = pestanas.getTabCount() - 1; i >= 0; i--) {
            if (!confirmarCierre((PestanaEditor) pestanas.getComponentAt(i))) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    private void ejecutar() {
        PestanaEditor p = actual();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Abre o crea un archivo primero.");
            return;
        }
        String codigo = p.getArea().getText();
        consola.setText(">> Ejecutando " + p.getTitulo().replace("*", "") + "...\n");
        new SwingWorker<Resultado, Void>() {
            @Override
            protected Resultado doInBackground() {
                return Interprete.ejecutar(codigo);
            }

            @Override
            protected void done() {
                try {
                    ultimo = get();
                    consola.append(ultimo.salida);
                } catch (Exception ex) {
                    consola.append("Error interno del intérprete: " + ex.getMessage() + "\n");
                }
                consola.setCaretPosition(consola.getDocument().getLength());
            }
        }.execute();
    }

    private void mostrarReporte(String tipo) {
        if (ultimo == null) {
            JOptionPane.showMessageDialog(this, "Primero ejecuta un archivo para generar los reportes.");
            return;
        }
        String html;
        String titulo;
        switch (tipo) {
            case "errores":
                html = GeneradorReportes.errores(ultimo.errores);
                titulo = "Reporte de errores";
                break;
            case "tokens":
                html = GeneradorReportes.tokens(ultimo.tokens);
                titulo = "Reporte de tokens";
                break;
            case "simbolos":
                html = GeneradorReportes.simbolos(ultimo.simbolos);
                titulo = "Tabla de símbolos";
                break;
            default:
                html = GeneradorReportes.ast(ultimo.ast);
                titulo = "Reporte de AST";
                break;
        }
        File archivo;
        try {
            archivo = GeneradorReportes.guardar(tipo + ".html", html);
        } catch (IOException ex) {
            archivo = null;
        }
        mostrarDialogo(titulo, html, archivo);
    }

    private void mostrarDialogo(String titulo, String html, File archivo) {
        JDialog d = new JDialog(this, titulo, false);
        JEditorPane panel = new JEditorPane("text/html", html.replaceFirst("<meta charset=\"UTF-8\">", ""));
        panel.setEditable(false);
        d.getContentPane().add(new JScrollPane(panel), BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (archivo != null) {
            botones.add(new JLabel("Guardado en " + archivo.getAbsolutePath() + "  "));
            JButton navegador = new JButton("Abrir en navegador");
            File f = archivo;
            navegador.addActionListener(e -> {
                try {
                    Desktop.getDesktop().browse(f.toURI());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(d, "No se pudo abrir el navegador: " + ex.getMessage());
                }
            });
            navegador.setEnabled(Desktop.isDesktopSupported());
            botones.add(navegador);
        }
        JButton cerrar = new JButton("Cerrar");
        cerrar.addActionListener(e -> d.dispose());
        botones.add(cerrar);
        d.getContentPane().add(botones, BorderLayout.SOUTH);
        d.setSize(new Dimension(900, 600));
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }
}
