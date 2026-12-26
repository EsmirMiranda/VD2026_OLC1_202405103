package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import arbol.Retorno;
import arbol.Senal;
import entorno.Ambito;
import entorno.Entorno;
import errores.ErrorSemantico;

/**
 * Ciclo while: evalúa la condición antes de cada iteración.
 */
public class While extends Instruccion {

    /** Límite de iteraciones para detectar ciclos infinitos. */
    public static final long LIMITE_ITERACIONES = 10_000_000L;

    private final Expresion condicion;
    private final Bloque cuerpo;

    public While(Expresion condicion, Bloque cuerpo, int linea, int columna) {
        super(linea, columna);
        this.condicion = condicion;
        this.cuerpo = cuerpo;
    }

    @Override
    public Object ejecutar(Entorno env) {
        Entorno ciclo = new Entorno(env, env.nombre);
        ciclo.enCiclo = true;
        long iteraciones = 0;
        while (Condiciones.evaluar(condicion, ciclo, "while")) {
            if (++iteraciones > LIMITE_ITERACIONES) {
                throw new ErrorSemantico("El ciclo while superó " + LIMITE_ITERACIONES
                        + " iteraciones, posible ciclo infinito", linea, columna);
            }
            Object r = cuerpo.ejecutar(ciclo);
            if (r == Senal.BREAK) {
                break;
            }
            if (r instanceof Retorno) {
                return r;
            }
        }
        return null;
    }

    @Override
    public void verificar(Ambito amb) {
        Ambito ciclo = new Ambito(amb);
        ciclo.enCiclo = true;
        ciclo.intentar(() -> Condiciones.verificar(condicion, ciclo, "while"));
        cuerpo.verificar(ciclo);
    }

    @Override
    public boolean termina() {
        return Condiciones.siempreVerdadera(condicion) && !cuerpo.contieneBreak();
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("While", new NodoAst("Condición", condicion.ast()), cuerpo.ast());
    }
}
