package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import entorno.Entorno;
import entorno.TipoDato;
import entorno.Valor;
import errores.ErrorSemantico;

/**
 * Operación unaria: negación numérica (-) o lógica (!).
 */
public class Unaria extends Expresion {

    private final String operador;
    private final Expresion operando;

    public Unaria(String operador, Expresion operando, int linea, int columna) {
        super(linea, columna);
        this.operador = operador;
        this.operando = operando;
    }

    @Override
    public Valor evaluar(Entorno env) {
        Valor v = operando.evaluar(env);
        if (v.esVoid()) {
            throw new ErrorSemantico("No se puede aplicar '" + operador + "' a una expresión sin valor", linea, columna);
        }
        if (v.esNulo()) {
            throw new ErrorSemantico("No se puede aplicar el operador '" + operador + "' sobre un valor null", linea, columna);
        }
        if (operador.equals("-")) {
            if (v.tipo.base == TipoDato.INT) {
                return Valor.entero(-(Integer) v.valor);
            }
            if (v.tipo.base == TipoDato.DOUBLE) {
                return Valor.decimal(-(Double) v.valor);
            }
            throw new ErrorSemantico("La negación unaria solo se aplica a tipos numéricos y se recibió '" + v.tipo + "'",
                    linea, columna);
        }
        if (v.tipo.base != TipoDato.BOOL) {
            throw new ErrorSemantico("El operador '!' solo se aplica a valores bool y se recibió '" + v.tipo + "'",
                    linea, columna);
        }
        return Valor.booleano(!(Boolean) v.valor);
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Unaria: " + operador, operando.ast());
    }
}
