/**
 * Excepción verificada (checked) que indica que el archivo procesado no contiene ninguna
 * calificación válida para calcular el promedio.
 */
public class SinDatosValidosException extends Exception {

  /**
   * Crea la excepción con un mensaje descriptivo.
   *
   * @param mensaje descripción del error por ausencia de datos válidos
   */
  public SinDatosValidosException(String mensaje) {
    super(mensaje);
  }

  /**
   * Crea la excepción con un mensaje descriptivo y la causa original.
   *
   * @param mensaje descripción del error por ausencia de datos válidos
   * @param causa excepción original que originó el problema
   */
  public SinDatosValidosException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
