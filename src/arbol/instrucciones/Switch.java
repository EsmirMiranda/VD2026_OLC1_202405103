package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import arbol.Senal;
import arbol.expresiones.Operacion;
import entorno.Entorno;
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

    @Override
    public NodoAst ast() {
        NodoAst n = new NodoAst("Switch", new NodoAst("Expresión", expresion.ast()));
        for (Caso c : casos) {
            n.agregar(c.ast());
        }
        return n;
    }
}
