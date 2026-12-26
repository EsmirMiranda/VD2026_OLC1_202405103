package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Tipo;
import entorno.TipoDato;
import entorno.Valor;
import errores.ErrorSemantico;

/**
 * Operación binaria: aritmética, de comparación o lógica.
 */
public class Operacion extends Expresion {

    public final String operador;
    public final Expresion izquierda;
    public final Expresion derecha;

    public Operacion(Expresion izquierda, String operador, Expresion derecha, int linea, int columna) {
        super(linea, columna);
        this.izquierda = izquierda;
        this.operador = operador;
        this.derecha = derecha;
    }

    @Override
    public Valor evaluar(Entorno env) {
        if (operador.equals("&&") || operador.equals("||")) {
            Valor a = izquierda.evaluar(env);
            verificarBool(a.tipo);
            boolean ba = (Boolean) a.valor;
            if (operador.equals("&&") && !ba) {
                return Valor.booleano(false);
            }
            if (operador.equals("||") && ba) {
                return Valor.booleano(true);
            }
            Valor b = derecha.evaluar(env);
            verificarBool(b.tipo);
            return Valor.booleano((Boolean) b.valor);
        }
        return calcular(operador, izquierda.evaluar(env), derecha.evaluar(env), linea, columna);
    }

    private void verificarBool(Tipo t) {
        if (t.base != TipoDato.BOOL && !t.esDesconocido()) {
            throw new ErrorSemantico("El operador '" + operador + "' solo acepta operandos de tipo bool y se recibió '"
                    + t + "'", linea, columna);
        }
    }

    /** Aplica un operador binario no lógico a dos valores ya evaluados. */
    public static Valor calcular(String op, Valor a, Valor b, int linea, int columna) {
        if (a.esVoid() || b.esVoid()) {
            throw new ErrorSemantico("No se puede operar '" + op + "' con una expresión que no devuelve valor", linea, columna);
        }
        switch (op) {
            case "==":
            case "!=":
                boolean iguales = iguales(op, a, b, linea, columna);
                return Valor.booleano(op.equals("==") ? iguales : !iguales);
            case "<":
            case ">":
            case "<=":
            case ">=":
                return relacional(op, a, b, linea, columna);
            default:
                break;
        }
        verificarNoNulo(op, a, b, linea, columna);
        if (op.equals("+") && a.tipo.base == TipoDato.STRING && b.tipo.base == TipoDato.STRING) {
            return Valor.cadena((String) a.valor + (String) b.valor);
        }
        return aritmetica(op, a, b, linea, columna);
    }

    private static void verificarNoNulo(String op, Valor a, Valor b, int linea, int columna) {
        if (a.esNulo() || b.esNulo()) {
            throw new ErrorSemantico("No se puede aplicar el operador '" + op + "' sobre un valor null", linea, columna);
        }
    }

    private static Valor aritmetica(String op, Valor a, Valor b, int linea, int columna) {
        if (!a.tipo.esNumerico() || !b.tipo.esNumerico()) {
            throw incompatibles(op, a.tipo, b.tipo, linea, columna);
        }
        if (a.tipo.base == TipoDato.INT && b.tipo.base == TipoDato.INT) {
            int x = (Integer) a.valor;
            int y = (Integer) b.valor;
            switch (op) {
                case "+":
                    return Valor.entero(x + y);
                case "-":
                    return Valor.entero(x - y);
                case "*":
                    return Valor.entero(x * y);
                case "/":
                    if (y == 0) {
                        throw new ErrorSemantico("No se puede dividir entre cero", linea, columna);
                    }
                    return Valor.entero(x / y);
                case "%":
                    if (y == 0) {
                        throw new ErrorSemantico("No se puede calcular el módulo entre cero", linea, columna);
                    }
                    return Valor.entero(x % y);
                default:
                    throw incompatibles(op, a.tipo, b.tipo, linea, columna);
            }
        }
        if (op.equals("%")) {
            throw incompatibles(op, a.tipo, b.tipo, linea, columna);
        }
        double x = a.aDouble();
        double y = b.aDouble();
        switch (op) {
            case "+":
                return Valor.decimal(x + y);
            case "-":
                return Valor.decimal(x - y);
            case "*":
                return Valor.decimal(x * y);
            case "/":
                if (y == 0.0) {
                    throw new ErrorSemantico("No se puede dividir entre cero", linea, columna);
                }
                return Valor.decimal(x / y);
            default:
                throw incompatibles(op, a.tipo, b.tipo, linea, columna);
        }
    }

    private static boolean iguales(String op, Valor a, Valor b, int linea, int columna) {
        if (a.tipo.esNumerico() && b.tipo.esNumerico()) {
            if (a.tipo.base == TipoDato.INT && b.tipo.base == TipoDato.INT) {
                return ((Integer) a.valor).intValue() == ((Integer) b.valor).intValue();
            }
            return a.aDouble() == b.aDouble();
        }
        boolean refA = a.tipo.esReferencia() || a.tipo.base == TipoDato.NULL;
        boolean refB = b.tipo.esReferencia() || b.tipo.base == TipoDato.NULL;
        if (refA && refB) {
            return a.valor == b.valor;
        }
        if (a.tipo.base == b.tipo.base
                && (a.tipo.base == TipoDato.BOOL || a.tipo.base == TipoDato.STRING || a.tipo.base == TipoDato.CHAR)) {
            return a.valor.equals(b.valor);
        }
        throw incompatibles(op, a.tipo, b.tipo, linea, columna);
    }

    private static Valor relacional(String op, Valor a, Valor b, int linea, int columna) {
        verificarNoNulo(op, a, b, linea, columna);
        double x;
        double y;
        if (a.tipo.esNumerico() && b.tipo.esNumerico()) {
            x = a.aDouble();
            y = b.aDouble();
        } else if (a.tipo.base == TipoDato.CHAR && b.tipo.base == TipoDato.CHAR) {
            x = (Character) a.valor;
            y = (Character) b.valor;
        } else {
            throw incompatibles(op, a.tipo, b.tipo, linea, columna);
        }
        switch (op) {
            case "<":
                return Valor.booleano(x < y);
            case ">":
                return Valor.booleano(x > y);
            case "<=":
                return Valor.booleano(x <= y);
            default:
                return Valor.booleano(x >= y);
        }
    }

    private static ErrorSemantico incompatibles(String op, Tipo a, Tipo b, int linea, int columna) {
        return new ErrorSemantico("Operación inválida: no se puede aplicar '" + op + "' entre '" + a
                + "' y '" + b + "'", linea, columna);
    }

    @Override
    public Tipo verificar(Ambito amb) {
        Tipo a = izquierda.verificar(amb);
        Tipo b = derecha.verificar(amb);
        if (operador.equals("&&") || operador.equals("||")) {
            verificarBool(a);
            verificarBool(b);
            return Tipo.BOOL;
        }
        return tipoResultado(operador, a, b, linea, columna);
    }

    /** Tipo que produce un operador binario no lógico según los tipos de sus operandos. */
    public static Tipo tipoResultado(String op, Tipo a, Tipo b, int linea, int columna) {
        if (a.base == TipoDato.VOID || b.base == TipoDato.VOID) {
            throw new ErrorSemantico("No se puede operar '" + op + "' con una expresión que no devuelve valor", linea, columna);
        }
        boolean igualdad = op.equals("==") || op.equals("!=");
        boolean relacional = op.startsWith("<") || op.startsWith(">");
        if (a.esDesconocido() || b.esDesconocido()) {
            return igualdad || relacional ? Tipo.BOOL : Tipo.DESCONOCIDO;
        }
        boolean numericos = a.esNumerico() && b.esNumerico();
        if (igualdad) {
            boolean referencias = (a.esReferencia() || a.base == TipoDato.NULL)
                    && (b.esReferencia() || b.base == TipoDato.NULL);
            boolean mismoPrimitivo = a.base == b.base && !a.esReferencia();
            if (numericos || referencias || mismoPrimitivo) {
                return Tipo.BOOL;
            }
            throw incompatibles(op, a, b, linea, columna);
        }
        if (a.base == TipoDato.NULL || b.base == TipoDato.NULL) {
            throw new ErrorSemantico("No se puede aplicar el operador '" + op + "' sobre un valor null", linea, columna);
        }
        if (relacional) {
            if (numericos || a.base == TipoDato.CHAR && b.base == TipoDato.CHAR) {
                return Tipo.BOOL;
            }
            throw incompatibles(op, a, b, linea, columna);
        }
        if (op.equals("+") && a.base == TipoDato.STRING && b.base == TipoDato.STRING) {
            return Tipo.STRING;
        }
        if (a.base == TipoDato.INT && b.base == TipoDato.INT) {
            return Tipo.INT;
        }
        if (numericos && !op.equals("%")) {
            return Tipo.DOUBLE;
        }
        throw incompatibles(op, a, b, linea, columna);
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Operación: " + operador, izquierda.ast(), derecha.ast());
    }
}
