package arbol;

/**
 * Nodo base del Árbol de Sintaxis Abstracta.
 */
public abstract class Nodo {

    public final int linea;
    public final int columna;

    protected Nodo(int linea, int columna) {
        this.linea = linea;
        this.columna = columna;
    }

    /** Devuelve la representación del nodo para el reporte de AST. */
    public abstract NodoAst ast();
}
