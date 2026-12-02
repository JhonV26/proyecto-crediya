package co.com.bancolombia.api.dto;

import co.com.bancolombia.model.usuario.Usuario;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para la creación de usuarios en POST /api/v1/usuarios.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrarUsuarioRequest {

    private String nombres;
    private String apellidos;

    @JsonProperty("fecha_nacimiento")
    @JsonAlias("fechaNacimiento")
    private LocalDate fechaNacimiento;

    private String direccion;
    private String telefono;

    @JsonProperty("correo_electronico")
    @JsonAlias("correoElectronico")
    private String correoElectronico;

    @JsonProperty("salario_base")
    @JsonAlias("salarioBase")
    private BigDecimal salarioBase;

    public Usuario toDomain() {
        return Usuario.builder()
                .nombres(nombres)
                .apellidos(apellidos)
                .fechaNacimiento(fechaNacimiento)
                .direccion(direccion)
                .telefono(telefono)
                .correoElectronico(correoElectronico)
                .salarioBase(salarioBase)
                .build();
    }
}
