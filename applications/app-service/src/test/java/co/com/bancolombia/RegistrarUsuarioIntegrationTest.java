package co.com.bancolombia;

import co.com.bancolombia.api.dto.ErrorResponse;
import co.com.bancolombia.api.dto.UsuarioResponse;
import co.com.bancolombia.jpa.JPARepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = MainApplication.class)
@ActiveProfiles("test")
class RegistrarUsuarioIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JPARepository jpaRepository;

    private RestTestClient client;

    @BeforeEach
    void setup() {
        jpaRepository.deleteAll();
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    @Test
    void deberiaRegistrarYPersistirUsuarioEnBaseDeDatos() {
        String body = """
                {
                  "nombres": "Carlos Alberto",
                  "apellidos": "Ramirez Diaz",
                  "fecha_nacimiento": "1992-08-15",
                  "direccion": "Carrera 45 # 12-34",
                  "telefono": "3112223344",
                  "correo_electronico": "Carlos.Ramirez@Test.com",
                  "salario_base": 4500000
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
                    assertNotNull(resp.getId());
                    assertEquals("Carlos Alberto", resp.getNombres());
                    assertEquals("carlos.ramirez@test.com", resp.getCorreoElectronico());
                    assertEquals(0, new BigDecimal("4500000").compareTo(resp.getSalarioBase()));
                });

        assertTrue(jpaRepository.existsByCorreoElectronicoIgnoreCase("carlos.ramirez@test.com"));
        assertEquals(1, jpaRepository.count());

        // Intentar registrar el mismo correo debe devolver 409 Conflict y no duplicar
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
                    assertEquals("El correo electrónico ya se encuentra registrado", err.getMensaje());
                });

        assertEquals(1, jpaRepository.count());
    }
}
