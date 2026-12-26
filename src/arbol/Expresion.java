package arbol;

import entorno.Ambito;
import entorno.Entorno;
import entorno.Tipo;
import entorno.Valor;

/**
 * Cualquier construcción que devuelve un valor.
 */
public abstract class Expresion extends Nodo {

    protected Expresion(int linea, int columna) {
        super(linea, columna);
    }

    public abstract Valor evaluar(Entorno env);

    /** Revisa la expresión sin ejecutarla y devuelve su tipo, o lanza un error semántico. */
    public abstract Tipo verificar(Ambito amb);
}
