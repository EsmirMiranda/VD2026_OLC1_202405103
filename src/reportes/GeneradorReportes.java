package reportes;

import arbol.NodoAst;
import entorno.Formato;
import entorno.Simbolo;
import errores.ErrorCompi;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Genera los reportes en formato HTML dentro de la carpeta "reportes".
 */
public final class GeneradorReportes {

    public static final File CARPETA = new File("reportes");

    private GeneradorReportes() {
    }

    private static String escapar(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                .replace("\n", "\\n").replace("\t", "\\t").replace("\r", "\\r");
    }

    private static String pagina(String titulo, String cuerpo) {
        return "<html><head><meta charset=\"UTF-8\"><title>" + titulo + "</title>"
                + "<style>body{font-family:Segoe UI,Arial,sans-serif;margin:20px;}"
                + "table{border-collapse:collapse;}th,td{border:1px solid #888;padding:4px 10px;text-align:left;}"
                + "th{background:#2b4c7e;color:white;}pre{font-family:Consolas,monospace;font-size:13px;}</style>"
                + "</head><body><h2>" + titulo + "</h2>" + cuerpo + "</body></html>";
    }

    private static String tabla(String[] encabezados, List<String[]> filas) {
        StringBuilder sb = new StringBuilder("<table border=\"1\" cellpadding=\"4\" cellspacing=\"0\"><tr>");
        for (String e : encabezados) {
            sb.append("<th bgcolor=\"#2b4c7e\"><font color=\"white\">").append(e).append("</font></th>");
        }
        sb.append("</tr>");
        for (String[] fila : filas) {
            sb.append("<tr>");
            for (String c : fila) {
                sb.append("<td>").append(escapar(c)).append("</td>");
            }
            sb.append("</tr>");
        }
        return sb.append("</table>").toString();
    }

    public static String errores(List<ErrorCompi> errores) {
        java.util.ArrayList<String[]> filas = new java.util.ArrayList<>();
        int i = 1;
        for (ErrorCompi e : errores) {
            filas.add(new String[]{String.valueOf(i++), e.getTipo(), e.getDescripcion(),
                String.valueOf(e.getLinea()), String.valueOf(e.getColumna())});
        }
        String cuerpo = errores.isEmpty() ? "<p>No se encontraron errores.</p>"
                : tabla(new String[]{"No.", "Tipo", "Descripción", "Línea", "Columna"}, filas);
        return pagina("Reporte de errores", cuerpo);
    }

    public static String tokens(List<Token> tokens) {
        java.util.ArrayList<String[]> filas = new java.util.ArrayList<>();
        int i = 1;
        for (Token t : tokens) {
            filas.add(new String[]{String.valueOf(i++), t.getLexema(), t.getTipo(),
                String.valueOf(t.getLinea()), String.valueOf(t.getColumna())});
        }
        return pagina("Tabla de tokens", tabla(new String[]{"No.", "Lexema", "Tipo", "Línea", "Columna"}, filas));
    }

    public static String simbolos(List<Simbolo> simbolos) {
        java.util.ArrayList<String[]> filas = new java.util.ArrayList<>();
        int i = 1;
        for (Simbolo s : simbolos) {
            filas.add(new String[]{String.valueOf(i++), s.id, s.categoria, String.valueOf(s.tipo), s.ambito,
                s.valor == null ? "-" : Formato.texto(s.valor), String.valueOf(s.linea), String.valueOf(s.columna)});
        }
        return pagina("Tabla de símbolos",
                tabla(new String[]{"No.", "ID", "Tipo símbolo", "Tipo dato", "Ámbito", "Valor final", "Línea", "Columna"},
                        filas));
    }

    public static String ast(NodoAst ast) {
        String cuerpo = ast == null ? "<p>No se generó el AST.</p>" : "<pre>" + escaparPre(ast.dibujar()) + "</pre>";
        return pagina("Árbol de Sintaxis Abstracta (AST)", cuerpo);
    }

    private static String escaparPre(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Escribe el reporte en la carpeta de reportes y devuelve el archivo. */
    public static File guardar(String nombre, String html) throws IOException {
        if (!CARPETA.exists() && !CARPETA.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + CARPETA.getAbsolutePath());
        }
        File archivo = new File(CARPETA, nombre);
        Files.write(archivo.toPath(), html.getBytes(StandardCharsets.UTF_8));
        return archivo;
    }
}
