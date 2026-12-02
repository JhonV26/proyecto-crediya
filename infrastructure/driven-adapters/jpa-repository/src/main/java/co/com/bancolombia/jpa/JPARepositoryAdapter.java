package co.com.bancolombia.jpa;

import co.com.bancolombia.jpa.entity.UsuarioEntity;
import co.com.bancolombia.jpa.helper.AdapterOperations;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.exceptions.CorreoYaRegistradoException;
import co.com.bancolombia.model.usuario.gateways.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Adaptador de salida que conecta el puerto {@link UsuarioRepository} con Spring Data JPA.
 */
@Slf4j
@Repository
public class JPARepositoryAdapter extends AdapterOperations<Usuario, UsuarioEntity, Long, JPARepository>
        implements UsuarioRepository {

    public JPARepositoryAdapter(JPARepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.map(d, Usuario.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Usuario guardar(Usuario usuario) {
        log.info("Guardando usuario en base de datos para correo={}", usuario.getCorreoElectronico());
        try {
            Usuario guardado = super.save(usuario);
            log.info("Usuario persistido correctamente con id={}", guardado.getId());
            return guardado;
        } catch (DataIntegrityViolationException ex) {
            log.warn("Violación de restricción única al guardar usuario con correo={}",
                    usuario.getCorreoElectronico());
            throw new CorreoYaRegistradoException("El correo electrónico ya se encuentra registrado");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existePorCorreoElectronico(String correoElectronico) {
        log.debug("Consultando existencia de correo={}", correoElectronico);
        return repository.existsByCorreoElectronicoIgnoreCase(correoElectronico);
    }
}
