package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import arbol.instrucciones.Clase;
import arbol.instrucciones.Funcion;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Tipo;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.ArrayList;
import java.util.List;

/**
 * Llamada a una función global: nombre(arg1, arg2, ...). Dentro de un
 * método también puede llamar a otro método de la misma clase.
 */
public class Llamada extends Expresion {

    private final String nombre;
    private final List<Expresion> argumentos;

    public Llamada(String nombre, List<Expresion> argumentos, int linea, int columna) {
        super(linea, columna);
        this.nombre = nombre;
        this.argumentos = argumentos;
    }

    public static List<Valor> evaluarArgumentos(List<Expresion> argumentos, Entorno env) {
        List<Valor> valores = new ArrayList<>();
        for (Expresion e : argumentos) {
            valores.add(e.evaluar(env));
        }
        return valores;
    }

    @Override
    public Valor evaluar(Entorno env) {
        Funcion f = null;
        if (env.instancia != null) {
            Clase clase = env.ctx.clases.get(env.instancia.clase);
            if (clase != null) {
                f = clase.metodos.get(nombre);
            }
        }
        if (f != null) {
            return f.invocar(env.ctx, env.instancia, evaluarArgumentos(argumentos, env), linea, columna);
        }
        f = env.ctx.funciones.get(nombre);
        if (f == null) {
            throw new ErrorSemantico("La función '" + nombre + "' no está definida", linea, columna);
        }
        return f.invocar(env.ctx, null, evaluarArgumentos(argumentos, env), linea, columna);
    }

    public static NodoAst astArgumentos(List<Expresion> argumentos) {
        if (argumentos.isEmpty()) {
            return null;
        }
        NodoAst n = new NodoAst("Argumentos");
        for (Expresion e : argumentos) {
            n.agregar(e.ast());
        }
        return n;
    }

    public static List<Tipo> verificarArgumentos(List<Expresion> argumentos, Ambito amb) {
        List<Tipo> tipos = new ArrayList<>();
        for (Expresion e : argumentos) {
            tipos.add(e.verificar(amb));
        }
        return tipos;
    }

    @Override
    public Tipo verificar(Ambito amb) {
        Clase clase = amb.clase == null ? null : amb.ctx.clases.get(amb.clase);
        Funcion f = clase == null ? null : clase.metodos.get(nombre);
        if (f == null) {
            f = amb.ctx.funciones.get(nombre);
        }
        if (f == null) {
            throw new ErrorSemantico("La función '" + nombre + "' no está definida", linea, columna);
        }
        return f.verificarLlamada(verificarArgumentos(argumentos, amb), linea, columna);
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Llamada: " + nombre, astArgumentos(argumentos));
    }
}
