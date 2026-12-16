package entorno;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Convierte valores a texto tal como los imprime Console.WriteLine.
 */
public final class Formato {

    private Formato() {
    }

    public static String texto(Valor v) {
        return texto(v, Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    @SuppressWarnings("unchecked")
    private static String texto(Valor v, Set<Object> visitados) {
        if (v == null || v.valor == null) {
            return "null";
        }
        switch (v.tipo.base) {
            case DOUBLE:
                return doble((Double) v.valor);
            case LIST: {
                if (!visitados.add(v.valor)) {
                    return "[...]";
                }
                StringJoiner sj = new StringJoiner(", ", "[", "]");
                for (Valor e : (List<Valor>) v.valor) {
                    sj.add(texto(e, visitados));
                }
                visitados.remove(v.valor);
                return sj.toString();
            }
            case CLASS: {
                Instancia ins = (Instancia) v.valor;
                if (!visitados.add(ins)) {
                    return ins.clase + "{...}";
                }
                StringJoiner sj = new StringJoiner(", ", ins.clase + "{", "}");
                for (Simbolo s : ins.atributos.values()) {
                    sj.add(s.id + ": " + texto(s.valor, visitados));
                }
                visitados.remove(ins);
                return sj.toString();
            }
            default:
                return String.valueOf(v.valor);
        }
    }

    /** Imprime un double sin notación científica y con al menos un decimal. */
    public static String doble(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            return Double.toString(d);
        }
        String s = new BigDecimal(Double.toString(d)).toPlainString();
        if (!s.contains(".")) {
            s += ".0";
        }
        return s;
    }
}
