package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Tipo;
import entorno.Valor;

/**
 * Valor literal: 10, 2.5, "hola", 'a', true, false o null.
 */
public class Literal extends Expresion {

    private final Valor valor;
    private final String texto;

    public Literal(Valor valor, String texto, int linea, int columna) {
        super(linea, columna);
        this.valor = valor;
        this.texto = texto;
    }

    @Override
    public Valor evaluar(Entorno env) {
        return valor;
    }

    @Override
    public Tipo verificar(Ambito amb) {
        return valor.tipo;
    }

    public boolean esVerdadero() {
        return Boolean.TRUE.equals(valor.valor);
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Literal: " + texto);
    }
}
