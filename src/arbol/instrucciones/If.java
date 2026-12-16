package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import entorno.Entorno;

/**
 * Sentencia if / else if / else. sino puede ser otro If, un Bloque o null.
 */
public class If extends Instruccion {

    private final Expresion condicion;
    private final Bloque entonces;
    private final Instruccion sino;

    public If(Expresion condicion, Bloque entonces, Instruccion sino, int linea, int columna) {
        super(linea, columna);
        this.condicion = condicion;
        this.entonces = entonces;
        this.sino = sino;
    }

    @Override
    public Object ejecutar(Entorno env) {
        if (Condiciones.evaluar(condicion, env, "if")) {
            return entonces.ejecutar(env);
        }
        if (sino != null) {
            return sino.ejecutar(env);
        }
        return null;
    }

    @Override
    public NodoAst ast() {
        NodoAst n = new NodoAst("If");
        n.agregar(new NodoAst("Condición", condicion.ast()));
        n.agregar(new NodoAst("Entonces", entonces.ast()));
        if (sino != null) {
            n.agregar(new NodoAst("Else", sino.ast()));
        }
        return n;
    }
}
