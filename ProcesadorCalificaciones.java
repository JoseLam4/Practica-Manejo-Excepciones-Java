import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Aplicación para leer un archivo de texto con calificaciones, validar cada registro mediante el
 * manejo controlado de excepciones y calcular el promedio de las calificaciones válidas.
 */
public final class ProcesadorCalificaciones {

  private static final int CALIFICACION_MINIMA = 0;
  private static final int CALIFICACION_MAXIMA = 100;

  private ProcesadorCalificaciones() {
    // Clase principal; no debe instanciarse.
  }

  /**
   * Punto de entrada de la aplicación. Recibe la ruta del archivo de calificaciones como argumento
   * de línea de comandos y muestra el promedio de los valores válidos.
   *
   * @param args argumentos de línea de comandos; {@code args[0]} debe ser la ruta del archivo
   */
  public static void main(String[] args) {
    if (args.length != 1) {
      System.out.println("Uso:");
      System.out.println("java ProcesadorCalificaciones <archivo>");
      return;
    }

    String nombreArchivo = args[0];

    try {
      double promedio = calcularPromedio(nombreArchivo);
      System.out.printf(Locale.US, "%nPromedio de valores válidos: %.2f%n", promedio);
    } catch (FileNotFoundException e) {
      System.err.println(
          "No se encontró el archivo '" + nombreArchivo + "': " + e.getMessage());
    } catch (IOException e) {
      System.err.println(
          "Error de lectura al procesar el archivo '" + nombreArchivo + "': " + e.getMessage());
    } catch (SinDatosValidosException e) {
      System.err.println("No fue posible calcular el promedio: " + e.getMessage());
    }
  }

  /**
   * Lee un archivo de texto línea por línea, valida cada calificación e ignora los registros
   * inválidos (líneas vacías, texto no numérico o calificaciones fuera de rango), retornando el
   * promedio de los valores válidos.
   *
   * @param archivo ruta del archivo de texto con una calificación por línea
   * @return promedio aritmético de las calificaciones válidas
   * @throws FileNotFoundException si el archivo indicado no existe o no puede abrirse
   * @throws IOException si ocurre un error de entrada/salida durante la lectura
   * @throws SinDatosValidosException si el archivo no contiene ninguna calificación válida
   */
  public static double calcularPromedio(String archivo)
      throws IOException, SinDatosValidosException {
    double suma = 0;
    int contador = 0;
    int numeroLinea = 0;

    try (BufferedReader lector =
        new BufferedReader(new FileReader(archivo, StandardCharsets.UTF_8))) {
      String linea;

      while ((linea = lector.readLine()) != null) {
        numeroLinea++;
        try {
          validarLineaNoVacia(linea, numeroLinea);
          int calificacion = Integer.parseInt(linea.trim());
          validarCalificacion(calificacion);

          System.out.println("Calificación válida: " + calificacion);
          System.out.flush();
          suma += calificacion;
          contador++;
        } catch (NumberFormatException e) {
          imprimirError(
              "Dato ignorado (no numérico) en línea " + numeroLinea + ": '" + linea.trim() + "'");
        } catch (IllegalArgumentException e) {
          imprimirError("Línea ignorada: " + e.getMessage());
        } catch (CalificacionInvalidaException e) {
          imprimirError(e.getMessage() + " (línea " + numeroLinea + ")");
        }
      }
    }

    if (contador == 0) {
      throw new SinDatosValidosException(
          "El archivo '" + archivo + "' no contiene ninguna calificación válida.");
    }

    return suma / contador;
  }

  /**
   * Valida que una línea leída del archivo no esté vacía ni compuesta únicamente por espacios.
   *
   * @param linea contenido de la línea leída
   * @param numeroLinea número de línea en el archivo (iniciando en 1)
   * @throws IllegalArgumentException si la línea es nula o está en blanco
   */
  public static void validarLineaNoVacia(String linea, int numeroLinea) {
    if (linea == null || linea.isBlank()) {
      throw new IllegalArgumentException("La línea " + numeroLinea + " está vacía.");
    }
  }

  /**
   * Valida que una calificación esté dentro del rango permitido (0 a 100 inclusive).
   *
   * @param calificacion valor numérico a validar
   * @throws CalificacionInvalidaException si el valor es menor que 0 o mayor que 100
   */
  public static void validarCalificacion(int calificacion) throws CalificacionInvalidaException {
    if (calificacion < CALIFICACION_MINIMA || calificacion > CALIFICACION_MAXIMA) {
      throw new CalificacionInvalidaException(
          "Calificación fuera de rango: " + calificacion);
    }
  }

  private static void imprimirError(String mensaje) {
    System.out.flush();
    System.err.println(mensaje);
    System.err.flush();
  }
}
