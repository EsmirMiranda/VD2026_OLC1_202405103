package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Simbolo;
import entorno.Tipo;
import entorno.Valor;
import errores.ErrorSemantico;

/**
 * Acceso al valor de una variable.
 */
public class Identificador extends Expresion {

    public final String id;

    public Identificador(String id, int linea, int columna) {
        super(linea, columna);
        this.id = id;
    }

    /** Busca el símbolo o lanza un error si no existe en el ámbito. */
    public Simbolo simbolo(Entorno env) {
        Simbolo s = env.buscar(id);
        if (s == null) {
            throw new ErrorSemantico("La variable '" + id + "' no está definida en este ámbito", linea, columna);
        }
        return s;
    }

    @Override
    public Valor evaluar(Entorno env) {
        return simbolo(env).valor;
    }

    @Override
    public Tipo verificar(Ambito amb) {
        Tipo t = amb.buscar(id);
        if (t == null) {
            throw new ErrorSemantico("La variable '" + id + "' no está definida en este ámbito", linea, columna);
        }
        return t;
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Identificador: " + id);
    }
}
