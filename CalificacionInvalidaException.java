/**
 * Excepción verificada (checked) que indica que una calificación se encuentra fuera del rango
 * permitido (0 a 100).
 */
public class CalificacionInvalidaException extends Exception {

  /**
   * Crea la excepción con un mensaje descriptivo.
   *
   * @param mensaje descripción del motivo por el cual la calificación es inválida
   */
  public CalificacionInvalidaException(String mensaje) {
    super(mensaje);
  }

  /**
   * Crea la excepción con un mensaje descriptivo y la causa original.
   *
   * @param mensaje descripción del motivo por el cual la calificación es inválida
   * @param causa excepción original que originó el problema
   */
  public CalificacionInvalidaException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
