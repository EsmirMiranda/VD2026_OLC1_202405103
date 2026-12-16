package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import java.util.List;

/**
 * Un case (o default si valor es null) dentro de un switch.
 */
public class Caso {

    public final Expresion valor;
    public final List<Instruccion> instrucciones;
    public final int linea;
    public final int columna;

    public Caso(Expresion valor, List<Instruccion> instrucciones, int linea, int columna) {
        this.valor = valor;
        this.instrucciones = instrucciones;
        this.linea = linea;
        this.columna = columna;
    }

    public NodoAst ast() {
        NodoAst n = new NodoAst(valor == null ? "Default" : "Case");
        if (valor != null) {
            n.agregar(valor.ast());
        }
        for (Instruccion i : instrucciones) {
            n.agregar(i.ast());
        }
        return n;
    }
}
