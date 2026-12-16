package interprete;

import analizadores.Lexer;
import analizadores.Parser;
import arbol.NodoAst;
import arbol.Programa;
import entorno.Contexto;
import entorno.Simbolo;
import errores.ErrorCompi;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java_cup.runtime.Symbol;

/**
 * Punto de entrada del intérprete: análisis léxico, sintáctico, construcción
 * del AST, análisis semántico y ejecución.
 */
public final class Interprete {

    /** Tamaño de pila del hilo de ejecución, para permitir recursión profunda. */
    private static final long TAMANO_PILA = 512L * 1024 * 1024;

    private Interprete() {
    }

    public static Resultado ejecutar(String codigo) {
        Resultado[] resultado = new Resultado[1];
        Thread hilo = new Thread(null, () -> resultado[0] = ejecutarEnHilo(codigo), "interprete", TAMANO_PILA);
        hilo.start();
        try {
            hilo.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return resultado[0];
    }

    private static Resultado ejecutarEnHilo(String codigo) {
        // Algunos editores de Windows guardan una marca invisible (BOM) al inicio del archivo.
        if (codigo.startsWith("\uFEFF")) {
            codigo = codigo.substring(1);
        }
        Lexer lexer = new Lexer(new StringReader(codigo));
        Parser parser = new Parser(lexer);
        Programa programa = null;
        List<ErrorCompi> errores = new ArrayList<>();
        try {
            Symbol s = parser.parse();
            if (s != null && s.value instanceof Programa) {
                programa = (Programa) s.value;
            }
        } catch (Exception e) {
            errores.add(new ErrorCompi("Sintáctico", "No se pudo completar el análisis: " + e.getMessage(), 0, 0));
        }
        errores.addAll(0, parser.errores);
        errores.addAll(0, lexer.errores);

        StringBuilder salida = new StringBuilder();
        List<Simbolo> simbolos = new ArrayList<>();
        NodoAst ast = programa == null ? null : programa.ast();

        if (programa == null || !parser.errores.isEmpty()) {
            salida.append("No se ejecutó el programa porque tiene errores sintácticos.\n");
        } else {
            Contexto ctx = new Contexto(errores);
            programa.ejecutar(ctx);
            salida.append(ctx.getSalida());
            simbolos = ctx.getSimbolos();
        }

        if (errores.isEmpty()) {
            salida.append("\n>> Ejecución finalizada sin errores.\n");
        } else {
            salida.append("\n>> Ejecución finalizada con ").append(errores.size())
                    .append(" error(es). Revisa el reporte de errores.\n");
            for (ErrorCompi e : errores) {
                if (!e.getTipo().equals("Semántico")) {
                    salida.append(e).append('\n');
                }
            }
        }
        return new Resultado(salida.toString(), lexer.tokens, errores, simbolos, ast);
    }
}
