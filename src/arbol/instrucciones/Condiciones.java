package arbol.instrucciones;

import arbol.Expresion;
import arbol.expresiones.Literal;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Tipo;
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

    static void verificar(Expresion condicion, Ambito amb, String sentencia) {
        Tipo t = condicion.verificar(amb);
        if (t.base != TipoDato.BOOL && !t.esDesconocido()) {
            throw new ErrorSemantico("La condición del " + sentencia + " debe ser de tipo bool y se obtuvo '" + t + "'",
                    condicion.linea, condicion.columna);
        }
    }

    /** Indica si la condición es el literal true, es decir, si el ciclo solo acaba con break o return. */
    static boolean siempreVerdadera(Expresion condicion) {
        return condicion instanceof Literal && ((Literal) condicion).esVerdadero();
    }
}
