package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import arbol.instrucciones.Clase;
import arbol.instrucciones.Parametro;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Instancia;
import entorno.Simbolo;
import entorno.Tipo;
import entorno.Tipos;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.List;

/**
 * Creación de una instancia: new Clase() { Atributo = valor, ... }.
 */
public class NuevoObjeto extends Expresion {

    private final String clase;
    private final List<String> atributos;
    private final List<Expresion> valores;

    public NuevoObjeto(String clase, List<String> atributos, List<Expresion> valores, int linea, int columna) {
        super(linea, columna);
        this.clase = clase;
        this.atributos = atributos;
        this.valores = valores;
    }

    @Override
    public Valor evaluar(Entorno env) {
        Clase def = env.ctx.clases.get(clase);
        if (def == null) {
            throw new ErrorSemantico("La clase '" + clase + "' no fue definida", linea, columna);
        }
        Instancia ins = def.crearInstancia(env.ctx);
        for (int i = 0; i < atributos.size(); i++) {
            String nombre = atributos.get(i);
            Simbolo s = ins.atributos.get(nombre);
            if (s == null) {
                throw new ErrorSemantico("La clase '" + clase + "' no tiene un atributo llamado '" + nombre + "'",
                        linea, columna);
            }
            Expresion e = valores.get(i);
            s.valor = Tipos.convertir(s.tipo, e.evaluar(env), "el atributo '" + nombre + "'", e.linea, e.columna);
        }
        return new Valor(Tipo.clase(clase), ins);
    }

    @Override
    public Tipo verificar(Ambito amb) {
        Clase def = amb.ctx.clases.get(clase);
        if (def == null) {
            throw new ErrorSemantico("La clase '" + clase + "' no fue definida", linea, columna);
        }
        for (int i = 0; i < atributos.size(); i++) {
            String nombre = atributos.get(i);
            Parametro p = def.atributo(nombre);
            if (p == null) {
                throw new ErrorSemantico("La clase '" + clase + "' no tiene un atributo llamado '" + nombre + "'",
                        linea, columna);
            }
            Expresion e = valores.get(i);
            Tipos.verificar(p.tipo, e.verificar(amb), "el atributo '" + nombre + "'", e.linea, e.columna);
        }
        return Tipo.clase(clase);
    }

    @Override
    public NodoAst ast() {
        NodoAst n = new NodoAst("Nuevo objeto: " + clase);
        for (int i = 0; i < atributos.size(); i++) {
            n.agregar(new NodoAst("Atributo: " + atributos.get(i), valores.get(i).ast()));
        }
        return n;
    }
}
