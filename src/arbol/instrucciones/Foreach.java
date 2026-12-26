package arbol.instrucciones;

import arbol.Expresion;
import arbol.Instruccion;
import arbol.NodoAst;
import arbol.Retorno;
import arbol.Senal;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Simbolo;
import entorno.Tipo;
import entorno.TipoDato;
import entorno.Tipos;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.ArrayList;
import java.util.List;

/**
 * Ciclo foreach (Tipo id in lista) { ... }. Si tipo es null se usó var.
 */
public class Foreach extends Instruccion {

    private final Tipo tipo;
    private final String id;
    private final Expresion lista;
    private final Bloque cuerpo;

    public Foreach(Tipo tipo, String id, Expresion lista, Bloque cuerpo, int linea, int columna) {
        super(linea, columna);
        this.tipo = tipo;
        this.id = id;
        this.lista = lista;
        this.cuerpo = cuerpo;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object ejecutar(Entorno env) {
        Valor lv = lista.evaluar(env);
        if (lv.esVoid() || lv.esNulo()) {
            throw new ErrorSemantico("No se puede recorrer con foreach un valor null", linea, columna);
        }
        if (lv.tipo.base != TipoDato.LIST) {
            throw new ErrorSemantico("foreach solo puede recorrer listas y se recibió '" + lv.tipo + "'", linea, columna);
        }
        Tipo t = tipo == null ? lv.tipo.elemento : tipo;
        for (Valor elemento : new ArrayList<>((List<Valor>) lv.valor)) {
            Entorno iteracion = new Entorno(env, env.nombre);
            iteracion.enCiclo = true;
            Simbolo s = new Simbolo(id, "Variable", t,
                    Tipos.convertir(t, elemento, "la variable '" + id + "'", linea, columna),
                    iteracion.nombre, linea, columna);
            iteracion.declarar(s);
            env.ctx.registrarSimbolo(s);
            Object r = cuerpo.ejecutar(iteracion);
            if (r == Senal.BREAK) {
                break;
            }
            if (r instanceof Retorno) {
                return r;
            }
        }
        return null;
    }

    @Override
    public void verificar(Ambito amb) {
        Ambito iteracion = new Ambito(amb);
        iteracion.enCiclo = true;
        iteracion.declarar(id, tipo == null ? Tipo.DESCONOCIDO : tipo);
        amb.intentar(() -> {
            Tipo l = lista.verificar(amb);
            if (l.base == TipoDato.VOID || l.base == TipoDato.NULL) {
                throw new ErrorSemantico("No se puede recorrer con foreach un valor null", linea, columna);
            }
            if (l.base != TipoDato.LIST && !l.esDesconocido()) {
                throw new ErrorSemantico("foreach solo puede recorrer listas y se recibió '" + l + "'", linea, columna);
            }
            if (l.esDesconocido()) {
                return;
            }
            if (tipo == null) {
                iteracion.declarar(id, l.elemento);
            } else {
                Tipos.verificar(tipo, l.elemento, "la variable '" + id + "'", linea, columna);
            }
        });
        cuerpo.verificar(iteracion);
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Foreach: " + (tipo == null ? "var" : tipo.toString()) + " " + id,
                new NodoAst("Lista", lista.ast()), cuerpo.ast());
    }
}
