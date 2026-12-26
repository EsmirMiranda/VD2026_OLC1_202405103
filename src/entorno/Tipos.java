package entorno;

import errores.ErrorSemantico;

/**
 * Reglas de compatibilidad de tipos para asignaciones, parámetros y retornos.
 */
public final class Tipos {

    private Tipos() {
    }

    /**
     * Verifica que el valor pueda guardarse en un destino del tipo indicado y
     * aplica la conversión implícita de int a double cuando corresponde.
     *
     * @param contexto descripción del destino, por ejemplo "la variable 'x'"
     */
    public static Valor convertir(Tipo destino, Valor v, String contexto, int linea, int columna) {
        if (v == null || v.esVoid()) {
            throw new ErrorSemantico("La expresión asignada a " + contexto + " no devuelve ningún valor", linea, columna);
        }
        if (destino.equals(v.tipo)) {
            return v;
        }
        if (destino.base == TipoDato.DOUBLE && v.tipo.base == TipoDato.INT) {
            return Valor.decimal((Integer) v.valor);
        }
        if (destino.esReferencia() && v.tipo.base == TipoDato.NULL) {
            return v;
        }
        throw incompatibles(destino, v.tipo, contexto, linea, columna);
    }

    /** Igual que convertir, pero solo con los tipos: se usa antes de ejecutar. */
    public static void verificar(Tipo destino, Tipo origen, String contexto, int linea, int columna) {
        if (origen.base == TipoDato.VOID) {
            throw new ErrorSemantico("La expresión asignada a " + contexto + " no devuelve ningún valor", linea, columna);
        }
        if (destino.esDesconocido() || origen.esDesconocido() || destino.equals(origen)
                || destino.base == TipoDato.DOUBLE && origen.base == TipoDato.INT
                || destino.esReferencia() && origen.base == TipoDato.NULL) {
            return;
        }
        throw incompatibles(destino, origen, contexto, linea, columna);
    }

    private static ErrorSemantico incompatibles(Tipo destino, Tipo origen, String contexto, int linea, int columna) {
        return new ErrorSemantico("Tipos incompatibles: no se puede asignar un valor de tipo '" + origen
                + "' a " + contexto + " de tipo '" + destino + "'", linea, columna);
    }
}
