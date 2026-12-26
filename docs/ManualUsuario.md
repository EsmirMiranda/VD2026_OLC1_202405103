# Manual de usuario: C#Lite IDE

## 1. Iniciar el programa

1. Instalar Java 11 o superior.
2. En la carpeta del proyecto, ejecutar `compilar.bat` una sola vez para crear `CSharpLite.jar`.
3. Abrir el IDE con `ejecutar.bat` o con `java -jar CSharpLite.jar`.

## 2. Partes de la ventana

| Zona | Descripción |
|---|---|
| Menú **Archivo** | Nuevo (Ctrl+N), Abrir (Ctrl+O), Guardar (Ctrl+S), Guardar como, Cerrar pestaña (Ctrl+W), Salir. |
| Menú **Herramientas** | Ejecutar (F5) y Limpiar consola. |
| Menú **Reportes** | Reporte de errores, reporte de tokens, tabla de símbolos y reporte de AST. |
| Barra de herramientas | Accesos rápidos a las opciones anteriores. |
| Editor | Pestañas, una por archivo. Muestra los números de línea y resalta la línea actual. Una pestaña con `*` tiene cambios sin guardar. |
| Consola | Parte inferior. Muestra lo que imprimen `Console.WriteLine` y `autoria`, los errores semánticos (primero los hallados antes de ejecutar y luego los que ocurren durante la ejecución) y un resumen al terminar. |
| Barra de estado | Línea y columna del cursor y ruta del archivo actual. |

## 3. Trabajar con archivos

- **Nuevo:** abre una pestaña en blanco.
- **Abrir:** permite elegir uno o varios archivos `.csl`; cada uno se abre en su propia pestaña.
- **Guardar:** guarda la pestaña actual. Si es un archivo nuevo, pide nombre y agrega la extensión `.csl`.
- **Cerrar pestaña / Salir:** si hay cambios sin guardar, pregunta si se desean guardar.

## 4. Ejecutar

Presionar **Ejecutar** o **F5**. El intérprete hace el análisis léxico, sintáctico y semántico del
archivo de la pestaña activa y lo ejecuta:

1. Se registran las clases y funciones.
2. Se revisa la semántica de todo el código, aunque no se use.
3. Se ejecutan las declaraciones e instrucciones globales en orden.
4. Si existe `void Main()`, se ejecuta.

Si hay errores sintácticos, el programa no se ejecuta y la consola los muestra. Los errores
semánticos no detienen la ejecución: se registran y se continúa con la siguiente sentencia.

Ejemplo:

```csharp
int Suma(int a, int b) {
    return a + b;
}

void Main() {
    var resultado = Suma(3, 7);
    Console.WriteLine("Resultado:", resultado);
}
```

Salida en consola:

```
Resultado: 10

>> Ejecución finalizada sin errores.
```

## 5. Reportes

Los reportes se generan a partir de la última ejecución. Cada uno se abre en una ventana dentro del IDE y
además se guarda como HTML en la carpeta `reportes/`. El botón **Abrir en navegador** abre ese archivo.

| Reporte | Contenido |
|---|---|
| Errores | No., tipo (Léxico, Sintáctico, Semántico), descripción, línea y columna. |
| Tokens | No., lexema, tipo, línea y columna de cada token reconocido. |
| Tabla de símbolos | Variables, parámetros, funciones, clases, atributos y métodos con su tipo, ámbito, valor final, línea y columna. |
| AST | Árbol de sintaxis abstracta dibujado con ramas (`├──`, `└──`). |

## 6. Ejecutar desde la terminal

```bat
java -jar CSharpLite.jar archivo.csl
java -jar CSharpLite.jar archivo.csl --ast
```

La primera forma imprime la salida y los errores. La segunda imprime además el AST.

## 7. Archivos de prueba

La carpeta `pruebas/` contiene ejemplos listos para abrir:

| Archivo | Qué prueba |
|---|---|
| `CSharpLite_Facil_2.csl`, `CSharpLite_Intermedio_2.csl`, `CSharpLite_Dificil_2.csl` | Calificación por criterios de la Fase 1. No tienen `Main`, así que ese error es esperado. |
| `fase2_requisitos.csl` | `switch`, `foreach`, `return`, listas, matrices, clases y funciones. Termina sin errores. |
| `fase2_errores.csl` | Errores semánticos de la Fase 2. Reporta 9 errores. |
