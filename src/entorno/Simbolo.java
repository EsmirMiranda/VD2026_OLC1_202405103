package entorno;

/**
 * Entrada de la tabla de símbolos: variables, parámetros, funciones, clases,
 * atributos y métodos.
 */
public class Simbolo {

    public final String id;
    public final String categoria;
    public final Tipo tipo;
    public final String ambito;
    public final int linea;
    public final int columna;
    public Valor valor;

    public Simbolo(String id, String categoria, Tipo tipo, Valor valor, String ambito, int linea, int columna) {
        this.id = id;
        this.categoria = categoria;
        this.tipo = tipo;
        this.valor = valor;
        this.ambito = ambito;
        this.linea = linea;
        this.columna = columna;
    }
}
