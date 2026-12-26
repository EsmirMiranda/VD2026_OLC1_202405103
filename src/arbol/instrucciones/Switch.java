package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import arbol.Senal;
import arbol.expresiones.Literal;
import arbol.expresiones.Operacion;
import arbol.expresiones.Unaria;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Tipo;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.ArrayList;
import java.util.List;

/**
 * Sentencia switch-case. No hay paso automático al siguiente caso.
 */
public class Switch extends Instruccion {

    private final Expresion expresion;
    private final List<Caso> casos;

    public Switch(Expresion expresion, List<Caso> casos, int linea, int columna) {
        super(linea, columna);
        this.expresion = expresion;
        this.casos = casos;
    }

    @Override
    public Object ejecutar(Entorno env) {
        Valor v = expresion.evaluar(env);
        Caso elegido = null;
        Caso porDefecto = null;
        List<Valor> vistos = new ArrayList<>();
        for (Caso c : casos) {
            if (c.valor == null) {
                if (porDefecto != null) {
                    throw new ErrorSemantico("El switch tiene más de un default", c.linea, c.columna);
                }
                porDefecto = c;
                continue;
            }
            verificarLiteral(c);
            Valor cv = c.valor.evaluar(env);
            for (Valor visto : vistos) {
                if ((Boolean) Operacion.calcular("==", visto, cv, c.linea, c.columna).valor) {
                    throw new ErrorSemantico("El valor del case está repetido en el switch", c.linea, c.columna);
                }
            }
            vistos.add(cv);
            if (elegido == null && (Boolean) Operacion.calcular("==", v, cv, c.linea, c.columna).valor) {
                elegido = c;
            }
        }
        if (elegido == null) {
            elegido = porDefecto;
        }
        if (elegido == null) {
            return null;
        }
        Entorno local = new Entorno(env, env.nombre);
        local.enSwitch = true;
        Object r = Bloque.ejecutarLista(elegido.instrucciones, local);
        return r == Senal.BREAK ? null : r;
    }

    private static void verificarLiteral(Caso c) {
        boolean literal = c.valor instanceof Literal
                || c.valor instanceof Unaria && ((Unaria) c.valor).esLiteralNegativo();
        if (!literal) {
            throw new ErrorSemantico("El valor de un case debe ser un literal", c.linea, c.columna);
        }
    }

    @Override
    public void verificar(Ambito amb) {
        Tipo[] tipo = {Tipo.DESCONOCIDO};
        amb.intentar(() -> tipo[0] = expresion.verificar(amb));
        List<Valor> vistos = new ArrayList<>();
        boolean hayDefault = false;
        for (Caso c : casos) {
            if (c.valor != null) {
                amb.intentar(() -> verificarValor(c, tipo[0], vistos, amb));
            } else if (hayDefault) {
                amb.ctx.errorPrevio(new ErrorSemantico("El switch tiene más de un default", c.linea, c.columna));
            } else {
                hayDefault = true;
            }
            Ambito local = new Ambito(amb);
            local.enSwitch = true;
            Bloque.verificarLista(c.instrucciones, local);
            if (!Bloque.terminaLista(c.instrucciones)) {
                amb.ctx.errorPrevio(new ErrorSemantico("El " + (c.valor == null ? "default" : "case")
                        + " debe finalizar con break o con otra transferencia válida, como return", c.linea, c.columna));
            }
        }
    }

    /** Revisa que el valor de un case sea un literal compatible con el switch y no se repita. */
    private static void verificarValor(Caso c, Tipo tipo, List<Valor> vistos, Ambito amb) {
        verificarLiteral(c);
        Tipo t = c.valor.verificar(amb);
        Operacion.tipoResultado("==", tipo, t, c.linea, c.columna);
        Valor v = c.valor.evaluar(null); // Un literal no necesita entorno.
        for (Valor visto : vistos) {
            if ((Boolean) Operacion.calcular("==", visto, v, c.linea, c.columna).valor) {
                throw new ErrorSemantico("El valor del case está repetido en el switch", c.linea, c.columna);
            }
        }
        vistos.add(v);
    }

    @Override
    public boolean termina() {
        boolean hayDefault = false;
        for (Caso c : casos) {
            hayDefault |= c.valor == null;
            if (Bloque.contieneBreak(c.instrucciones) || !Bloque.terminaLista(c.instrucciones)) {
                return false;
            }
        }
        return hayDefault;
    }

    @Override
    public NodoAst ast() {
        NodoAst n = new NodoAst("Switch", new NodoAst("Expresión", expresion.ast()));
        for (Caso c : casos) {
            n.agregar(c.ast());
        }
        return n;
    }
}
