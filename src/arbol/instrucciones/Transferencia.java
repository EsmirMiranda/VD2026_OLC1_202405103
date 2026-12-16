package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import arbol.Retorno;
import arbol.Senal;
import entorno.Entorno;
import entorno.Valor;
import errores.ErrorSemantico;

/**
 * Sentencias de transferencia: break, continue y return.
 */
public class Transferencia extends Instruccion {

    public enum Accion { BREAK, CONTINUE, RETURN }

    private final Accion accion;
    private final Expresion valor;

    public Transferencia(Accion accion, Expresion valor, int linea, int columna) {
        super(linea, columna);
        this.accion = accion;
        this.valor = valor;
    }

    @Override
    public Object ejecutar(Entorno env) {
        switch (accion) {
            case BREAK:
                if (!env.enCiclo && !env.enSwitch) {
                    throw new ErrorSemantico("La sentencia break solo puede usarse dentro de un ciclo o un switch",
                            linea, columna);
                }
                return Senal.BREAK;
            case CONTINUE:
                if (!env.enCiclo) {
                    throw new ErrorSemantico("La sentencia continue solo puede usarse dentro de un ciclo", linea, columna);
                }
                return Senal.CONTINUE;
            default:
                if (!env.enFuncion) {
                    throw new ErrorSemantico("La sentencia return solo puede usarse dentro de una función", linea, columna);
                }
                Valor v = valor == null ? null : valor.evaluar(env);
                return new Retorno(v, linea, columna);
        }
    }

    @Override
    public NodoAst ast() {
        switch (accion) {
            case BREAK:
                return new NodoAst("Break");
            case CONTINUE:
                return new NodoAst("Continue");
            default:
                return new NodoAst("Return", valor == null ? null : valor.ast());
        }
    }
}
