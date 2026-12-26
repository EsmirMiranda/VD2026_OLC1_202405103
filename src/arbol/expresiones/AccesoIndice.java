package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Tipo;
import entorno.TipoDato;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.List;

/**
 * Acceso a un elemento de una lista: lista[indice].
 */
public class AccesoIndice extends Expresion {

    public final Expresion lista;
    public final Expresion indice;

    public AccesoIndice(Expresion lista, Expresion indice, int linea, int columna) {
        super(linea, columna);
        this.lista = lista;
        this.indice = indice;
    }

    @SuppressWarnings("unchecked")
    public List<Valor> obtenerLista(Valor v) {
        if (v.esVoid() || v.esNulo()) {
            throw new ErrorSemantico("No se puede acceder por índice a un valor null", linea, columna);
        }
        if (v.tipo.base != TipoDato.LIST) {
            throw new ErrorSemantico("El tipo '" + v.tipo + "' no permite acceso por índice", linea, columna);
        }
        return (List<Valor>) v.valor;
    }

    public int obtenerIndice(Entorno env, List<Valor> l) {
        Valor i = indice.evaluar(env);
        if (i.esVoid() || i.tipo.base != TipoDato.INT) {
            throw new ErrorSemantico("El índice de una lista debe ser de tipo int y se recibió '" + i.tipo + "'",
                    linea, columna);
        }
        int idx = (Integer) i.valor;
        if (idx < 0 || idx >= l.size()) {
            throw new ErrorSemantico("Índice fuera de rango: " + idx + " (la lista tiene " + l.size() + " elementos)",
                    linea, columna);
        }
        return idx;
    }

    @Override
    public Valor evaluar(Entorno env) {
        List<Valor> l = obtenerLista(lista.evaluar(env));
        return l.get(obtenerIndice(env, l));
    }

    @Override
    public Tipo verificar(Ambito amb) {
        Tipo l = lista.verificar(amb);
        Tipo i = indice.verificar(amb);
        if (l.base == TipoDato.VOID || l.base == TipoDato.NULL) {
            throw new ErrorSemantico("No se puede acceder por índice a un valor null", linea, columna);
        }
        if (l.base != TipoDato.LIST && !l.esDesconocido()) {
            throw new ErrorSemantico("El tipo '" + l + "' no permite acceso por índice", linea, columna);
        }
        if (i.base != TipoDato.INT && !i.esDesconocido()) {
            throw new ErrorSemantico("El índice de una lista debe ser de tipo int y se recibió '" + i + "'",
                    linea, columna);
        }
        return l.esDesconocido() ? l : l.elemento;
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Acceso: [ ]", lista.ast(), indice.ast());
    }
}
