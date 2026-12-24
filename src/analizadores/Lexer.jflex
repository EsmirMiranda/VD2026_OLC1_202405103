/*
 * Analizador léxico del lenguaje C#Lite.
 * Generar con:  java -cp lib/jflex-1.9.1.jar;lib/java-cup-11b-runtime.jar jflex.Main -d src/analizadores src/analizadores/Lexer.jflex
 */
package analizadores;

import java_cup.runtime.Symbol;
import java.util.ArrayList;
import java.util.List;
import errores.ErrorCompi;
import reportes.Token;

%%

%public
%class Lexer
%cup
%unicode
%line
%column

%{
    /** Tokens reconocidos, para el reporte de tokens. */
    public final List<Token> tokens = new ArrayList<>();
    /** Errores léxicos encontrados. */
    public final List<ErrorCompi> errores = new ArrayList<>();

    private int comentarioLinea;
    private int comentarioColumna;

    private Symbol simbolo(int tipo, String nombre) {
        return simbolo(tipo, nombre, yytext());
    }

    private Symbol simbolo(int tipo, String nombre, Object valor) {
        tokens.add(new Token(yytext(), nombre, yyline + 1, yycolumn + 1));
        return new Symbol(tipo, yyline + 1, yycolumn + 1, valor);
    }

    private void error(String descripcion, int linea, int columna) {
        errores.add(new ErrorCompi("Léxico", descripcion, linea, columna));
    }

    /** Reemplaza las secuencias de escape de una cadena o carácter. */
    private String quitarEscapes(String texto) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c != '\\' || i + 1 >= texto.length()) {
                sb.append(c);
                continue;
            }
            char s = texto.charAt(++i);
            switch (s) {
                case 'n':  sb.append('\n'); break;
                case 'r':  sb.append('\r'); break;
                case 't':  sb.append('\t'); break;
                case '"':  sb.append('"');  break;
                case '\'': sb.append('\''); break;
                case '\\': sb.append('\\'); break;
                case '0':  sb.append('\0'); break;
                default:
                    error("Secuencia de escape no válida: \\" + s, yyline + 1, yycolumn + 1 + i);
                    sb.append(s);
            }
        }
        return sb.toString();
    }
%}

%eofval{
    return new Symbol(sym.EOF, yyline + 1, yycolumn + 1, "fin de archivo");
%eofval}

%state COMENTARIO

DIGITO      = [0-9]
ENTERO      = {DIGITO}+
DECIMAL     = {DIGITO}+ "." {DIGITO}+
ID          = [a-zA-Z_][a-zA-Z0-9_]*
ESPACIO     = [ \t\f\r\n]+
CADENA      = \" ([^\"\\\r\n] | \\.)* \"
CADENA_SIN  = \" ([^\"\\\r\n] | \\.)*
CARACTER    = \' ([^\'\\\r\n] | \\.) \'
COMENT_LINEA = "//" [^\r\n]*

%%

<YYINITIAL> {
    {ESPACIO}       { /* se ignora */ }
    {COMENT_LINEA}  { /* se ignora */ }
    "/*"            { comentarioLinea = yyline + 1; comentarioColumna = yycolumn + 1; yybegin(COMENTARIO); }

    /* Palabras reservadas (case sensitive) */
    "int"       { return simbolo(sym.R_INT, "Palabra reservada"); }
    "double"    { return simbolo(sym.R_DOUBLE, "Palabra reservada"); }
    "string"    { return simbolo(sym.R_STRING, "Palabra reservada"); }
    "bool"      { return simbolo(sym.R_BOOL, "Palabra reservada"); }
    "char"      { return simbolo(sym.R_CHAR, "Palabra reservada"); }
    "void"      { return simbolo(sym.R_VOID, "Palabra reservada"); }
    "var"       { return simbolo(sym.R_VAR, "Palabra reservada"); }
    "true"      { return simbolo(sym.R_TRUE, "Booleano"); }
    "false"     { return simbolo(sym.R_FALSE, "Booleano"); }
    "null"      { return simbolo(sym.R_NULL, "Nulo"); }
    "if"        { return simbolo(sym.R_IF, "Palabra reservada"); }
    "else"      { return simbolo(sym.R_ELSE, "Palabra reservada"); }
    "switch"    { return simbolo(sym.R_SWITCH, "Palabra reservada"); }
    "case"      { return simbolo(sym.R_CASE, "Palabra reservada"); }
    "default"   { return simbolo(sym.R_DEFAULT, "Palabra reservada"); }
    "for"       { return simbolo(sym.R_FOR, "Palabra reservada"); }
    "while"     { return simbolo(sym.R_WHILE, "Palabra reservada"); }
    "foreach"   { return simbolo(sym.R_FOREACH, "Palabra reservada"); }
    "in"        { return simbolo(sym.R_IN, "Palabra reservada"); }
    "break"     { return simbolo(sym.R_BREAK, "Palabra reservada"); }
    "continue"  { return simbolo(sym.R_CONTINUE, "Palabra reservada"); }
    "return"    { return simbolo(sym.R_RETURN, "Palabra reservada"); }
    "class"     { return simbolo(sym.R_CLASS, "Palabra reservada"); }
    "new"       { return simbolo(sym.R_NEW, "Palabra reservada"); }
    "List"      { return simbolo(sym.R_LIST, "Palabra reservada"); }
    "Console"   { return simbolo(sym.R_CONSOLE, "Palabra reservada"); }
    "WriteLine" { return simbolo(sym.R_WRITELINE, "Palabra reservada"); }
    "autoria"   { return simbolo(sym.R_AUTORIA, "Palabra reservada"); }

    /* Literales */
    {DECIMAL}   { return simbolo(sym.DECIMAL, "Decimal (double)"); }
    {ENTERO}    {
                    try {
                        Integer.parseInt(yytext());
                    } catch (NumberFormatException e) {
                        error("El entero " + yytext() + " está fuera del rango de int", yyline + 1, yycolumn + 1);
                        return simbolo(sym.ENTERO, "Entero (int)", "0");
                    }
                    return simbolo(sym.ENTERO, "Entero (int)");
                }
    {CADENA}    {
                    String t = yytext();
                    return simbolo(sym.CADENA, "Cadena (string)", quitarEscapes(t.substring(1, t.length() - 1)));
                }
    {CADENA_SIN} { error("Cadena sin cerrar: " + yytext(), yyline + 1, yycolumn + 1); }
    {CARACTER}  {
                    String t = yytext();
                    return simbolo(sym.CARACTER, "Carácter (char)", quitarEscapes(t.substring(1, t.length() - 1)));
                }
    {ID}        { return simbolo(sym.ID, "Identificador"); }

    /* Operadores y signos */
    "+="        { return simbolo(sym.MAS_IGUAL, "Asignación suma"); }
    "-="        { return simbolo(sym.MENOS_IGUAL, "Asignación resta"); }
    "++"        { return simbolo(sym.INCREMENTO, "Incremento"); }
    "--"        { return simbolo(sym.DECREMENTO, "Decremento"); }
    "=="        { return simbolo(sym.IGUAL_IGUAL, "Operador relacional"); }
    "!="        { return simbolo(sym.DIFERENTE, "Operador relacional"); }
    "<="        { return simbolo(sym.MENOR_IGUAL, "Operador relacional"); }
    ">="        { return simbolo(sym.MAYOR_IGUAL, "Operador relacional"); }
    "<"         { return simbolo(sym.MENOR, "Operador relacional"); }
    ">"         { return simbolo(sym.MAYOR, "Operador relacional"); }
    "&&"        { return simbolo(sym.AND, "Operador lógico"); }
    "||"        { return simbolo(sym.OR, "Operador lógico"); }
    "!"         { return simbolo(sym.NOT, "Operador lógico"); }
    "+"         { return simbolo(sym.MAS, "Operador aritmético"); }
    "-"         { return simbolo(sym.MENOS, "Operador aritmético"); }
    "*"         { return simbolo(sym.POR, "Operador aritmético"); }
    "/"         { return simbolo(sym.DIV, "Operador aritmético"); }
    "%"         { return simbolo(sym.MOD, "Operador aritmético"); }
    "="         { return simbolo(sym.ASIGNACION, "Asignación"); }
    "("         { return simbolo(sym.PAR_IZQ, "Paréntesis"); }
    ")"         { return simbolo(sym.PAR_DER, "Paréntesis"); }
    "{"         { return simbolo(sym.LLAVE_IZQ, "Llave"); }
    "}"         { return simbolo(sym.LLAVE_DER, "Llave"); }
    "["         { return simbolo(sym.COR_IZQ, "Corchete"); }
    "]"         { return simbolo(sym.COR_DER, "Corchete"); }
    ";"         { return simbolo(sym.PYC, "Punto y coma"); }
    ","         { return simbolo(sym.COMA, "Coma"); }
    "."         { return simbolo(sym.PUNTO, "Punto"); }
    ":"         { return simbolo(sym.DOS_PUNTOS, "Dos puntos"); }

    [^]         { error("El símbolo '" + yytext() + "' no es aceptado en el lenguaje", yyline + 1, yycolumn + 1); }
}

<COMENTARIO> {
    "*/"        { yybegin(YYINITIAL); }
    [^*]+       { /* contenido del comentario */ }
    "*"         { /* contenido del comentario */ }
    <<EOF>>     {
                    yybegin(YYINITIAL);
                    error("Comentario multilínea sin cerrar", comentarioLinea, comentarioColumna);
                    return new Symbol(sym.EOF, yyline + 1, yycolumn + 1, "fin de archivo");
                }
}
