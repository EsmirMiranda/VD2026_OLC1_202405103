package arbol.instrucciones;

import arbol.Instruccion;
import arbol.NodoAst;
import entorno.Entorno;
import errores.ErrorSemantico;
import java.util.List;

/**
 * Bloque de sentencias entre llaves. Crea un ámbito local nuevo.
 */
public class Bloque extends Instruccion {

    public final List<Instruccion> instrucciones;

    public Bloque(List<Instruccion> instrucciones, int linea, int columna) {
        super(linea, columna);
        this.instrucciones = instrucciones;
    }

    @Override
    public Object ejecutar(Entorno env) {
        return ejecutarLista(instrucciones, new Entorno(env, env.nombre));
    }

    /**
     * Ejecuta las sentencias en el entorno dado. Un error semántico en una
     * sentencia se registra y la ejecución sigue con la siguiente.
     */
    public static Object ejecutarLista(List<Instruccion> instrucciones, Entorno env) {
        for (Instruccion i : instrucciones) {
            try {
                Object r = i.ejecutar(env);
                if (r != null) {
                    return r;
                }
            } catch (ErrorSemantico e) {
                env.ctx.error(e);
            }
        }
        return null;
    }

    @Override
    public NodoAst ast() {
        NodoAst n = new NodoAst("Bloque");
        for (Instruccion i : instrucciones) {
            n.agregar(i.ast());
        }
        return n;
    }
}
