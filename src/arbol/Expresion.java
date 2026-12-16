package arbol;

import entorno.Entorno;
import entorno.Valor;

/**
 * Cualquier construcción que devuelve un valor.
 */
public abstract class Expresion extends Nodo {

    protected Expresion(int linea, int columna) {
        super(linea, columna);
    }

    public abstract Valor evaluar(Entorno env);
}
