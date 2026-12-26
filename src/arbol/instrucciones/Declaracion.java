package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import entorno.Ambito;
import entorno.Contexto;
import entorno.Entorno;
import entorno.Simbolo;
import entorno.Tipo;
import entorno.TipoDato;
import entorno.Tipos;
import entorno.Valor;
import errores.ErrorSemantico;

/**
 * Declaración de variable: "Tipo id;", "Tipo id = expr;" o "var id = expr;".
 * Si tipo es null se trata de una declaración con var.
 */
public class Declaracion extends Instruccion {

    private final Tipo tipo;
    private final String id;
    private final Expresion valor;

    public Declaracion(Tipo tipo, String id, Expresion valor, int linea, int columna) {
        super(linea, columna);
        this.tipo = tipo;
        this.id = id;
        this.valor = valor;
    }

    @Override
    public Object ejecutar(Entorno env) {
        Contexto ctx = env.ctx;
        if (env.existeLocal(id)) {
            throw new ErrorSemantico("La variable '" + id + "' ya fue declarada en este ámbito", linea, columna);
        }
        if (env.esGlobal() && (ctx.funciones.containsKey(id) || ctx.clases.containsKey(id))) {
            throw new ErrorSemantico("El nombre '" + id + "' ya está en uso por una función o clase", linea, columna);
        }
        if (tipo == null) {
            Valor v = valor.evaluar(env);
            if (v.esVoid()) {
                throw new ErrorSemantico("No se puede inferir el tipo de '" + id + "': la expresión no devuelve valor",
                        linea, columna);
            }
            if (v.tipo.base == TipoDato.NULL) {
                throw new ErrorSemantico("No se puede inferir el tipo de '" + id + "' a partir de null", linea, columna);
            }
            declarar(env, v.tipo, v);
            return null;
        }
        ctx.validarTipo(tipo, linea, columna);
        if (valor == null) {
            declarar(env, tipo, Valor.porDefecto(tipo));
            return null;
        }
        try {
            declarar(env, tipo, Tipos.convertir(tipo, valor.evaluar(env), "la variable '" + id + "'", linea, columna));
        } catch (ErrorSemantico e) {
            // La variable queda declarada con su valor por defecto para evitar errores en cascada.
            declarar(env, tipo, Valor.porDefecto(tipo));
            throw e;
        }
        return null;
    }

    private void declarar(Entorno env, Tipo t, Valor v) {
        Simbolo s = new Simbolo(id, "Variable", t, v, env.nombre, linea, columna);
        env.declarar(s);
        env.ctx.registrarSimbolo(s);
    }

    @Override
    public void verificar(Ambito amb) {
        if (amb.existeLocal(id)) {
            throw new ErrorSemantico("La variable '" + id + "' ya fue declarada en este ámbito", linea, columna);
        }
        if (amb.esGlobal() && (amb.ctx.funciones.containsKey(id) || amb.ctx.clases.containsKey(id))) {
            throw new ErrorSemantico("El nombre '" + id + "' ya está en uso por una función o clase", linea, columna);
        }
        // Mientras no se conozca su tipo, la variable existe para no reportar errores en cascada.
        amb.declarar(id, Tipo.DESCONOCIDO);
        if (tipo == null) {
            Tipo t = valor.verificar(amb);
            if (t.base == TipoDato.VOID) {
                throw new ErrorSemantico("No se puede inferir el tipo de '" + id + "': la expresión no devuelve valor",
                        linea, columna);
            }
            if (t.base == TipoDato.NULL) {
                throw new ErrorSemantico("No se puede inferir el tipo de '" + id + "' a partir de null", linea, columna);
            }
            amb.declarar(id, t);
            return;
        }
        amb.ctx.validarTipo(tipo, linea, columna);
        try {
            if (valor != null) {
                Tipos.verificar(tipo, valor.verificar(amb), "la variable '" + id + "'", linea, columna);
            }
        } finally {
            amb.declarar(id, tipo);
        }
    }

    @Override
    public NodoAst ast() {
        NodoAst n = new NodoAst("Declaración: " + (tipo == null ? "var" : tipo.toString()) + " " + id);
        if (valor != null) {
            n.agregar(valor.ast());
        }
        return n;
    }
}
