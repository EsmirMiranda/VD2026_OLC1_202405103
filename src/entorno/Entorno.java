package entorno;

import java.util.HashMap;
import java.util.Map;

/**
 * Ámbito de ejecución. Cada bloque crea un entorno hijo que puede ver las
 * variables de sus padres y ocultarlas con declaraciones propias.
 */
public class Entorno {

    public final Entorno padre;
    public final String nombre;
    public final Contexto ctx;
    private final Map<String, Simbolo> tabla;

    /** Indica si el entorno está dentro de un ciclo (para break/continue). */
    public boolean enCiclo;
    /** Indica si el entorno está dentro de un switch (para break). */
    public boolean enSwitch;
    /** Indica si el entorno está dentro de una función (para return). */
    public boolean enFuncion;
    /** Tipo de retorno de la función actual. */
    public Tipo tipoRetorno;
    /** Instancia sobre la que se ejecuta un método, o null. */
    public Instancia instancia;

    /** Crea el entorno global. */
    public Entorno(Contexto ctx) {
        this.padre = null;
        this.nombre = "Global";
        this.ctx = ctx;
        this.tabla = new HashMap<>();
    }

    public Entorno(Entorno padre, String nombre) {
        this(padre, nombre, new HashMap<>());
    }

    public Entorno(Entorno padre, String nombre, Map<String, Simbolo> tabla) {
        this.padre = padre;
        this.nombre = nombre;
        this.ctx = padre.ctx;
        this.tabla = tabla;
        this.enCiclo = padre.enCiclo;
        this.enSwitch = padre.enSwitch;
        this.enFuncion = padre.enFuncion;
        this.tipoRetorno = padre.tipoRetorno;
        this.instancia = padre.instancia;
    }

    public boolean esGlobal() {
        return padre == null;
    }

    public boolean existeLocal(String id) {
        return tabla.containsKey(id);
    }

    public Simbolo buscar(String id) {
        for (Entorno e = this; e != null; e = e.padre) {
            Simbolo s = e.tabla.get(id);
            if (s != null) {
                return s;
            }
        }
        return null;
    }

    public void declarar(Simbolo s) {
        tabla.put(s.id, s);
    }
}
