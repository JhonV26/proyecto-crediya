package co.com.bancolombia.usecase.registrarusuario;

import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.usuario.exceptions.DatosInvalidosException;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarUsuarioUseCaseTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private RegistrarUsuarioUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegistrarUsuarioUseCase(usuarioRepository);
    }

    private Usuario crearUsuarioValido() {
        return Usuario.builder()
                .nombres("  Ana Maria ")
                .apellidos(" Perez Gomez ")
                .fechaNacimiento(LocalDate.of(1995, 5, 20))
                .direccion(" Calle 10 # 20-30 ")
                .telefono(" 3001234567 ")
                .correoElectronico(" Ana.Perez@Correo.com ")
                .salarioBase(new BigDecimal("3500000"))
                .build();
    }

    @Test
    void deberiaRegistrarUsuarioExitosamenteYNormalizarCampos() {
        Usuario entrada = crearUsuarioValido();
        when(usuarioRepository.existePorCorreoElectronico("ana.perez@correo.com")).thenReturn(false);
        when(usuarioRepository.guardar(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            return u.toBuilder().id(1L).build();
        });

        Usuario resultado = useCase.registrarUsuario(entrada);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Ana Maria", resultado.getNombres());
        assertEquals("Perez Gomez", resultado.getApellidos());
        assertEquals("ana.perez@correo.com", resultado.getCorreoElectronico());

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).guardar(captor.capture());
        assertEquals("Calle 10 # 20-30", captor.getValue().getDireccion());
        assertEquals("3001234567", captor.getValue().getTelefono());
    }

    @Test
    void deberiaAceptarSalarioEnLimitesPermitidos() {
        Usuario salarioCero = crearUsuarioValido().toBuilder().salarioBase(BigDecimal.ZERO).build();
        Usuario salarioMax = crearUsuarioValido().toBuilder().salarioBase(new BigDecimal("15000000")).build();

        when(usuarioRepository.existePorCorreoElectronico("ana.perez@correo.com")).thenReturn(false);
        when(usuarioRepository.guardar(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(BigDecimal.ZERO, useCase.registrarUsuario(salarioCero).getSalarioBase());
        assertEquals(new BigDecimal("15000000"), useCase.registrarUsuario(salarioMax).getSalarioBase());
    }

    @Test
    void deberiaFallarSiUsuarioEsNulo() {
        assertThrows(DatosInvalidosException.class, () -> useCase.registrarUsuario(null));
        verify(usuarioRepository, never()).guardar(any());
    }

    @Test
    void deberiaFallarSiCamposObligatoriosEstanVaciosONulos() {
        Usuario sinNombres = crearUsuarioValido().toBuilder().nombres("   ").build();
        Usuario sinApellidos = crearUsuarioValido().toBuilder().apellidos(null).build();
        Usuario sinCorreo = crearUsuarioValido().toBuilder().correoElectronico("").build();
        Usuario sinSalario = crearUsuarioValido().toBuilder().salarioBase(null).build();

        assertThrows(DatosInvalidosException.class, () -> useCase.registrarUsuario(sinNombres));
        assertThrows(DatosInvalidosException.class, () -> useCase.registrarUsuario(sinApellidos));
        assertThrows(DatosInvalidosException.class, () -> useCase.registrarUsuario(sinCorreo));
        assertThrows(DatosInvalidosException.class, () -> useCase.registrarUsuario(sinSalario));
        verify(usuarioRepository, never()).guardar(any());
    }

    @Test
    void deberiaFallarSiCorreoTieneFormatoInvalido() {
        Usuario correoInvalido = crearUsuarioValido().toBuilder().correoElectronico("correo-sin-arroba").build();

        assertThrows(DatosInvalidosException.class, () -> useCase.registrarUsuario(correoInvalido));
        verify(usuarioRepository, never()).existePorCorreoElectronico(any());
        verify(usuarioRepository, never()).guardar(any());
    }

    @Test
    void deberiaFallarSiSalarioEstaFueraDeRango() {
        Usuario salarioNegativo = crearUsuarioValido().toBuilder().salarioBase(new BigDecimal("-1")).build();
        Usuario salarioExcesivo = crearUsuarioValido().toBuilder().salarioBase(new BigDecimal("15000000.01")).build();

        assertThrows(DatosInvalidosException.class, () -> useCase.registrarUsuario(salarioNegativo));
        assertThrows(DatosInvalidosException.class, () -> useCase.registrarUsuario(salarioExcesivo));
        verify(usuarioRepository, never()).guardar(any());
    }

    @Test
    void deberiaFallarSiFechaNacimientoEsFutura() {
        Usuario fechaFutura = crearUsuarioValido().toBuilder()
                .fechaNacimiento(LocalDate.now().plusDays(1))
                .build();

        assertThrows(DatosInvalidosException.class, () -> useCase.registrarUsuario(fechaFutura));
        verify(usuarioRepository, never()).guardar(any());
    }

    @Test
    void deberiaFallarSiCorreoYaExiste() {
        Usuario entrada = crearUsuarioValido();
        when(usuarioRepository.existePorCorreoElectronico("ana.perez@correo.com")).thenReturn(true);

        assertThrows(CorreoYaRegistradoException.class, () -> useCase.registrarUsuario(entrada));
        verify(usuarioRepository, never()).guardar(any());
    }
}
