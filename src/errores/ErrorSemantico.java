package errores;

/**
 * Excepción lanzada por el intérprete cuando encuentra un error semántico.
 * Se captura en el bloque que ejecuta la sentencia, se registra y la
 * ejecución continúa con la siguiente sentencia.
 */
public class ErrorSemantico extends RuntimeException {

    private final int linea;
    private final int columna;

    public ErrorSemantico(String mensaje, int linea, int columna) {
        super(mensaje);
        this.linea = linea;
        this.columna = columna;
    }

    public int getLinea() {
        return linea;
    }

    public int getColumna() {
        return columna;
    }
}
