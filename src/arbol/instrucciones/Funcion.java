package arbol.instrucciones;

import arbol.Instruccion;
import arbol.NodoAst;
import arbol.Retorno;
import entorno.Ambito;
import entorno.Contexto;
import entorno.Entorno;
import entorno.Instancia;
import entorno.Simbolo;
import entorno.Tipo;
import entorno.TipoDato;
import entorno.Tipos;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Declaración de una función global o de un método de clase.
 */
public class Funcion extends Instruccion {

    public final Tipo retorno;
    public final String nombre;
    public final List<Parametro> parametros;
    public final Bloque cuerpo;
    /** Nombre de la clase si es un método; null si es una función global. */
    public String clase;

    public Funcion(Tipo retorno, String nombre, List<Parametro> parametros, Bloque cuerpo, int linea, int columna) {
        super(linea, columna);
        this.retorno = retorno;
        this.nombre = nombre;
        this.parametros = parametros;
        this.cuerpo = cuerpo;
    }

    /** Las funciones se registran antes de ejecutar; aquí no se hace nada. */
    @Override
    public Object ejecutar(Entorno env) {
        return null;
    }

    /** Registra la función global en el contexto. */
    public void registrar(Contexto ctx) {
        if (ctx.funciones.containsKey(nombre)) {
            throw new ErrorSemantico("La función '" + nombre + "' ya fue declarada (no se permite sobrecarga)",
                    linea, columna);
        }
        if (ctx.clases.containsKey(nombre)) {
            throw new ErrorSemantico("El nombre '" + nombre + "' ya está en uso por una clase", linea, columna);
        }
        validarParametros();
        ctx.funciones.put(nombre, this);
        ctx.registrarSimbolo(new Simbolo(nombre, "Función", retorno, null, "Global", linea, columna));
    }

    public void validarParametros() {
        Set<String> nombres = new HashSet<>();
        for (Parametro p : parametros) {
            if (!nombres.add(p.id)) {
                throw new ErrorSemantico("El parámetro '" + p.id + "' está repetido en '" + nombre + "'",
                        p.linea, p.columna);
            }
        }
    }

    private String nombreAmbito() {
        return clase == null ? nombre : clase + "." + nombre;
    }

    /**
     * Ejecuta la función con los argumentos ya evaluados.
     *
     * @param instancia instancia sobre la que se ejecuta un método, o null
     */
    public Valor invocar(Contexto ctx, Instancia instancia, List<Valor> argumentos, int linea, int columna) {
        if (argumentos.size() != parametros.size()) {
            throw new ErrorSemantico("La función '" + nombreAmbito() + "' espera " + parametros.size()
                    + " argumento(s) y recibió " + argumentos.size(), linea, columna);
        }
        Entorno base = ctx.global;
        if (instancia != null) {
            base = new Entorno(ctx.global, "Clase " + instancia.clase, instancia.atributos);
        }
        Entorno env = new Entorno(base, nombreAmbito());
        env.enCiclo = false;
        env.enSwitch = false;
        env.enFuncion = true;
        env.tipoRetorno = retorno;
        env.instancia = instancia;
        for (int i = 0; i < parametros.size(); i++) {
            Parametro p = parametros.get(i);
            ctx.validarTipo(p.tipo, p.linea, p.columna);
            Valor v = Tipos.convertir(p.tipo, argumentos.get(i),
                    "el parámetro '" + p.id + "' de '" + nombreAmbito() + "'", linea, columna);
            Simbolo s = new Simbolo(p.id, "Parámetro", p.tipo, v, env.nombre, p.linea, p.columna);
            env.declarar(s);
            ctx.registrarSimbolo(s);
        }
        // El cuerpo comparte ámbito con los parámetros: una variable local no puede repetir su nombre.
        Object r = Bloque.ejecutarLista(cuerpo.instrucciones, env);
        if (r instanceof Retorno) {
            Retorno ret = (Retorno) r;
            if (retorno.base == TipoDato.VOID) {
                if (ret.valor != null) {
                    throw new ErrorSemantico("La función void '" + nombreAmbito() + "' no puede retornar un valor",
                            ret.linea, ret.columna);
                }
                return Valor.VOID;
            }
            if (ret.valor == null) {
                throw new ErrorSemantico("La función '" + nombreAmbito() + "' debe retornar un valor de tipo '"
                        + retorno + "'", ret.linea, ret.columna);
            }
            return Tipos.convertir(retorno, ret.valor, "el retorno de '" + nombreAmbito() + "'", ret.linea, ret.columna);
        }
        if (retorno.base != TipoDato.VOID) {
            throw new ErrorSemantico("La función '" + nombreAmbito() + "' terminó sin retornar un valor de tipo '"
                    + retorno + "'", this.linea, this.columna);
        }
        return Valor.VOID;
    }

    /** Revisa la cantidad y los tipos de los argumentos de una llamada y devuelve el tipo de retorno. */
    public Tipo verificarLlamada(List<Tipo> argumentos, int linea, int columna) {
        if (argumentos.size() != parametros.size()) {
            throw new ErrorSemantico("La función '" + nombreAmbito() + "' espera " + parametros.size()
                    + " argumento(s) y recibió " + argumentos.size(), linea, columna);
        }
        for (int i = 0; i < parametros.size(); i++) {
            Parametro p = parametros.get(i);
            Tipos.verificar(p.tipo, argumentos.get(i),
                    "el parámetro '" + p.id + "' de '" + nombreAmbito() + "'", linea, columna);
        }
        return retorno;
    }

    /** Revisa el cuerpo de la función, aunque nunca se llame. */
    @Override
    public void verificar(Ambito amb) {
        Ambito local = new Ambito(amb);
        local.funcion = nombreAmbito();
        local.tipoRetorno = retorno;
        amb.intentar(() -> amb.ctx.validarTipo(retorno, linea, columna));
        for (Parametro p : parametros) {
            amb.intentar(() -> amb.ctx.validarTipo(p.tipo, p.linea, p.columna));
            local.declarar(p.id, p.tipo);
        }
        Bloque.verificarLista(cuerpo.instrucciones, local);
        if (retorno.base != TipoDato.VOID && !cuerpo.termina()) {
            amb.ctx.errorPrevio(new ErrorSemantico("La función '" + nombreAmbito()
                    + "' no retorna un valor de tipo '" + retorno + "' en todos sus caminos", linea, columna));
        }
    }

    @Override
    public NodoAst ast() {
        NodoAst n = new NodoAst((clase == null ? "Función: " : "Método: ") + nombre + " (" + retorno + ")");
        if (!parametros.isEmpty()) {
            NodoAst ps = new NodoAst("Parámetros");
            for (Parametro p : parametros) {
                ps.agregar(new NodoAst("Parámetro: " + p.tipo + " " + p.id));
            }
            n.agregar(ps);
        }
        for (Instruccion i : cuerpo.instrucciones) {
            n.agregar(i.ast());
        }
        return n;
    }
}
