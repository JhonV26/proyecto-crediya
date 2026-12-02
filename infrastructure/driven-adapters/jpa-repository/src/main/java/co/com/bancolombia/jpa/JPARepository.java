package co.com.bancolombia.jpa;

import co.com.bancolombia.jpa.entity.UsuarioEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

/**
 * Repositorio Spring Data JPA para operaciones sobre {@link UsuarioEntity}.
 */
public interface JPARepository extends CrudRepository<UsuarioEntity, Long>, QueryByExampleExecutor<UsuarioEntity> {
    boolean existsByCorreoElectronicoIgnoreCase(String correoElectronico);
}
