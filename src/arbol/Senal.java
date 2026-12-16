package arbol;

/**
 * Señales de transferencia de control para break y continue.
 */
public final class Senal {

    public static final Senal BREAK = new Senal("break");
    public static final Senal CONTINUE = new Senal("continue");

    private final String nombre;

    private Senal(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
