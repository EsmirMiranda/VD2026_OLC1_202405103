package entorno;

/**
 * Tipos base del lenguaje C#Lite.
 */
public enum TipoDato {
    INT,
    DOUBLE,
    STRING,
    BOOL,
    CHAR,
    VOID,
    NULL,
    LIST,
    CLASS,
    /** Solo en el análisis previo: el tipo no se pudo determinar. */
    DESCONOCIDO
}
