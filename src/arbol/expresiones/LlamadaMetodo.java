package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import arbol.instrucciones.Clase;
import arbol.instrucciones.Funcion;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Instancia;
import entorno.Tipo;
import entorno.TipoDato;
import entorno.Tipos;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.List;

/**
 * Llamada a un método sobre una expresión: x.GetType(), lista.Add(v),
 * lista.IndexOf(v) u objeto.metodo(args).
 */
public class LlamadaMetodo extends Expresion {

    private final Expresion objeto;
    private final String nombre;
    private final List<Expresion> argumentos;

    public LlamadaMetodo(Expresion objeto, String nombre, List<Expresion> argumentos, int linea, int columna) {
        super(linea, columna);
        this.objeto = objeto;
        this.nombre = nombre;
        this.argumentos = argumentos;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Valor evaluar(Entorno env) {
        Valor o = objeto.evaluar(env);
        List<Valor> args = Llamada.evaluarArgumentos(argumentos, env);
        if (o.esVoid()) {
            throw new ErrorSemantico("No se puede invocar '" + nombre + "' sobre una expresión sin valor", linea, columna);
        }
        if (nombre.equals("GetType")) {
            verificarCantidad(args, 0);
            if (o.esNulo()) {
                throw new ErrorSemantico("No se puede obtener el tipo de un valor null", linea, columna);
            }
            return Valor.cadena(o.tipo.toString());
        }
        if (o.esNulo()) {
            throw new ErrorSemantico("No se puede invocar el método '" + nombre + "' sobre un valor null", linea, columna);
        }
        if (o.tipo.base == TipoDato.LIST) {
            List<Valor> lista = (List<Valor>) o.valor;
            switch (nombre) {
                case "Add":
                    verificarCantidad(args, 1);
                    lista.add(Tipos.convertir(o.tipo.elemento, args.get(0), "un elemento de la lista", linea, columna));
                    return Valor.VOID;
                case "IndexOf":
                    verificarCantidad(args, 1);
                    for (int i = 0; i < lista.size(); i++) {
                        if ((Boolean) Operacion.calcular("==", lista.get(i), args.get(0), linea, columna).valor) {
                            return Valor.entero(i);
                        }
                    }
                    return Valor.entero(-1);
                default:
                    throw new ErrorSemantico("Las listas no tienen un método llamado '" + nombre + "'", linea, columna);
            }
        }
        if (o.tipo.base == TipoDato.CLASS) {
            Instancia ins = (Instancia) o.valor;
            Clase clase = env.ctx.clases.get(ins.clase);
            Funcion metodo = clase == null ? null : clase.metodos.get(nombre);
            if (metodo == null) {
                throw new ErrorSemantico("La clase '" + ins.clase + "' no tiene un método llamado '" + nombre + "'",
                        linea, columna);
            }
            return metodo.invocar(env.ctx, ins, args, linea, columna);
        }
        throw new ErrorSemantico("El tipo '" + o.tipo + "' no tiene un método llamado '" + nombre + "'", linea, columna);
    }

    private void verificarCantidad(List<?> args, int cantidad) {
        if (args.size() != cantidad) {
            throw new ErrorSemantico("El método '" + nombre + "' recibe " + cantidad + " argumento(s) y se enviaron "
                    + args.size(), linea, columna);
        }
    }

    @Override
    public Tipo verificar(Ambito amb) {
        Tipo o = objeto.verificar(amb);
        List<Tipo> args = Llamada.verificarArgumentos(argumentos, amb);
        if (o.base == TipoDato.VOID) {
            throw new ErrorSemantico("No se puede invocar '" + nombre + "' sobre una expresión sin valor", linea, columna);
        }
        if (o.base == TipoDato.NULL) {
            throw new ErrorSemantico("No se puede invocar el método '" + nombre + "' sobre un valor null", linea, columna);
        }
        if (nombre.equals("GetType")) {
            verificarCantidad(args, 0);
            return Tipo.STRING;
        }
        if (o.esDesconocido()) {
            return Tipo.DESCONOCIDO;
        }
        if (o.base == TipoDato.LIST) {
            switch (nombre) {
                case "Add":
                    verificarCantidad(args, 1);
                    Tipos.verificar(o.elemento, args.get(0), "un elemento de la lista", linea, columna);
                    return Tipo.VOID;
                case "IndexOf":
                    verificarCantidad(args, 1);
                    Operacion.tipoResultado("==", o.elemento, args.get(0), linea, columna);
                    return Tipo.INT;
                default:
                    throw new ErrorSemantico("Las listas no tienen un método llamado '" + nombre + "'", linea, columna);
            }
        }
        if (o.base == TipoDato.CLASS) {
            Clase clase = amb.ctx.clases.get(o.nombreClase);
            if (clase == null) {
                return Tipo.DESCONOCIDO;
            }
            Funcion metodo = clase.metodos.get(nombre);
            if (metodo == null) {
                throw new ErrorSemantico("La clase '" + clase.nombre + "' no tiene un método llamado '" + nombre + "'",
                        linea, columna);
            }
            return metodo.verificarLlamada(args, linea, columna);
        }
        throw new ErrorSemantico("El tipo '" + o + "' no tiene un método llamado '" + nombre + "'", linea, columna);
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Llamada a método: " + nombre, objeto.ast(), Llamada.astArgumentos(argumentos));
    }
}
