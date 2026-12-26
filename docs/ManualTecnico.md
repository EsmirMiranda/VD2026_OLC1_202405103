# Manual técnico: intérprete de C#Lite

## 1. Tecnologías

| Herramienta | Uso |
|---|---|
| Java 11+ | Lenguaje de todo el sistema (intérprete e interfaz Swing). |
| JFlex 1.9.1 | Genera el analizador léxico `Lexer.java` a partir de `Lexer.jflex`. |
| CUP 11b | Genera el analizador sintáctico LALR(1) `Parser.java` y `sym.java` a partir de `Parser.cup`. |

## 2. Flujo general

```
código .csl ─► Lexer (JFlex) ─► Parser (CUP) ─► AST (Programa) ─► Programa.ejecutar(Contexto)
                  │                 │                                      │
              tokens y          errores                         salida de consola, errores
           errores léxicos    sintácticos                     semánticos y tabla de símbolos
```

La clase `interprete.Interprete` coordina todo y devuelve un `Resultado` con la salida, los tokens, los
errores, los símbolos y el AST. La ejecución corre en un hilo con pila de 512 MB para permitir recursión
profunda; un desbordamiento de pila se reporta como error semántico.

## 3. Paquetes

| Paquete | Contenido |
|---|---|
| `analizadores` | `Lexer.jflex`, `Parser.cup` y los archivos generados. |
| `arbol` | Clases base del AST: `Nodo`, `Instruccion`, `Expresion`, `Programa`, `NodoAst` (para el reporte), `Senal` (break/continue) y `Retorno`. |
| `arbol.expresiones` | `Literal`, `Identificador`, `Operacion`, `Unaria`, `Llamada`, `Imprimir` (Console.WriteLine y autoria), `FuncionNativa` (int.Parse, double.Parse, string.Join), `LlamadaMetodo`, `AccesoAtributo`, `AccesoIndice`, `NuevaLista`, `NuevoObjeto`. |
| `arbol.instrucciones` | `Declaracion`, `Asignacion`, `SentenciaExpresion`, `Bloque`, `If`, `While`, `For`, `Foreach`, `Switch`/`Caso`, `Transferencia` (break, continue, return), `Funcion`, `Parametro`, `Clase`. |
| `entorno` | `Tipo`/`TipoDato`, `Valor`, `Simbolo`, `Entorno` (ámbito), `Ambito` (ámbito del análisis previo, solo con tipos), `Contexto` (estado global), `Instancia`, `Tipos` (compatibilidad), `Formato` (impresión). |
| `errores` | `ErrorCompi` (error reportado), `ErrorSemantico` (excepción del intérprete), `AbortarEjecucion`. |
| `reportes` | `Token` y `GeneradorReportes` (HTML). |
| `gui` | `Main`, `VentanaPrincipal`, `PestanaEditor`, `NumerosLinea`. |

## 4. Análisis léxico (`Lexer.jflex`)

- Directivas: `%cup`, `%unicode`, `%line`, `%column`, clase pública `Lexer`.
- Cada token reconocido se guarda en `tokens` (lexema, tipo, línea, columna) para el reporte.
- Los símbolos se crean con `new Symbol(tipo, linea, columna, valor)`, de modo que `left` es la línea y
  `right` la columna.
- Palabras reservadas (case sensitive): `int double string bool char void var true false null if else
  switch case default for while foreach in break continue return class new List Console WriteLine
  autoria`.
- Expresiones regulares principales:

| Token | Expresión |
|---|---|
| `ENTERO` | `[0-9]+` (se valida que quepa en int) |
| `DECIMAL` | `[0-9]+ "." [0-9]+` |
| `ID` | `[a-zA-Z_][a-zA-Z0-9_]*` |
| `CADENA` | `\" ([^\"\\\r\n] \| \\.)* \"` (se procesan los escapes `\" \\ \n \r \t \'`) |
| `CARACTER` | `\' ([^\'\\\r\n] \| \\.) \'` |
| Comentario de línea | `"//" [^\r\n]*` |
| Comentario multilínea | estado `COMENTARIO` entre `/*` y `*/` |

- Errores léxicos: cualquier otro carácter (`[^]`), cadenas sin cerrar, comentarios sin cerrar,
  secuencias de escape inválidas y enteros fuera de rango. El analizador registra el error y continúa.

## 5. Análisis sintáctico (`Parser.cup`)

- Gramática LALR(1) sin conflictos (CUP reporta *0 conflicts*). La gramática completa está en
  [Gramatica.md](Gramatica.md).
- La precedencia de operadores se declara con `precedence`, de menor a mayor:
  `||`, `&&`, `== !=`, `< > <= >=`, `+ -`, `* / %`, `! -unario` (derecha).
- Cada producción construye el nodo del AST correspondiente.
- Recuperación de errores: `instruccion ::= error PYC` y `miembro ::= error PYC`. Los métodos
  `syntax_error` y `unrecovered_syntax_error` agregan el error a la lista `errores`.
- Una expresión usada como sentencia solo es válida si es una llamada; si no, se reporta un error sintáctico.

## 6. Representación de tipos y valores

- `Tipo` tiene un `TipoDato` base (`INT, DOUBLE, STRING, BOOL, CHAR, VOID, NULL, LIST, CLASS`), el tipo de
  elemento para listas y el nombre para clases. `toString()` devuelve `int`, `List<int>`, `Persona`, etc.
- `Valor` guarda el `Tipo` y el objeto de Java: `Integer`, `Double`, `String`, `Boolean`, `Character`,
  `List<Valor>` o `Instancia`. `Valor.NULO` representa null y `Valor.VOID` el resultado de una función void.
- Valores por defecto: `0`, `0.0`, `""`, `false`, `'\0'` y `null` para listas y clases.
- `Tipos.convertir` aplica las reglas de asignación: mismo tipo, int a double implícito, null solo en
  referencias. Cualquier otra combinación lanza `ErrorSemantico`.

## 7. Entornos y ámbitos

- `Entorno` tiene una tabla `HashMap<String, Simbolo>` y una referencia al padre. `buscar` sube por la
  cadena de padres; `existeLocal` solo revisa el entorno actual (para detectar duplicados).
- Cada `Bloque` crea un entorno hijo, por eso una variable interna oculta a la externa y deja de existir
  al salir del bloque.
- Banderas heredadas: `enCiclo`, `enSwitch`, `enFuncion`, `tipoRetorno` e `instancia`. Sirven para validar
  `break`, `continue` y `return`.
- Una función crea un entorno cuyo padre es el global, de modo que no ve variables locales de quien la llama.
  Un método además tiene un entorno intermedio con los atributos de la instancia.
- `Contexto` guarda el entorno global, las funciones, las clases, la salida de consola, la lista de errores
  y los símbolos para el reporte.

## 8. Ejecución

`Programa.ejecutar`:

1. Registra las clases y luego las funciones (valida nombres repetidos).
2. Hace el análisis semántico previo: llama a `verificar(Ambito)` en todos los nodos, incluidas las
   funciones y clases que nunca se usan.
3. Ejecuta en orden las instrucciones globales (declaraciones y sentencias).
4. Si existe `Main`, valida que sea `void` sin parámetros y la invoca.

Cada `Instruccion.ejecutar` devuelve `null` o una señal: `Senal.BREAK`, `Senal.CONTINUE` o un `Retorno`.
Los ciclos consumen `BREAK`/`CONTINUE`, el `switch` consume `BREAK` y `Funcion.invocar` consume el `Retorno`
y valida su tipo.

Los errores semánticos se lanzan como `ErrorSemantico`. `Bloque.ejecutarLista` los captura por sentencia,
los registra en el contexto (y en la consola) y sigue con la siguiente sentencia. Si se superan 500 errores
la ejecución se detiene. Los ciclos tienen un límite de 10 millones de iteraciones para detectar ciclos infinitos.

### Análisis semántico previo

`Expresion.verificar` devuelve el tipo de la expresión sin ejecutarla e `Instruccion.verificar` revisa la
sentencia. `Ambito` funciona como `Entorno`, pero guarda tipos en lugar de valores. Si un tipo no se puede
determinar por un error ya reportado se usa `Tipo.DESCONOCIDO`, que evita errores en cascada.

`Instruccion.termina` indica si una sentencia nunca deja continuar con la siguiente. Se usa para exigir que
cada `case` acabe en `break` o `return` y que una función con tipo retorne un valor en todos sus caminos.

Los errores previos se registran con `Contexto.errorPrevio`. Si el mismo error vuelve a ocurrir al ejecutar,
`Contexto.error` no lo repite. Los que dependen de valores (división entre cero, índice fuera de rango,
referencias null) solo se detectan al ejecutar.

### Reglas semánticas principales

| Regla | Dónde |
|---|---|
| Tipos de `+ - * / %`, división y módulo entre cero | `Operacion.aritmetica` |
| `== !=` y `< > <= >=` por tipo | `Operacion.iguales`, `Operacion.relacional` |
| `&& \|\| !` solo con bool (cortocircuito) | `Operacion.evaluar`, `Unaria` |
| Operaciones con null | `Operacion.verificarNoNulo`, `Unaria` |
| Variable no declarada o duplicada en el ámbito | `Identificador.simbolo`, `Declaracion` |
| `var` sin tipo inferible | `Declaracion` |
| Asignación con tipo incompatible | `Tipos.convertir` |
| Condición no booleana | `Condiciones.evaluar` |
| break/continue/return fuera de lugar | `Transferencia` |
| Cantidad y tipo de argumentos | `Funcion.verificarLlamada`, `Funcion.invocar` |
| Retorno en todos los caminos | `Funcion.verificar` |
| Variable local con el nombre de un parámetro | `Declaracion` (comparten ámbito) |
| `case` literal, sin repetir y terminado en break o return | `Switch.verificar` |
| Índice fuera de rango | `AccesoIndice.obtenerIndice` |

## 9. Reportes

- **Tokens:** lista `Lexer.tokens`.
- **Errores:** errores léxicos, sintácticos y semánticos en ese orden.
- **Tabla de símbolos:** `Contexto.registrarSimbolo` guarda cada declaración (sin repetir la misma
  declaración ejecutada varias veces en un ciclo) con su valor final.
- **AST:** cada nodo implementa `ast()` y devuelve un `NodoAst`; `NodoAst.dibujar()` lo imprime con ramas.

`GeneradorReportes` produce el HTML y lo guarda en `reportes/`.

## 10. Interfaz gráfica

- `VentanaPrincipal`: menú, barra de herramientas, `JTabbedPane` con los editores, consola y barra de estado.
  La ejecución corre en un `SwingWorker` para no congelar la ventana.
- `PestanaEditor`: `JTextArea` con su archivo, estado de modificado y cálculo de línea y columna del cursor.
- `NumerosLinea`: componente que dibuja los números de línea y resalta la línea actual.

## 11. Compilación

```bat
generar.bat    :: regenera Lexer.java, Parser.java y sym.java
compilar.bat   :: compila src/ en bin/ y crea CSharpLite.jar
```

Comandos equivalentes:

```bat
java -cp "lib\jflex-1.9.1.jar;lib\java-cup-11b-runtime.jar" jflex.Main -d src\analizadores src\analizadores\Lexer.jflex
java -cp lib\java-cup-11b.jar java_cup.Main -destdir src\analizadores -parser Parser -symbols sym src\analizadores\Parser.cup
```
