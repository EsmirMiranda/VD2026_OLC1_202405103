package arbol.instrucciones;

import entorno.Tipo;

/**
 * Parámetro de una función o atributo de una clase: tipo e identificador.
 */
public class Parametro {

    public final Tipo tipo;
    public final String id;
    public final int linea;
    public final int columna;

    public Parametro(Tipo tipo, String id, int linea, int columna) {
        this.tipo = tipo;
        this.id = id;
        this.linea = linea;
        this.columna = columna;
    }
}
