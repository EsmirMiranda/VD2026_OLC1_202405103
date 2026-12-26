# Gramática de C#Lite

Los archivos fuente de la gramática son `src/analizadores/Lexer.jflex` (léxico) y
`src/analizadores/Parser.cup` (sintáctico). Aquí se presenta en notación BNF.

## Terminales

| Terminal | Lexema |
|---|---|
| `ENTERO` | `[0-9]+` |
| `DECIMAL` | `[0-9]+ "." [0-9]+` |
| `CADENA` | texto entre comillas dobles con escapes |
| `CARACTER` | un carácter entre comillas simples |
| `ID` | `[a-zA-Z_][a-zA-Z0-9_]*` |
| Palabras reservadas | `int double string bool char void var true false null if else switch case default for while foreach in break continue return class new List Console WriteLine autoria` |
| Operadores | `+ - * / % += -= ++ -- == != < > <= >= && \|\| ! =` |
| Signos | `( ) { } [ ] ; , . :` |

## Precedencia (de menor a mayor)

```
izquierda  ||
izquierda  &&
izquierda  ==  !=
izquierda  <  >  <=  >=
izquierda  +  -
izquierda  *  /  %
derecha    !  -(unario)
```

Los accesos `()`, `[]` y `.` tienen la mayor precedencia porque se resuelven en `<postfijo>`.

## Producciones

```bnf
<inicio>        ::= <globales> | ε

<globales>      ::= <globales> <global> | <global>
<global>        ::= <instruccion> | <funcion> | <clase>

<instrucciones> ::= <instrucciones> <instruccion> | <instruccion>
<bloque>        ::= "{" <instrucciones> "}" | "{" "}"

<instruccion>   ::= <declaracion> ";"
                  | <asignacion> ";"
                  | <postfijo> ";"                 (* solo si es una llamada *)
                  | <if> | <while> | <for> | <foreach> | <switch>
                  | <bloque>
                  | "break" ";"
                  | "continue" ";"
                  | "return" ";"
                  | "return" <expresion> ";"
                  | error ";"

<declaracion>   ::= <tipo> ID
                  | <tipo> ID "=" <expresion>
                  | "var" ID "=" <expresion>

<asignacion>    ::= <postfijo> "=" <expresion>
                  | <postfijo> "+=" <expresion>
                  | <postfijo> "-=" <expresion>
                  | <postfijo> "++"
                  | <postfijo> "--"

<tipo>          ::= "int" | "double" | "string" | "bool" | "char"
                  | "List" "<" <tipo> ">"
                  | ID

<nativo>        ::= "int" | "double" | "string"

<if>            ::= "if" "(" <expresion> ")" <bloque>
                  | "if" "(" <expresion> ")" <bloque> "else" <bloque>
                  | "if" "(" <expresion> ")" <bloque> "else" <if>

<while>         ::= "while" "(" <expresion> ")" <bloque>

<for>           ::= "for" "(" <declaracion> ";" <expresion> ";" <asignacion> ")" <bloque>
                  | "for" "(" <asignacion> ";" <expresion> ";" <asignacion> ")" <bloque>

<foreach>       ::= "foreach" "(" <tipo> ID "in" <expresion> ")" <bloque>
                  | "foreach" "(" "var" ID "in" <expresion> ")" <bloque>

<switch>        ::= "switch" "(" <expresion> ")" "{" <casos> "}"
                  | "switch" "(" <expresion> ")" "{" "}"
<casos>         ::= <casos> <caso> | <caso>
<caso>          ::= "case" <expresion> ":" <instrucciones>
                  | "case" <expresion> ":"
                  | "default" ":" <instrucciones>
                  | "default" ":"

<funcion>       ::= <tipo> ID "(" <parametros> ")" <bloque>
                  | "void" ID "(" <parametros> ")" <bloque>
<parametros>    ::= <lista_parametros> | ε
<lista_parametros> ::= <lista_parametros> "," <parametro> | <parametro>
<parametro>     ::= <tipo> ID

<clase>         ::= "class" ID "{" <miembros> "}" | "class" ID "{" "}"
<miembros>      ::= <miembros> <miembro> | <miembro>
<miembro>       ::= <tipo> ID ";" | <funcion> | error ";"

<expresion>     ::= <expresion> "||" <expresion>
                  | <expresion> "&&" <expresion>
                  | <expresion> "==" <expresion>
                  | <expresion> "!=" <expresion>
                  | <expresion> "<"  <expresion>
                  | <expresion> ">"  <expresion>
                  | <expresion> "<=" <expresion>
                  | <expresion> ">=" <expresion>
                  | <expresion> "+"  <expresion>
                  | <expresion> "-"  <expresion>
                  | <expresion> "*"  <expresion>
                  | <expresion> "/"  <expresion>
                  | <expresion> "%"  <expresion>
                  | "-" <expresion>               %prec UMENOS
                  | "!" <expresion>
                  | <postfijo>

<postfijo>      ::= <postfijo> "." ID
                  | <postfijo> "." ID "(" <argumentos> ")"
                  | <postfijo> "[" <expresion> "]"
                  | <primario>

<primario>      ::= ID
                  | ID "(" <argumentos> ")"
                  | ENTERO | DECIMAL | CADENA | CARACTER
                  | "true" | "false" | "null"
                  | "(" <expresion> ")"
                  | "Console" "." "WriteLine" "(" <argumentos> ")"
                  | "autoria" "(" <argumentos> ")"
                  | <nativo> "." ID "(" <argumentos> ")"
                  | "new" "List" "<" <tipo> ">" "(" ")"
                  | "new" "List" "<" <tipo> ">" "(" ")" "{" <argumentos> "}"
                  | "new" ID "(" ")"
                  | "new" ID "(" ")" "{" <inicializadores> "}"

<argumentos>    ::= <lista_expresiones> | ε
<lista_expresiones> ::= <lista_expresiones> "," <expresion> | <expresion>

<inicializadores>       ::= <lista_inicializadores> | ε
<lista_inicializadores> ::= <lista_inicializadores> "," ID "=" <expresion>
                          | ID "=" <expresion>
```
