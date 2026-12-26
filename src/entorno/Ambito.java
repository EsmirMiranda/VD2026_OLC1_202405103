package entorno;

import errores.ErrorSemantico;
import java.util.HashMap;
import java.util.Map;

/**
 * Ámbito del análisis semántico previo a la ejecución. Funciona como
 * {@link Entorno}, pero guarda solo el tipo de cada variable, no su valor.
 */
public class Ambito {

    public final Ambito padre;
    public final Contexto ctx;
    private final Map<String, Tipo> tabla = new HashMap<>();

    public boolean enCiclo;
    public boolean enSwitch;
    /** Función que se está revisando, o null en el ámbito global. */
    public String funcion;
    /** Tipo de retorno de la función que se está revisando. */
    public Tipo tipoRetorno;
    /** Clase del método que se está revisando, o null. */
    public String clase;

    /** Crea el ámbito global. */
    public Ambito(Contexto ctx) {
        this.padre = null;
        this.ctx = ctx;
    }

    public Ambito(Ambito padre) {
        this.padre = padre;
        this.ctx = padre.ctx;
        this.enCiclo = padre.enCiclo;
        this.enSwitch = padre.enSwitch;
        this.funcion = padre.funcion;
        this.tipoRetorno = padre.tipoRetorno;
        this.clase = padre.clase;
    }

    public boolean esGlobal() {
        return padre == null;
    }

    public boolean existeLocal(String id) {
        return tabla.containsKey(id);
    }

    public void declarar(String id, Tipo tipo) {
        tabla.put(id, tipo);
    }

    /** Devuelve el tipo de la variable, o null si no existe en el ámbito. */
    public Tipo buscar(String id) {
        for (Ambito a = this; a != null; a = a.padre) {
            Tipo t = a.tabla.get(id);
            if (t != null) {
                return t;
            }
        }
        return null;
    }

    /** Realiza una revisión; si falla, registra el error y permite continuar. */
    public void intentar(Runnable revision) {
        try {
            revision.run();
        } catch (ErrorSemantico e) {
            ctx.errorPrevio(e);
        }
    }
}
