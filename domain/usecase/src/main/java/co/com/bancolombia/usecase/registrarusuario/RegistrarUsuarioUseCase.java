package co.com.bancolombia.usecase.registrarusuario;

import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.usuario.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.logging.Level;
import java.util.regex.Pattern;

/**
 * Caso de uso encargado de validar las reglas de negocio y registrar nuevos usuarios solicitantes.
 */
@Log
@RequiredArgsConstructor
public class RegistrarUsuarioUseCase {

    private static final BigDecimal SALARIO_MINIMO = BigDecimal.ZERO;
    private static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UsuarioRepository usuarioRepository;

    /**
     * Valida los datos del usuario, verifica que el correo no esté duplicado y lo persiste.
     */
    public Usuario registrarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new DatosInvalidosException("Los datos del usuario son obligatorios");
        }

        Usuario normalizado = normalizar(usuario);
        log.log(Level.INFO, "Iniciando registro de usuario con correo: {0}", normalizado.getCorreoElectronico());

        validarCamposObligatorios(normalizado);
        validarFormatoCorreo(normalizado.getCorreoElectronico());
        validarSalarioBase(normalizado.getSalarioBase());
        validarFechaNacimiento(normalizado.getFechaNacimiento());

        if (usuarioRepository.existePorCorreoElectronico(normalizado.getCorreoElectronico())) {
            log.log(Level.WARNING, "Intento de registro con correo ya existente: {0}",
                    normalizado.getCorreoElectronico());
            throw new CorreoYaRegistradoException("El correo electrónico ya se encuentra registrado");
        }

        Usuario usuarioGuardado = usuarioRepository.guardar(normalizado);
        log.log(Level.INFO, "Usuario registrado exitosamente con id: {0}", usuarioGuardado.getId());
        return usuarioGuardado;
    }

    private Usuario normalizar(Usuario usuario) {
        return usuario.toBuilder()
                .nombres(limpiarTexto(usuario.getNombres()))
                .apellidos(limpiarTexto(usuario.getApellidos()))
                .direccion(limpiarTexto(usuario.getDireccion()))
                .telefono(limpiarTexto(usuario.getTelefono()))
                .correoElectronico(normalizarCorreo(usuario.getCorreoElectronico()))
                .build();
    }

    private String limpiarTexto(String valor) {
        return valor == null ? null : valor.trim();
    }

    private String normalizarCorreo(String correo) {
        return correo == null ? null : correo.trim().toLowerCase(Locale.ROOT);
    }

    private void validarCamposObligatorios(Usuario usuario) {
        if (esNuloOVacio(usuario.getNombres())) {
            throw new DatosInvalidosException("El campo nombres es obligatorio");
        }
        if (esNuloOVacio(usuario.getApellidos())) {
            throw new DatosInvalidosException("El campo apellidos es obligatorio");
        }
        if (esNuloOVacio(usuario.getCorreoElectronico())) {
            throw new DatosInvalidosException("El campo correo_electronico es obligatorio");
        }
        if (usuario.getSalarioBase() == null) {
            throw new DatosInvalidosException("El campo salario_base es obligatorio");
        }
    }

    private boolean esNuloOVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private void validarFormatoCorreo(String correo) {
        if (!EMAIL_PATTERN.matcher(correo).matches()) {
            throw new DatosInvalidosException("El formato del correo_electronico no es válido");
        }
    }

    private void validarSalarioBase(BigDecimal salarioBase) {
        if (salarioBase.compareTo(SALARIO_MINIMO) < 0 || salarioBase.compareTo(SALARIO_MAXIMO) > 0) {
            throw new DatosInvalidosException("El salario_base debe estar entre 0 y 15000000");
        }
    }

    private void validarFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento != null && fechaNacimiento.isAfter(LocalDate.now())) {
            throw new DatosInvalidosException("La fecha_nacimiento no puede ser futura");
        }
    }
}
