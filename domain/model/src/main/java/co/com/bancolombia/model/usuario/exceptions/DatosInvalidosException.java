package co.com.bancolombia.model.usuario.exceptions;

/**
 * Excepción de dominio lanzada cuando los datos suministrados para un usuario no cumplen las reglas de validación.
 */
public class DatosInvalidosException extends RuntimeException {
    public DatosInvalidosException(String message) {
        super(message);
    }
}
