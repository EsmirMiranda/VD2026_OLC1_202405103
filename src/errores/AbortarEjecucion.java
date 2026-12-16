package errores;

/**
 * Se lanza para detener por completo la ejecución, por ejemplo cuando se
 * acumulan demasiados errores.
 */
public class AbortarEjecucion extends RuntimeException {

    public AbortarEjecucion(String mensaje) {
        super(mensaje);
    }
}
