package arbol.instrucciones;

import arbol.Expresion;
import entorno.Entorno;
import entorno.TipoDato;
import entorno.Valor;
import errores.ErrorSemantico;

/**
 * Utilidad para evaluar condiciones booleanas de if, while y for.
 */
final class Condiciones {

    private Condiciones() {
    }

    static boolean evaluar(Expresion condicion, Entorno env, String sentencia) {
        Valor v = condicion.evaluar(env);
        if (v.esVoid() || v.tipo.base != TipoDato.BOOL) {
            throw new ErrorSemantico("La condición del " + sentencia + " debe ser de tipo bool y se obtuvo '" + v.tipo + "'",
                    condicion.linea, condicion.columna);
        }
        return (Boolean) v.valor;
    }
}
