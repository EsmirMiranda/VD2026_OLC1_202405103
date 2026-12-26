package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import arbol.Retorno;
import arbol.Senal;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Tipo;
import entorno.TipoDato;
import entorno.Tipos;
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
    public void verificar(Ambito amb) {
        if (accion == Accion.BREAK) {
            if (!amb.enCiclo && !amb.enSwitch) {
                throw new ErrorSemantico("La sentencia break solo puede usarse dentro de un ciclo o un switch",
                        linea, columna);
            }
            return;
        }
        if (accion == Accion.CONTINUE) {
            if (!amb.enCiclo) {
                throw new ErrorSemantico("La sentencia continue solo puede usarse dentro de un ciclo", linea, columna);
            }
            return;
        }
        if (amb.funcion == null) {
            throw new ErrorSemantico("La sentencia return solo puede usarse dentro de una función", linea, columna);
        }
        Tipo t = valor == null ? null : valor.verificar(amb);
        if (amb.tipoRetorno.base == TipoDato.VOID) {
            if (t != null) {
                throw new ErrorSemantico("La función void '" + amb.funcion + "' no puede retornar un valor",
                        linea, columna);
            }
            return;
        }
        if (t == null) {
            throw new ErrorSemantico("La función '" + amb.funcion + "' debe retornar un valor de tipo '"
                    + amb.tipoRetorno + "'", linea, columna);
        }
        Tipos.verificar(amb.tipoRetorno, t, "el retorno de '" + amb.funcion + "'", linea, columna);
    }

    @Override
    public boolean termina() {
        return true;
    }

    @Override
    public boolean contieneBreak() {
        return accion == Accion.BREAK;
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
