package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import entorno.Ambito;
import entorno.Entorno;

/**
 * Llamada usada como sentencia, por ejemplo "Console.WriteLine(x);" o
 * "miFuncion();". El valor devuelto se descarta.
 */
public class SentenciaExpresion extends Instruccion {

    private final Expresion expresion;

    public SentenciaExpresion(Expresion expresion, int linea, int columna) {
        super(linea, columna);
        this.expresion = expresion;
    }

    @Override
    public Object ejecutar(Entorno env) {
        expresion.evaluar(env);
        return null;
    }

    @Override
    public void verificar(Ambito amb) {
        expresion.verificar(amb);
    }

    @Override
    public NodoAst ast() {
        return expresion.ast();
    }
}
