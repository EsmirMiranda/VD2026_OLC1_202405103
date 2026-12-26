# VD2026_OLC1_202405103

Proyecto único de **Organización de Lenguajes y Compiladores 1**, Escuela de Vacaciones Diciembre 2026.
Universidad de San Carlos de Guatemala, Facultad de Ingeniería.

## C#Lite

Intérprete del lenguaje **C#Lite**, un subconjunto de C#, con su propio IDE. El analizador léxico se
genera con **JFlex**, el sintáctico con **CUP** y todo el intérprete y la interfaz están hechos en **Java**.

El intérprete:

1. Hace el análisis léxico y registra los tokens y errores léxicos.
2. Hace el análisis sintáctico, construye el Árbol de Sintaxis Abstracta (AST) y se recupera de errores.
3. Recorre el AST, valida las reglas semánticas (tipos, ámbitos, declaraciones) de todo el código,
   aunque no se use, y ejecuta el programa.
4. Genera los reportes de errores, tokens, tabla de símbolos y AST.

### Funcionalidades implementadas

| Fase 1 | Estado |
|---|---|
| Identificadores, case sensitive, comentarios `//` y `/* */` | ✔ |
| Tipos `int`, `double`, `string`, `bool`, `char`, tipado estático, `null` | ✔ |
| Declaraciones (`Tipo id`, `Tipo id = expr`, `var id = expr`), asignaciones `=`, `+=`, `-=` | ✔ |
| Bloques y ámbitos con ocultamiento de variables | ✔ |
| Aritméticos `+ - * / %`, negación unaria, comparaciones, lógicos y precedencia | ✔ |
| `if / else if / else`, `while`, `for`, `i++`, `i--`, `break`, `continue` | ✔ |
| Funciones con parámetros y `return`, recursión | ✔ |
| `Console.WriteLine`, `int.Parse`, `double.Parse`, `GetType()` | ✔ |
| Reporte de errores y tabla de tokens | ✔ |

| Fase 2 | Estado |
|---|---|
| `switch - case`, `foreach`, `return` | ✔ |
| Listas `List<T>`: creación, `Add`, `Count`, `IndexOf`, `string.Join`, acceso por índice | ✔ |
| Listas multidimensionales | ✔ |
| Clases con atributos y métodos | ✔ |
| Funciones y parámetros | ✔ |
| Reporte de tabla de símbolos y reporte de AST | ✔ |

Además, `autoria(...)` es una palabra reservada que imprime igual que `Console.WriteLine(...)`.

## Requisitos

- Java 11 o superior (probado con OpenJDK 25).
- Las librerías ya están en `lib/`: `jflex-1.9.1.jar`, `java-cup-11b.jar` y `java-cup-11b-runtime.jar`.

## Cómo ejecutarlo

En Windows, desde la carpeta del proyecto:

```bat
compilar.bat     :: compila y crea CSharpLite.jar
ejecutar.bat     :: abre el IDE
```

O directamente:

```bat
java -jar CSharpLite.jar                               :: abre el IDE
java -jar CSharpLite.jar pruebas\fase2_requisitos.csl  :: ejecuta un archivo en la terminal
```

Si se modifica `Lexer.jflex` o `Parser.cup`, hay que regenerar los analizadores con `generar.bat` y
luego volver a compilar.

### Desde VS Code

Con el *Extension Pack for Java* instalado, abrir la carpeta del proyecto. `.vscode/settings.json` ya
configura `src` como carpeta de fuentes y la librería de CUP. En *Ejecutar y depurar* hay dos opciones:
**Abrir IDE C#Lite** y **Ejecutar archivo .csl abierto (consola)**.

## Estructura

```
src/
  analizadores/   Lexer.jflex, Parser.cup y los archivos generados (Lexer, Parser, sym)
  arbol/          Nodos del AST (Programa, Instruccion, Expresion, NodoAst)
    expresiones/  Literales, operaciones, llamadas, accesos, listas, objetos
    instrucciones/ Declaración, asignación, if, while, for, foreach, switch, funciones, clases
  entorno/        Tipos, valores, símbolos, entornos (ámbitos) y contexto de ejecución
  errores/        Errores léxicos, sintácticos y semánticos
  interprete/     Orquesta el análisis y la ejecución
  reportes/       Tokens y generación de reportes HTML
  gui/            Interfaz gráfica (Swing)
pruebas/          Programas .csl de prueba
docs/             Manual técnico, manual de usuario y gramática
lib/              JFlex y CUP
```

## Documentación

- [Manual de usuario](docs/ManualUsuario.md)
- [Manual técnico](docs/ManualTecnico.md)
- [Gramática](docs/Gramatica.md) (archivos fuente: `src/analizadores/Lexer.jflex` y `src/analizadores/Parser.cup`)

## Autor

Esmir Miranda, carné 202405103.
