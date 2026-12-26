package arbol;

import entorno.Ambito;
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

    /** Revisa la sentencia sin ejecutarla y registra o lanza sus errores semánticos. */
    public abstract void verificar(Ambito amb);

    /** Indica si la sentencia nunca deja continuar con la siguiente (return, break, continue). */
    public boolean termina() {
        return false;
    }

    /** Indica si contiene un break que sale del ciclo o switch que la rodea. */
    public boolean contieneBreak() {
        return false;
    }
}
