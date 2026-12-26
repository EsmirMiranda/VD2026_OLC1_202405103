package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Tipo;
import entorno.TipoDato;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.List;
import java.util.StringJoiner;

/**
 * Funciones embebidas que se llaman sobre un tipo: int.Parse, double.Parse y
 * string.Join.
 */
public class FuncionNativa extends Expresion {

    private final String tipo;
    private final String nombre;
    private final List<Expresion> argumentos;

    public FuncionNativa(String tipo, String nombre, List<Expresion> argumentos, int linea, int columna) {
        super(linea, columna);
        this.tipo = tipo;
        this.nombre = nombre;
        this.argumentos = argumentos;
    }

    @Override
    public Valor evaluar(Entorno env) {
        String completo = tipo + "." + nombre;
        List<Valor> args = Llamada.evaluarArgumentos(argumentos, env);
        switch (completo) {
            case "int.Parse": {
                String s = cadena(args, completo).trim();
                if (!s.matches("[+-]?[0-9]+")) {
                    throw new ErrorSemantico("int.Parse: la cadena \"" + s + "\" no representa un número entero",
                            linea, columna);
                }
                try {
                    return Valor.entero(Integer.parseInt(s));
                } catch (NumberFormatException e) {
                    throw new ErrorSemantico("int.Parse: el valor \"" + s + "\" está fuera del rango de int",
                            linea, columna);
                }
            }
            case "double.Parse": {
                String s = cadena(args, completo).trim();
                if (!s.matches("[+-]?([0-9]+(\\.[0-9]*)?|\\.[0-9]+)")) {
                    throw new ErrorSemantico("double.Parse: la cadena \"" + s + "\" no representa un número válido",
                            linea, columna);
                }
                return Valor.decimal(Double.parseDouble(s));
            }
            case "string.Join":
                return unir(args);
            default:
                throw new ErrorSemantico("La función '" + completo + "' no existe", linea, columna);
        }
    }

    private String cadena(List<Valor> args, String completo) {
        if (args.size() != 1) {
            throw new ErrorSemantico(completo + " recibe exactamente 1 argumento y se enviaron " + args.size(),
                    linea, columna);
        }
        Valor v = args.get(0);
        if (v.esVoid() || v.tipo.base != TipoDato.STRING) {
            throw new ErrorSemantico(completo + " espera un argumento de tipo string y se recibió '" + v.tipo + "'",
                    linea, columna);
        }
        return (String) v.valor;
    }

    @SuppressWarnings("unchecked")
    private Valor unir(List<Valor> args) {
        if (args.size() != 2) {
            throw new ErrorSemantico("string.Join recibe 2 argumentos (separador y lista)", linea, columna);
        }
        Valor sep = args.get(0);
        Valor lista = args.get(1);
        if (sep.tipo.base != TipoDato.STRING) {
            throw new ErrorSemantico("string.Join: el separador debe ser de tipo string", linea, columna);
        }
        if (lista.esNulo()) {
            throw new ErrorSemantico("string.Join: la lista es null", linea, columna);
        }
        if (!lista.tipo.equals(Tipo.lista(Tipo.STRING))) {
            throw new ErrorSemantico("string.Join solo acepta listas de tipo List<string> y se recibió '" + lista.tipo + "'",
                    linea, columna);
        }
        StringJoiner sj = new StringJoiner((String) sep.valor);
        for (Valor v : (List<Valor>) lista.valor) {
            sj.add(String.valueOf(v.valor));
        }
        return Valor.cadena(sj.toString());
    }

    @Override
    public Tipo verificar(Ambito amb) {
        String completo = tipo + "." + nombre;
        List<Tipo> args = Llamada.verificarArgumentos(argumentos, amb);
        switch (completo) {
            case "int.Parse":
                verificarCadena(args, completo);
                return Tipo.INT;
            case "double.Parse":
                verificarCadena(args, completo);
                return Tipo.DOUBLE;
            case "string.Join":
                verificarUnir(args);
                return Tipo.STRING;
            default:
                throw new ErrorSemantico("La función '" + completo + "' no existe", linea, columna);
        }
    }

    private void verificarCadena(List<Tipo> args, String completo) {
        if (args.size() != 1) {
            throw new ErrorSemantico(completo + " recibe exactamente 1 argumento y se enviaron " + args.size(),
                    linea, columna);
        }
        Tipo t = args.get(0);
        if (t.base != TipoDato.STRING && !t.esDesconocido()) {
            throw new ErrorSemantico(completo + " espera un argumento de tipo string y se recibió '" + t + "'",
                    linea, columna);
        }
    }

    private void verificarUnir(List<Tipo> args) {
        if (args.size() != 2) {
            throw new ErrorSemantico("string.Join recibe 2 argumentos (separador y lista)", linea, columna);
        }
        Tipo sep = args.get(0);
        Tipo lista = args.get(1);
        if (sep.base != TipoDato.STRING && !sep.esDesconocido()) {
            throw new ErrorSemantico("string.Join: el separador debe ser de tipo string", linea, columna);
        }
        if (lista.base == TipoDato.NULL) {
            throw new ErrorSemantico("string.Join: la lista es null", linea, columna);
        }
        if (!lista.equals(Tipo.lista(Tipo.STRING)) && !lista.esDesconocido()) {
            throw new ErrorSemantico("string.Join solo acepta listas de tipo List<string> y se recibió '" + lista + "'",
                    linea, columna);
        }
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Llamada: " + tipo + "." + nombre, Llamada.astArgumentos(argumentos));
    }
}
