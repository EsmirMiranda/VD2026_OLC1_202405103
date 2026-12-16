package errores;

/**
 * Representa un error encontrado durante cualquiera de las fases del análisis
 * (léxico, sintáctico o semántico).
 */
public class ErrorCompi {

    private final String tipo;
    private final String descripcion;
    private final int linea;
    private final int columna;

    public ErrorCompi(String tipo, String descripcion, int linea, int columna) {
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.linea = linea;
        this.columna = columna;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }

    @Override
    public String toString() {
        return "Error " + tipo.toLowerCase() + ": " + descripcion
                + " (línea " + linea + ", columna " + columna + ")";
    }
}
