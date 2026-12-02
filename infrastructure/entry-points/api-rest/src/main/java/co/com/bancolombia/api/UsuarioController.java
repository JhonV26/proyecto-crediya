package co.com.bancolombia.api;

import co.com.bancolombia.api.dto.RegistrarUsuarioRequest;
import co.com.bancolombia.api.dto.UsuarioResponse;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.usecase.registrarusuario.RegistrarUsuarioUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST encargado de exponer las operaciones de registro de usuarios.
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/v1/usuarios", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class UsuarioController {

    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioResponse> registrarUsuario(@RequestBody RegistrarUsuarioRequest request) {
        log.info("Solicitud POST /api/v1/usuarios recibida para correo={}", request.getCorreoElectronico());
        Usuario usuarioRegistrado = registrarUsuarioUseCase.registrarUsuario(request.toDomain());
        log.info("Respuesta exitosa POST /api/v1/usuarios con id={}", usuarioRegistrado.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UsuarioResponse.fromDomain(usuarioRegistrado));
    }
}
