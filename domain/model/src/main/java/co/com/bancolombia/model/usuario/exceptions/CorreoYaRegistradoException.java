package co.com.bancolombia.model.usuario.exceptions;

/**
 * Excepción de dominio lanzada cuando se intenta registrar un correo electrónico que ya existe.
 */
public class CorreoYaRegistradoException extends RuntimeException {
    public CorreoYaRegistradoException(String message) {
        super(message);
    }
}
