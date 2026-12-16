package entorno;

import arbol.instrucciones.Clase;
import arbol.instrucciones.Funcion;
import errores.AbortarEjecucion;
import errores.ErrorCompi;
import errores.ErrorSemantico;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Estado global de una ejecución: entorno global, funciones, clases, salida
 * de consola, errores y tabla de símbolos para el reporte.
 */
public class Contexto {

    private static final int MAX_ERRORES = 500;

    public final Entorno global;
    public final Map<String, Funcion> funciones = new LinkedHashMap<>();
    public final Map<String, Clase> clases = new LinkedHashMap<>();
    public final List<ErrorCompi> errores;

    private final StringBuilder salida = new StringBuilder();
    private final LinkedHashMap<String, Simbolo> simbolos = new LinkedHashMap<>();
    private int erroresSemanticos;

    public Contexto(List<ErrorCompi> errores) {
        this.errores = errores;
        this.global = new Entorno(this);
    }

    public void imprimir(String texto) {
        salida.append(texto);
    }

    public String getSalida() {
        return salida.toString();
    }

    public void error(ErrorSemantico e) {
        errores.add(new ErrorCompi("Semántico", e.getMessage(), e.getLinea(), e.getColumna()));
        salida.append("Error semántico: ").append(e.getMessage())
                .append(" (línea ").append(e.getLinea()).append(", columna ").append(e.getColumna()).append(")\n");
        if (++erroresSemanticos >= MAX_ERRORES) {
            throw new AbortarEjecucion("Se detuvo la ejecución porque se alcanzaron " + MAX_ERRORES + " errores semánticos");
        }
    }

    /** Guarda un símbolo para el reporte de tabla de símbolos. */
    public void registrarSimbolo(Simbolo s) {
        simbolos.put(s.id + "|" + s.ambito + "|" + s.linea + "|" + s.columna, s);
    }

    public List<Simbolo> getSimbolos() {
        return new ArrayList<>(simbolos.values());
    }

    /** Verifica que las clases usadas en un tipo existan. */
    public void validarTipo(Tipo t, int linea, int columna) {
        if (t.base == TipoDato.CLASS && !clases.containsKey(t.nombreClase)) {
            throw new ErrorSemantico("La clase '" + t.nombreClase + "' no fue definida", linea, columna);
        }
        if (t.base == TipoDato.LIST) {
            validarTipo(t.elemento, linea, columna);
        }
    }
}
