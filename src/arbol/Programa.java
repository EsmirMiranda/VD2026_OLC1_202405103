package arbol;

import arbol.instrucciones.Clase;
import arbol.instrucciones.Funcion;
import entorno.Ambito;
import entorno.Contexto;
import entorno.TipoDato;
import errores.AbortarEjecucion;
import errores.ErrorCompi;
import errores.ErrorSemantico;
import java.util.ArrayList;
import java.util.List;

/**
 * Raíz del AST. Contiene las instrucciones globales: clases, funciones,
 * declaraciones de variables y sentencias sueltas.
 */
public class Programa extends Nodo {

    public final List<Instruccion> instrucciones;

    public Programa(List<Instruccion> instrucciones) {
        super(1, 1);
        this.instrucciones = instrucciones;
    }

    /**
     * Ejecuta el programa: registra clases y funciones, revisa la
     * semántica de todo el código, ejecuta las instrucciones globales en
     * orden y por último invoca void Main().
     */
    public void ejecutar(Contexto ctx) {
        try {
            for (Instruccion i : instrucciones) {
                if (i instanceof Clase) {
                    registrar(ctx, () -> ((Clase) i).registrar(ctx));
                }
            }
            for (Instruccion i : instrucciones) {
                if (i instanceof Funcion) {
                    registrar(ctx, () -> ((Funcion) i).registrar(ctx));
                }
            }
            verificar(ctx);
            for (Instruccion i : instrucciones) {
                if (i instanceof Clase || i instanceof Funcion) {
                    continue;
                }
                try {
                    i.ejecutar(ctx.global);
                } catch (ErrorSemantico e) {
                    ctx.error(e);
                }
            }
            Funcion main = ctx.funciones.get("Main");
            if (main == null) {
                ctx.error(new ErrorSemantico("No se encontró la función void Main(), punto de entrada del programa", 1, 1));
            } else {
                try {
                    if (!main.parametros.isEmpty()) {
                        throw new ErrorSemantico("La función Main no debe recibir parámetros", main.linea, main.columna);
                    }
                    if (main.retorno.base != TipoDato.VOID) {
                        throw new ErrorSemantico("La función Main debe ser de tipo void", main.linea, main.columna);
                    }
                    main.invocar(ctx, null, new ArrayList<>(), main.linea, main.columna);
                } catch (ErrorSemantico e) {
                    ctx.error(e);
                }
            }
        } catch (StackOverflowError e) {
            ctx.errores.add(new ErrorCompi("Semántico",
                    "Desbordamiento de pila: la recursión es demasiado profunda", 0, 0));
            ctx.imprimir("Error semántico: desbordamiento de pila, la recursión es demasiado profunda\n");
        } catch (AbortarEjecucion e) {
            ctx.imprimir(e.getMessage() + "\n");
        }
    }

    /**
     * Análisis semántico previo a la ejecución: revisa todo el programa,
     * incluidas las funciones y clases que nunca se usan.
     */
    private void verificar(Contexto ctx) {
        Ambito global = new Ambito(ctx);
        for (Instruccion i : instrucciones) {
            if (!(i instanceof Clase) && !(i instanceof Funcion)) {
                global.intentar(() -> i.verificar(global));
            }
        }
        for (Instruccion i : instrucciones) {
            if (i instanceof Clase || i instanceof Funcion) {
                i.verificar(global);
            }
        }
    }

    private static void registrar(Contexto ctx, Runnable accion) {
        try {
            accion.run();
        } catch (ErrorSemantico e) {
            ctx.error(e);
        }
    }

    @Override
    public NodoAst ast() {
        NodoAst raiz = new NodoAst("Programa");
        for (Instruccion i : instrucciones) {
            raiz.agregar(i.ast());
        }
        return raiz;
    }
}
