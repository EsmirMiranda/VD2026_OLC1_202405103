package interprete;

import arbol.NodoAst;
import entorno.Simbolo;
import errores.ErrorCompi;
import java.util.List;
import reportes.Token;

/**
 * Resultado de analizar y ejecutar un archivo de C#Lite.
 */
public class Resultado {

    public final String salida;
    public final List<Token> tokens;
    public final List<ErrorCompi> errores;
    public final List<Simbolo> simbolos;
    /** Árbol para el reporte de AST; null si no se pudo construir. */
    public final NodoAst ast;

    public Resultado(String salida, List<Token> tokens, List<ErrorCompi> errores, List<Simbolo> simbolos, NodoAst ast) {
        this.salida = salida;
        this.tokens = tokens;
        this.errores = errores;
        this.simbolos = simbolos;
        this.ast = ast;
    }
}
