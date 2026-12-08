# Práctica: Manejo de Excepciones en Java — `ProcesadorCalificaciones`

**Estudiante:** Tirado Lam José Carlos  
**Matrícula:** 225213509  
**Curso:** Desarrollo de Sistemas III — Universidad de Sonora

---

## 1. Descripción y archivos entregables

Esta aplicación lee un archivo de texto con calificaciones recibido por línea de comandos, valida cada línea manejando errores de forma controlada (`try`, `catch`, `try-with-resources`, `throw`, `throws` y excepciones personalizadas) y calcula el promedio de los valores válidos. Incluye el **reto final** completo.

| Archivo | Descripción |
| --- | --- |
| `ProcesadorCalificaciones.java` | Clase principal que recibe el archivo por argumento, lee con `try-with-resources`, valida registros y calcula el promedio. |
| `CalificacionInvalidaException.java` | Excepción personalizada (*checked*) para calificaciones fuera del rango `0` a `100`. |
| `SinDatosValidosException.java` | Excepción personalizada (*checked*, reto final) cuando el archivo no contiene ninguna calificación válida. |
| `calificaciones.txt` | Archivo de prueba principal con calificaciones válidas, texto no numérico (`abc`) y valores fuera de rango (`110`, `-5`). |
| `calificaciones_con_vacias.txt` | Archivo de prueba adicional que incluye líneas vacías, texto no numérico y valores fuera de rango. |
| `calificaciones_sin_validos.txt` | Archivo de prueba adicional sin ninguna calificación válida para probar `SinDatosValidosException`. |

### Compilación y ejecución

```bash
javac -encoding UTF-8 *.java
java ProcesadorCalificaciones calificaciones.txt
```

---

## 2. Evidencia de las ejecuciones

### Caso 1: Compilación y ejecución con `calificaciones.txt`
Procesa 8 registros (`85`, `90`, `abc`, `78`, `110`, `72`, `-5`, `95`), ignora el texto no numérico y los valores fuera de rango, y obtiene el promedio esperado de **84.00**:

![Evidencia 1: Compilación y ejecución con calificaciones.txt](evidencias/evidencia1_calificaciones.png)

### Caso 2: Líneas vacías y archivo sin datos válidos (`SinDatosValidosException`)
Prueba el manejo de líneas vacías (`IllegalArgumentException`), datos inválidos y el lanzamiento controlado de `SinDatosValidosException` cuando ningún registro es válido:

![Evidencia 2: Líneas vacías y SinDatosValidosException](evidencias/evidencia2_lineas_vacias_y_sin_validos.png)

### Caso 3: Ejecución sin argumentos y archivo inexistente (`FileNotFoundException`)
Muestra el mensaje de uso cuando no se proporciona el archivo y captura específicamente `FileNotFoundException` cuando el archivo no existe:

![Evidencia 3: Uso sin argumentos y archivo inexistente](evidencias/evidencia3_uso_y_archivo_inexistente.png)

---

## 3. Excepciones *checked* y *unchecked* en la solución

En Java, las excepciones derivadas de `Exception` (que no heredan de `RuntimeException`) son **verificadas (*checked*)**: el compilador exige declararlas con `throws` o capturarlas con `try-catch`, pues representan condiciones recuperables que el llamador debe anticipar. Las derivadas de `RuntimeException` son **no verificadas (*unchecked*)**: no requieren declaración obligatoria y suelen indicar errores de formato, argumentos inválidos o programación.

| Excepción | Tipo | Jerarquía | Dónde se usa en la solución |
| --- | --- | --- | --- |
| `FileNotFoundException` | **Checked** | `Exception` → `IOException` → `FileNotFoundException` | Se lanza al intentar abrir un archivo inexistente con `FileReader`; se propaga desde `calcularPromedio` y se captura específicamente en `main` antes que `IOException`. |
| `IOException` | **Checked** | `Exception` → `IOException` | Se lanza ante fallos de lectura/cierre en `BufferedReader`; se declara con `throws IOException` en `calcularPromedio` y se captura en `main`. |
| `CalificacionInvalidaException` | **Checked** | `Exception` → `CalificacionInvalidaException` | Excepción personalizada lanzada con `throw` en `validarCalificacion()` cuando el valor es `< 0` o `> 100`; se captura dentro del ciclo de lectura para informar el error y continuar con las demás líneas. |
| `SinDatosValidosException` | **Checked** | `Exception` → `SinDatosValidosException` | Excepción personalizada lanzada con `throw` en `calcularPromedio()` cuando `contador == 0`; se declara con `throws` y se captura en `main` para evitar dividir entre cero (`NaN`). |
| `NumberFormatException` | **Unchecked** | `RuntimeException` → `IllegalArgumentException` → `NumberFormatException` | La lanza `Integer.parseInt()` cuando una línea no representa un entero válido (ej. `abc`); se captura antes que `IllegalArgumentException` para reportar el dato no numérico y continuar. |
| `IllegalArgumentException` | **Unchecked** | `RuntimeException` → `IllegalArgumentException` | Se lanza con `throw` en `validarLineaNoVacia()` cuando una línea está vacía o contiene solo espacios; se captura después de `NumberFormatException` para ignorar la línea y continuar. |

---

## 4. Validaciones, Code Review y lista de buenas prácticas

### Validaciones implementadas (Actividad 2)

| Condición | Excepción | Mensaje |
| --- | --- | --- |
| Línea vacía | `IllegalArgumentException` | `La línea <n> está vacía.` |
| Valor no numérico | `NumberFormatException` | `Dato ignorado (no numérico) en línea <n>: '<valor>'` |
| Valor `< 0` | `CalificacionInvalidaException` | `Calificación fuera de rango: <valor> (línea <n>)` |
| Valor `> 100` | `CalificacionInvalidaException` | `Calificación fuera de rango: <valor> (línea <n>)` |
| Sin datos válidos | `SinDatosValidosException` | `El archivo '<archivo>' no contiene ninguna calificación válida.` |

### Code Review (Sección 16)
En el fragmento `try { int numero = Integer.parseInt(valor); } catch (Throwable e) {}` existen cuatro problemas graves:
1. Captura `Throwable`, lo cual intercepta incluso errores fatales de la JVM (`Error` como `OutOfMemoryError`).
2. Ignora completamente la excepción (bloque `catch` vacío), ocultando fallos silenciosamente.
3. No usa una excepción específica (`NumberFormatException`).
4. No proporciona información del error al usuario ni al registro.

**Versión mejorada:**
```java
try {
  int numero = Integer.parseInt(valor.trim());
} catch (NumberFormatException e) {
  System.err.println("Formato numérico inválido: '" + valor + "' (" + e.getMessage() + ")");
}
```

### Verificación de buenas prácticas (Sección 18)

| Buena práctica | Cumple |
| --- | :---: |
| Utiliza excepciones específicas | ☑ |
| No captura `Throwable` | ☑ |
| No ignora excepciones | ☑ |
| Usa mensajes descriptivos | ☑ |
| Captura primero excepciones específicas | ☑ |
| Utiliza `try-with-resources` | ☑ |
| Documenta `throws` (Javadoc `@throws`) | ☑ |
| No utiliza `throws Exception` sin necesidad | ☑ |

---

## 5. Respuestas a las preguntas de reflexión

1. **¿Qué diferencia existe entre lanzar y capturar una excepción?**  
   *Lanzar* una excepción consiste en crear un objeto de error y entregarlo al entorno de ejecución (mediante `throw` o automáticamente por la JVM) para señalar que ocurrió una condición anormal que el punto actual no puede resolver. *Capturar* una excepción consiste en interceptar ese objeto en un bloque `catch` para decidir cómo recuperarse, informar el error o liberar recursos sin que el programa aborte abruptamente.

2. **¿Qué función tiene `try`?**  
   Delimita el bloque de código en el que se ejecutan operaciones susceptibles de generar una excepción, indicando al entorno de ejecución que vigile ese segmento para redirigir el flujo a un manejador adecuado si ocurre un fallo.

3. **¿Qué función tiene `catch`?**  
   Define el manejador para un tipo específico de excepción lanzada dentro del bloque `try` asociado, permitiendo ejecutar acciones de recuperación, registro o notificación al usuario.

4. **¿Cuándo resulta útil `finally`?**  
   Resulta útil cuando se requiere garantizar la ejecución de código de limpieza (cerrar recursos que no implementan `AutoCloseable`, liberar bloqueos, restaurar estados) sin importar si el bloque `try` terminó normalmente o lanzó una excepción.

5. **¿Qué ventaja tiene `try-with-resources`?**  
   Cierra automáticamente todos los recursos que implementan `AutoCloseable` al salir del bloque `try` (haya o no excepción), elimina el código repetitivo y propenso a errores de `finally` con `close()` anidados, y preserva adecuadamente las excepciones suprimidas (*suppressed exceptions*).

6. **¿Cuál es la diferencia entre `throw` y `throws`?**  
   `throw` es una instrucción usada **dentro del cuerpo de un método** para lanzar explícitamente una instancia concreta de excepción (`throw new CalificacionInvalidaException(...)`). `throws` es una cláusula en la **firma de un método** que declara qué excepciones verificadas puede propagar hacia su llamador (`throws IOException, SinDatosValidosException`).

7. **¿Por qué conviene utilizar excepciones específicas?**  
   Porque permiten reaccionar de manera diferenciada a cada tipo de error (por ejemplo, reintentar o pedir otro archivo ante `FileNotFoundException`, frente a omitir un registro ante `NumberFormatException`), evitan ocultar fallos inesperados y hacen el código mucho más legible y fácil de depurar.

8. **¿Cuándo tiene sentido crear una excepción personalizada?**  
   Cuando se necesita representar una regla o situación de error propia del dominio de la aplicación (como `CalificacionInvalidaException` o `SinDatosValidosException`) que las excepciones estándar de Java no describen con suficiente precisión semántica, o cuando el llamador debe distinguir y manejar ese fallo de forma particular.

9. **¿Por qué no se recomienda capturar `Throwable`?**  
   Porque `Throwable` es la superclase tanto de `Exception` como de `Error`. Capturarlo atrapa fallos graves de la máquina virtual (`OutOfMemoryError`, `StackOverflowError`, `VirtualMachineError`) de los cuales la aplicación no debe ni puede recuperarse normalmente, ocultando problemas críticos del sistema.

10. **¿Qué efecto tiene ignorar una excepción?**  
    Oculta la causa real de los fallos, provoca que el programa continúe operando con datos incompletos o en un estado inconsistente, dificulta enormemente la depuración y puede provocar errores más graves en etapas posteriores lejos del origen real del problema.

11. **¿Qué información debería proporcionar un buen mensaje de excepción?**  
    Debe explicar de forma clara y concisa **qué ocurrió**, **dónde ocurrió** (por ejemplo, nombre del archivo y número de línea) y **qué valor o condición provocó el problema**, sin exponer información sensible.

12. **¿En qué casos conviene propagar una excepción en lugar de capturarla inmediatamente?**  
    Cuando el método actual no tiene suficiente contexto para decidir cómo recuperarse o cómo reportar el error al usuario (por ejemplo, un método de cálculo o acceso a datos como `calcularPromedio`), por lo que resulta más limpio propagarla con `throws` hacia una capa superior (`main` o la interfaz de usuario) que sí sabe cómo responder.
