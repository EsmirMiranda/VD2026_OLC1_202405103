package arbol;

import entorno.Entorno;

/**
 * Sentencia ejecutable. Devuelve null al terminar normalmente, o una señal
 * de transferencia ({@link Senal#BREAK}, {@link Senal#CONTINUE} o un
 * {@link Retorno}).
 */
public abstract class Instruccion extends Nodo {

    protected Instruccion(int linea, int columna) {
        super(linea, columna);
    }

    public abstract Object ejecutar(Entorno env);
}
