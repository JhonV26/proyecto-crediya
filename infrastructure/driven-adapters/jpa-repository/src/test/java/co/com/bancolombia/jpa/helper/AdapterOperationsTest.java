package co.com.bancolombia.jpa.helper;

import co.com.bancolombia.jpa.JPARepository;
import co.com.bancolombia.jpa.JPARepositoryAdapter;
import co.com.bancolombia.jpa.entity.UsuarioEntity;
import co.com.bancolombia.model.usuario.Usuario;
import co.com.bancolombia.model.usuario.exceptions.CorreoYaRegistradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Example;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdapterOperationsTest {

    @Mock
    private JPARepository repository;

    @Mock
    private ObjectMapper objectMapper;

    private JPARepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        adapter = new JPARepositoryAdapter(repository, objectMapper);
    }

    private Usuario crearUsuario() {
        return Usuario.builder()
                .id(1L)
                .nombres("Ana")
                .apellidos("Perez")
                .correoElectronico("ana@correo.com")
                .salarioBase(new BigDecimal("2000000"))
                .build();
    }

    private UsuarioEntity crearEntidad() {
        return UsuarioEntity.builder()
                .id(1L)
                .nombres("Ana")
                .apellidos("Perez")
                .correoElectronico("ana@correo.com")
                .salarioBase(new BigDecimal("2000000"))
                .build();
    }

    @Test
    void testGuardar() {
        Usuario usuario = crearUsuario();
        UsuarioEntity entity = crearEntidad();

        when(objectMapper.map(usuario, UsuarioEntity.class)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(objectMapper.map(entity, Usuario.class)).thenReturn(usuario);

        Usuario result = adapter.guardar(usuario);

        assertEquals(usuario.getId(), result.getId());
        assertEquals(usuario.getCorreoElectronico(), result.getCorreoElectronico());
        verify(repository).save(entity);
    }

    @Test
    void testGuardarTraduceDataIntegrityViolation() {
        Usuario usuario = crearUsuario();
        UsuarioEntity entity = crearEntidad();

        when(objectMapper.map(usuario, UsuarioEntity.class)).thenReturn(entity);
        when(repository.save(entity)).thenThrow(new DataIntegrityViolationException("unique constraint"));

        assertThrows(CorreoYaRegistradoException.class, () -> adapter.guardar(usuario));
    }

    @Test
    void testExistePorCorreoElectronico() {
        when(repository.existsByCorreoElectronicoIgnoreCase("ana@correo.com")).thenReturn(true);

        boolean existe = adapter.existePorCorreoElectronico("ana@correo.com");

        assertTrue(existe);
        verify(repository).existsByCorreoElectronicoIgnoreCase("ana@correo.com");
    }

    @Test
    void testFindById() {
        Usuario usuario = crearUsuario();
        UsuarioEntity entity = crearEntidad();

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(objectMapper.map(entity, Usuario.class)).thenReturn(usuario);

        Usuario result = adapter.findById(1L);

        assertEquals(usuario.getId(), result.getId());
    }

    @Test
    void testFindAll() {
        Usuario usuario = crearUsuario();
        UsuarioEntity entity = crearEntidad();

        when(repository.findAll()).thenReturn(List.of(entity));
        when(objectMapper.map(entity, Usuario.class)).thenReturn(usuario);

        List<Usuario> result = adapter.findAll();

        assertEquals(1, result.size());
    }

    @Test
    void testFindByExample() {
        Usuario usuario = crearUsuario();
        UsuarioEntity entity = crearEntidad();

        when(objectMapper.map(usuario, UsuarioEntity.class)).thenReturn(entity);
        when(repository.findAll(any(Example.class))).thenReturn(List.of(entity));
        when(objectMapper.map(entity, Usuario.class)).thenReturn(usuario);

        List<Usuario> result = adapter.findByExample(usuario);

        assertEquals(1, result.size());
    }
}
