package arbol;

import entorno.Valor;

/**
 * Señal producida por la sentencia return. valor es null en "return;".
 */
public class Retorno {

    public final Valor valor;
    public final int linea;
    public final int columna;

    public Retorno(Valor valor, int linea, int columna) {
        this.valor = valor;
        this.linea = linea;
        this.columna = columna;
    }
}
