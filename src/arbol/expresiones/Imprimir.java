package arbol.expresiones;

import arbol.Expresion;
import arbol.NodoAst;
import entorno.Ambito;
import entorno.Entorno;
import entorno.Formato;
import entorno.Tipo;
import entorno.TipoDato;
import entorno.Valor;
import errores.ErrorSemantico;
import java.util.List;
import java.util.StringJoiner;

/**
 * Función embebida Console.WriteLine(e1, e2, ...), que también puede
 * escribirse autoria(e1, e2, ...). Imprime los valores
 * separados por un espacio y termina con un salto de línea.
 */
public class Imprimir extends Expresion {

    private final List<Expresion> argumentos;

    public Imprimir(List<Expresion> argumentos, int linea, int columna) {
        super(linea, columna);
        this.argumentos = argumentos;
    }

    @Override
    public Valor evaluar(Entorno env) {
        StringJoiner sj = new StringJoiner(" ");
        for (Expresion e : argumentos) {
            Valor v = e.evaluar(env);
            if (v.esVoid()) {
                throw new ErrorSemantico("Console.WriteLine no puede imprimir una expresión que no devuelve valor",
                        e.linea, e.columna);
            }
            sj.add(Formato.texto(v));
        }
        env.ctx.imprimir(sj + "\n");
        return Valor.VOID;
    }

    @Override
    public Tipo verificar(Ambito amb) {
        for (Expresion e : argumentos) {
            if (e.verificar(amb).base == TipoDato.VOID) {
                throw new ErrorSemantico("Console.WriteLine no puede imprimir una expresión que no devuelve valor",
                        e.linea, e.columna);
            }
        }
        return Tipo.VOID;
    }

    @Override
    public NodoAst ast() {
        return new NodoAst("Llamada: Console.WriteLine", Llamada.astArgumentos(argumentos));
    }
}
