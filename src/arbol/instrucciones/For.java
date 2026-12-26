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
 * Ciclo for (inicialización; condición; actualización) { ... }.
 */
public class For extends Instruccion {

    private final Instruccion inicializacion;
    private final Expresion condicion;
    private final Instruccion actualizacion;
    private final Bloque cuerpo;

    public For(Instruccion inicializacion, Expresion condicion, Instruccion actualizacion, Bloque cuerpo,
            int linea, int columna) {
        super(linea, columna);
        this.inicializacion = inicializacion;
        this.condicion = condicion;
        this.actualizacion = actualizacion;
        this.cuerpo = cuerpo;
    }

    @Override
    public Object ejecutar(Entorno env) {
        Entorno ciclo = new Entorno(env, env.nombre);
        ciclo.enCiclo = true;
        inicializacion.ejecutar(ciclo);
        long iteraciones = 0;
        while (Condiciones.evaluar(condicion, ciclo, "for")) {
            if (++iteraciones > While.LIMITE_ITERACIONES) {
                throw new ErrorSemantico("El ciclo for superó " + While.LIMITE_ITERACIONES
                        + " iteraciones, posible ciclo infinito", linea, columna);
            }
            Object r = cuerpo.ejecutar(ciclo);
            if (r == Senal.BREAK) {
                break;
            }
            if (r instanceof Retorno) {
                return r;
            }
            actualizacion.ejecutar(ciclo);
        }
        return null;
    }

    @Override
    public void verificar(Ambito amb) {
        Ambito ciclo = new Ambito(amb);
        ciclo.enCiclo = true;
        ciclo.intentar(() -> inicializacion.verificar(ciclo));
        ciclo.intentar(() -> Condiciones.verificar(condicion, ciclo, "for"));
        ciclo.intentar(() -> actualizacion.verificar(ciclo));
        cuerpo.verificar(ciclo);
    }

    @Override
    public boolean termina() {
        return Condiciones.siempreVerdadera(condicion) && !cuerpo.contieneBreak();
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("For",
                new NodoAst("Inicialización", inicializacion.ast()),
                new NodoAst("Condición", condicion.ast()),
                new NodoAst("Actualización", actualizacion.ast()),
                cuerpo.ast());
    }
}
