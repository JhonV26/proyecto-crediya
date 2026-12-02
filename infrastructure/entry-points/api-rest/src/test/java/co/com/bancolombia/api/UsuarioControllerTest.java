package co.com.bancolombia.api;

import co.com.bancolombia.api.dto.ErrorResponse;
import co.com.bancolombia.api.dto.UsuarioResponse;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.usuario.exceptions.DatosInvalidosException;
import co.com.bancolombia.usecase.registrarusuario.RegistrarUsuarioUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = TestConfig.class)
class UsuarioControllerTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private RegistrarUsuarioUseCase registrarUsuarioUseCase;

    private RestTestClient client;

    @BeforeEach
    void setup() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void deberiaRegistrarUsuarioYRetornar201() {
        Usuario registrado = Usuario.builder()
                .id(1L)
                .nombres("Ana")
                .apellidos("Perez")
                .fechaNacimiento(LocalDate.of(1995, 5, 20))
                .direccion("Calle 10")
                .telefono("3001234567")
                .correoElectronico("ana@correo.com")
                .salarioBase(new BigDecimal("3500000"))
                .build();

        when(registrarUsuarioUseCase.registrarUsuario(any(Usuario.class))).thenReturn(registrado);

        String body = """
                {
                  "nombres": "Ana",
                  "apellidos": "Perez",
                  "fecha_nacimiento": "1995-05-20",
                  "direccion": "Calle 10",
                  "telefono": "3001234567",
                  "correo_electronico": "ana@correo.com",
                  "salario_base": 3500000
                }
                """;

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(UsuarioResponse.class)
                .value(resp -> {
                    assertNotNull(resp);
                    assertEquals(1L, resp.getId());
                    assertEquals("Ana", resp.getNombres());
                    assertEquals("ana@correo.com", resp.getCorreoElectronico());
                });
    }

    @Test
    void deberiaRetornar400CuandoDatosSonInvalidos() {
        when(registrarUsuarioUseCase.registrarUsuario(any(Usuario.class)))
                .thenThrow(new DatosInvalidosException("El salario_base debe estar entre 0 y 15000000"));

        String body = """
                {
                  "nombres": "Ana",
                  "apellidos": "Perez",
                  "correo_electronico": "ana@correo.com",
                  "salario_base": 20000000
                }
                """;

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ErrorResponse.class)
                .value(err -> {
                    assertNotNull(err);
                    assertEquals(400, err.getStatus());
                    assertEquals("El salario_base debe estar entre 0 y 15000000", err.getMensaje());
                });
    }

    @Test
    void deberiaRetornar409CuandoCorreoYaExiste() {
        when(registrarUsuarioUseCase.registrarUsuario(any(Usuario.class)))
                .thenThrow(new CorreoYaRegistradoException("El correo electrónico ya se encuentra registrado"));

        String body = """
                {
                  "nombres": "Ana",
                  "apellidos": "Perez",
                  "correo_electronico": "ana@correo.com",
                  "salario_base": 1500000
                }
                """;

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody(ErrorResponse.class)
                .value(err -> {
                    assertNotNull(err);
                    assertEquals(409, err.getStatus());
                });
    }

    @Test
    void deberiaRetornar400CuandoSalarioNoEsNumerico() {
        String body = """
                {
                  "nombres": "Ana",
                  "apellidos": "Perez",
                  "correo_electronico": "ana@correo.com",
                  "salario_base": "no-es-numero"
                }
                """;

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ErrorResponse.class)
                .value(err -> {
                    assertNotNull(err);
                    assertEquals(400, err.getStatus());
                });
    }

    @Test
    void deberiaRetornar500ControladoCuandoOcurreErrorInesperado() {
        when(registrarUsuarioUseCase.registrarUsuario(any(Usuario.class)))
                .thenThrow(new RuntimeException("Detalle técnico interno de BD"));

        String body = """
                {
                  "nombres": "Ana",
                  "apellidos": "Perez",
                  "correo_electronico": "ana@correo.com",
                  "salario_base": 1500000
                }
                """;

        client.post()
                .uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isEqualTo(500)
                .expectBody(ErrorResponse.class)
                .value(err -> {
                    assertNotNull(err);
                    assertEquals(500, err.getStatus());
                    assertEquals("Ocurrió un error interno inesperado al procesar la solicitud", err.getMensaje());
                });
    }

    @Test
    void deberiaRetornar404CuandoRutaNoExiste() {
        client.get()
                .uri("/api/v1/no-existe")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(ErrorResponse.class)
                .value(err -> {
                    assertNotNull(err);
                    assertEquals(404, err.getStatus());
                    assertEquals("Recurso no encontrado", err.getMensaje());
                });
    }
}
