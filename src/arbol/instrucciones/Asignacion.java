package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import arbol.expresiones.AccesoAtributo;
import arbol.expresiones.AccesoIndice;
import arbol.expresiones.Identificador;
import arbol.expresiones.Operacion;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Simbolo;
import entorno.Tipo;
import entorno.Tipos;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.List;

/**
 * Asignación: destino = expr, destino += expr, destino -= expr, destino++ y
 * destino--. El destino puede ser una variable, un elemento de lista o un
 * atributo.
 */
public class Asignacion extends Instruccion {

    private final Expresion destino;
    /** "=", "+=" o "-=". */
    private final String operador;
    private final Expresion valor;
    /** Texto que se muestra en el AST (por ejemplo "++"). */
    private final String simbolo;

    public Asignacion(Expresion destino, String operador, Expresion valor, String simbolo, int linea, int columna) {
        super(linea, columna);
        this.destino = destino;
        this.operador = operador;
        this.valor = valor;
        this.simbolo = simbolo;
    }

    private Valor combinar(Valor actual, Valor nuevo) {
        if (operador.equals("=")) {
            return nuevo;
        }
        return Operacion.calcular(operador.substring(0, 1), actual, nuevo, linea, columna);
    }

    @Override
    public Object ejecutar(Entorno env) {
        if (destino instanceof Identificador) {
            Identificador id = (Identificador) destino;
            Simbolo s = id.simbolo(env);
            Valor nuevo = valor.evaluar(env);
            s.valor = Tipos.convertir(s.tipo, combinar(s.valor, nuevo), "la variable '" + id.id + "'", linea, columna);
            return null;
        }
        if (destino instanceof AccesoIndice) {
            AccesoIndice ai = (AccesoIndice) destino;
            Valor lv = ai.lista.evaluar(env);
            List<Valor> lista = ai.obtenerLista(lv);
            int idx = ai.obtenerIndice(env, lista);
            Valor nuevo = valor.evaluar(env);
            lista.set(idx, Tipos.convertir(lv.tipo.elemento, combinar(lista.get(idx), nuevo),
                    "un elemento de la lista", linea, columna));
            return null;
        }
        if (destino instanceof AccesoAtributo) {
            AccesoAtributo aa = (AccesoAtributo) destino;
            Simbolo s = aa.atributo(aa.objeto.evaluar(env));
            Valor nuevo = valor.evaluar(env);
            s.valor = Tipos.convertir(s.tipo, combinar(s.valor, nuevo), "el atributo '" + aa.nombre + "'", linea, columna);
            return null;
        }
        throw new ErrorSemantico("El lado izquierdo de la asignación no es una variable, atributo ni elemento de lista",
                linea, columna);
    }

    @Override
    public void verificar(Ambito amb) {
        Tipo t;
        String contexto;
        if (destino instanceof Identificador) {
            t = destino.verificar(amb);
            contexto = "la variable '" + ((Identificador) destino).id + "'";
        } else if (destino instanceof AccesoIndice) {
            t = destino.verificar(amb);
            contexto = "un elemento de la lista";
        } else if (destino instanceof AccesoAtributo) {
            AccesoAtributo aa = (AccesoAtributo) destino;
            t = aa.tipoAtributo(aa.objeto.verificar(amb), amb);
            contexto = "el atributo '" + aa.nombre + "'";
        } else {
            throw new ErrorSemantico("El lado izquierdo de la asignación no es una variable, atributo ni elemento de lista",
                    linea, columna);
        }
        Tipo nuevo = valor.verificar(amb);
        if (!operador.equals("=")) {
            nuevo = Operacion.tipoResultado(operador.substring(0, 1), t, nuevo, linea, columna);
        }
        Tipos.verificar(t, nuevo, contexto, linea, columna);
    }

    @Override
    public NodoAst ast() {
        if (simbolo.equals("++") || simbolo.equals("--")) {
            return new NodoAst("Asignación: " + simbolo, destino.ast());
        }
        return new NodoAst("Asignación: " + simbolo, destino.ast(), valor.ast());
    }
}
