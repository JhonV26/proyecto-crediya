package co.com.bancolombia.model.usuario.gateways;

import co.com.bancolombia.model.usuario.Usuario;

/**
 * Puerto de salida (gateway) para la persistencia y consulta de usuarios.
 */
public interface UsuarioRepository {
    Usuario guardar(Usuario usuario);

    boolean existePorCorreoElectronico(String correoElectronico);
}
