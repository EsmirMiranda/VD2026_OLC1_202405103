package entorno;

import java.util.LinkedHashMap;

/**
 * Instancia de una clase. Sus atributos son símbolos para que los métodos
 * puedan leerlos y modificarlos por su nombre.
 */
public class Instancia {

    public final String clase;
    public final LinkedHashMap<String, Simbolo> atributos = new LinkedHashMap<>();

    public Instancia(String clase) {
        this.clase = clase;
    }
}
