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
import entorno.TipoDato;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.List;

/**
 * Acceso con punto: objeto.atributo o lista.Count.
 */
public class AccesoAtributo extends Expresion {

    public final Expresion objeto;
    public final String nombre;

    public AccesoAtributo(Expresion objeto, String nombre, int linea, int columna) {
        super(linea, columna);
        this.objeto = objeto;
        this.nombre = nombre;
    }

    /** Devuelve el símbolo del atributo de una instancia ya evaluada. */
    public Simbolo atributo(Valor o) {
        if (o.esVoid() || o.esNulo()) {
            throw new ErrorSemantico("No se puede acceder al atributo '" + nombre + "' de un valor null", linea, columna);
        }
        if (o.tipo.base != TipoDato.CLASS) {
            throw new ErrorSemantico("El tipo '" + o.tipo + "' no tiene un atributo llamado '" + nombre + "'", linea, columna);
        }
        Instancia ins = (Instancia) o.valor;
        Simbolo s = ins.atributos.get(nombre);
        if (s == null) {
            throw new ErrorSemantico("La clase '" + ins.clase + "' no tiene un atributo llamado '" + nombre + "'",
                    linea, columna);
        }
        return s;
    }

    @Override
    public Valor evaluar(Entorno env) {
        Valor o = objeto.evaluar(env);
        if (!o.esVoid() && !o.esNulo() && o.tipo.base == TipoDato.LIST && nombre.equals("Count")) {
            return Valor.entero(((List<?>) o.valor).size());
        }
        return atributo(o).valor;
    }

    /** Tipo del atributo cuando el objeto es de una clase. */
    public Tipo tipoAtributo(Tipo o, Ambito amb) {
        if (o.esDesconocido()) {
            return o;
        }
        if (o.base == TipoDato.VOID || o.base == TipoDato.NULL) {
            throw new ErrorSemantico("No se puede acceder al atributo '" + nombre + "' de un valor null", linea, columna);
        }
        if (o.base != TipoDato.CLASS) {
            throw new ErrorSemantico("El tipo '" + o + "' no tiene un atributo llamado '" + nombre + "'", linea, columna);
        }
        Clase clase = amb.ctx.clases.get(o.nombreClase);
        if (clase == null) {
            return Tipo.DESCONOCIDO;
        }
        Parametro atributo = clase.atributo(nombre);
        if (atributo == null) {
            throw new ErrorSemantico("La clase '" + clase.nombre + "' no tiene un atributo llamado '" + nombre + "'",
                    linea, columna);
        }
        return atributo.tipo;
    }

    @Override
    public Tipo verificar(Ambito amb) {
        Tipo o = objeto.verificar(amb);
        if (o.base == TipoDato.LIST && nombre.equals("Count")) {
            return Tipo.INT;
        }
        return tipoAtributo(o, amb);
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Acceso: ." + nombre, objeto.ast());
    }
}
