package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import entorno.Entorno;
import entorno.Tipo;
import entorno.Tipos;
import entorno.Valor;
import java.util.ArrayList;
import java.util.List;

/**
 * Creación de una lista: new List&lt;T&gt;() { e1, e2, ... }.
 */
public class NuevaLista extends Expresion {

    private final Tipo elemento;
    private final List<Expresion> elementos;

    public NuevaLista(Tipo elemento, List<Expresion> elementos, int linea, int columna) {
        super(linea, columna);
        this.elemento = elemento;
        this.elementos = elementos;
    }

    @Override
    public Valor evaluar(Entorno env) {
        env.ctx.validarTipo(elemento, linea, columna);
        List<Valor> lista = new ArrayList<>();
        for (Expresion e : elementos) {
            lista.add(Tipos.convertir(elemento, e.evaluar(env), "un elemento de la lista", e.linea, e.columna));
        }
        return new Valor(Tipo.lista(elemento), lista);
    }

    @Override
    public NodoAst ast() {
        NodoAst n = new NodoAst("Nueva lista: List<" + elemento + ">");
        for (Expresion e : elementos) {
            n.agregar(e.ast());
        }
        return n;
    }
}
