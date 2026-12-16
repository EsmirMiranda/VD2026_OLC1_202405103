package arbol.instrucciones;

import arbol.Instruccion;
import arbol.NodoAst;
import entorno.Contexto;
import entorno.Entorno;
import entorno.Instancia;
import entorno.Simbolo;
import entorno.Tipo;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Declaración de una clase con atributos y métodos.
 */
public class Clase extends Instruccion {

    public final String nombre;
    public final List<Parametro> atributos;
    public final List<Funcion> listaMetodos;
    public final Map<String, Funcion> metodos = new LinkedHashMap<>();

    public Clase(String nombre, List<Parametro> atributos, List<Funcion> listaMetodos, int linea, int columna) {
        super(linea, columna);
        this.nombre = nombre;
        this.atributos = atributos;
        this.listaMetodos = listaMetodos;
        for (Funcion f : listaMetodos) {
            f.clase = nombre;
        }
    }

    @Override
    public Object ejecutar(Entorno env) {
        return null;
    }

    public void registrar(Contexto ctx) {
        if (ctx.clases.containsKey(nombre)) {
            throw new ErrorSemantico("La clase '" + nombre + "' ya fue declarada", linea, columna);
        }
        if (atributos.isEmpty()) {
            throw new ErrorSemantico("La clase '" + nombre + "' debe tener al menos un atributo", linea, columna);
        }
        Set<String> nombres = new HashSet<>();
        for (Parametro a : atributos) {
            if (!nombres.add(a.id)) {
                throw new ErrorSemantico("El atributo '" + a.id + "' está repetido en la clase '" + nombre + "'",
                        a.linea, a.columna);
            }
        }
        for (Funcion f : listaMetodos) {
            if (metodos.containsKey(f.nombre) || nombres.contains(f.nombre)) {
                throw new ErrorSemantico("El nombre '" + f.nombre + "' está repetido en la clase '" + nombre + "'",
                        f.linea, f.columna);
            }
            f.validarParametros();
            metodos.put(f.nombre, f);
        }
        ctx.clases.put(nombre, this);
        ctx.registrarSimbolo(new Simbolo(nombre, "Clase", Tipo.clase(nombre), null, "Global", linea, columna));
        for (Parametro a : atributos) {
            ctx.registrarSimbolo(new Simbolo(a.id, "Atributo", a.tipo, null, nombre, a.linea, a.columna));
        }
        for (Funcion f : listaMetodos) {
            ctx.registrarSimbolo(new Simbolo(f.nombre, "Método", f.retorno, null, nombre, f.linea, f.columna));
        }
    }

    public Instancia crearInstancia(Contexto ctx) {
        Instancia ins = new Instancia(nombre);
        for (Parametro a : atributos) {
            ctx.validarTipo(a.tipo, a.linea, a.columna);
            ins.atributos.put(a.id, new Simbolo(a.id, "Atributo", a.tipo, Valor.porDefecto(a.tipo), nombre,
                    a.linea, a.columna));
        }
        return ins;
    }

    @Override
    public NodoAst ast() {
        NodoAst n = new NodoAst("Clase: " + nombre);
        for (Parametro a : atributos) {
            n.agregar(new NodoAst("Atributo: " + a.tipo + " " + a.id));
        }
        for (Funcion f : listaMetodos) {
            n.agregar(f.ast());
        }
        return n;
    }
}
