package entorno;

import java.util.Objects;

/**
 * Tipo completo de un valor: el tipo base y, para listas, el tipo de sus
 * elementos; para clases, el nombre de la clase.
 */
public class Tipo {

    public static final Tipo INT = new Tipo(TipoDato.INT, null, null);
    public static final Tipo DOUBLE = new Tipo(TipoDato.DOUBLE, null, null);
    public static final Tipo STRING = new Tipo(TipoDato.STRING, null, null);
    public static final Tipo BOOL = new Tipo(TipoDato.BOOL, null, null);
    public static final Tipo CHAR = new Tipo(TipoDato.CHAR, null, null);
    public static final Tipo VOID = new Tipo(TipoDato.VOID, null, null);
    public static final Tipo NULL = new Tipo(TipoDato.NULL, null, null);

    /** Tipo que no se pudo determinar por un error ya reportado; es compatible con todo. */
    public static final Tipo DESCONOCIDO = new Tipo(TipoDato.DESCONOCIDO, null, null);

    public final TipoDato base;
    public final Tipo elemento;
    public final String nombreClase;

    private Tipo(TipoDato base, Tipo elemento, String nombreClase) {
        this.base = base;
        this.elemento = elemento;
        this.nombreClase = nombreClase;
    }

    public static Tipo lista(Tipo elemento) {
        return new Tipo(TipoDato.LIST, elemento, null);
    }

    public static Tipo clase(String nombre) {
        return new Tipo(TipoDato.CLASS, null, nombre);
    }

    public boolean esDesconocido() {
        return base == TipoDato.DESCONOCIDO;
    }

    public boolean esNumerico() {
        return base == TipoDato.INT || base == TipoDato.DOUBLE;
    }

    public boolean esReferencia() {
        return base == TipoDato.LIST || base == TipoDato.CLASS;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tipo)) {
            return false;
        }
        Tipo otro = (Tipo) o;
        return base == otro.base
                && Objects.equals(elemento, otro.elemento)
                && Objects.equals(nombreClase, otro.nombreClase);
    }

    @Override
    public int hashCode() {
        return Objects.hash(base, elemento, nombreClase);
    }

    @Override
    public String toString() {
        switch (base) {
            case INT:
                return "int";
            case DOUBLE:
                return "double";
            case STRING:
                return "string";
            case BOOL:
                return "bool";
            case CHAR:
                return "char";
            case VOID:
                return "void";
            case NULL:
                return "null";
            case LIST:
                return "List<" + elemento + ">";
            case CLASS:
                return nombreClase;
            default:
                return base.name();
        }
    }
}
