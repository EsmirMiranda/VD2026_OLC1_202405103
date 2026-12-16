package entorno;

/**
 * Valor en tiempo de ejecución. Los primitivos se guardan como objetos de
 * Java (Integer, Double, String, Boolean, Character); las listas como
 * java.util.List&lt;Valor&gt; y las instancias de clase como {@link Instancia}.
 */
public class Valor {

    public static final Valor VOID = new Valor(Tipo.VOID, null);
    public static final Valor NULO = new Valor(Tipo.NULL, null);

    public final Tipo tipo;
    public final Object valor;

    public Valor(Tipo tipo, Object valor) {
        this.tipo = tipo;
        this.valor = valor;
    }

    public static Valor entero(int v) {
        return new Valor(Tipo.INT, v);
    }

    public static Valor decimal(double v) {
        return new Valor(Tipo.DOUBLE, v);
    }

    public static Valor cadena(String v) {
        return new Valor(Tipo.STRING, v);
    }

    public static Valor booleano(boolean v) {
        return new Valor(Tipo.BOOL, v);
    }

    public static Valor caracter(char v) {
        return new Valor(Tipo.CHAR, v);
    }

    /** Valor por defecto de un tipo cuando se declara sin inicializar. */
    public static Valor porDefecto(Tipo tipo) {
        switch (tipo.base) {
            case INT:
                return entero(0);
            case DOUBLE:
                return decimal(0.0);
            case STRING:
                return cadena("");
            case BOOL:
                return booleano(false);
            case CHAR:
                return caracter('\0');
            default:
                return NULO;
        }
    }

    public boolean esNulo() {
        return valor == null && tipo.base != TipoDato.VOID;
    }

    public boolean esVoid() {
        return tipo.base == TipoDato.VOID;
    }

    /** Devuelve el valor numérico como double (sirve para int y double). */
    public double aDouble() {
        if (valor instanceof Integer) {
            return (Integer) valor;
        }
        return (Double) valor;
    }

    @Override
    public String toString() {
        return Formato.texto(this);
    }
}
