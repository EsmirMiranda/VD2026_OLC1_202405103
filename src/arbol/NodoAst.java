package arbol;

import java.util.ArrayList;
import java.util.List;

/**
 * Nodo genérico usado para dibujar el reporte del AST.
 */
public class NodoAst {

    public final String etiqueta;
    public final List<NodoAst> hijos = new ArrayList<>();

    public NodoAst(String etiqueta, NodoAst... hijos) {
        this.etiqueta = etiqueta;
        for (NodoAst h : hijos) {
            agregar(h);
        }
    }

    public NodoAst agregar(NodoAst hijo) {
        if (hijo != null) {
            hijos.add(hijo);
        }
        return this;
    }

    /** Dibuja el árbol con los caracteres ├── └── │ */
    public String dibujar() {
        StringBuilder sb = new StringBuilder(etiqueta).append('\n');
        for (int i = 0; i < hijos.size(); i++) {
            hijos.get(i).dibujar(sb, "", i == hijos.size() - 1);
        }
        return sb.toString();
    }

    private void dibujar(StringBuilder sb, String prefijo, boolean ultimo) {
        sb.append(prefijo).append(ultimo ? "└── " : "├── ").append(etiqueta).append('\n');
        String siguiente = prefijo + (ultimo ? "    " : "│   ");
        for (int i = 0; i < hijos.size(); i++) {
            hijos.get(i).dibujar(sb, siguiente, i == hijos.size() - 1);
        }
    }
}
