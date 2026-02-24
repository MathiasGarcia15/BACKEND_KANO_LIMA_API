package com.api.AppCitas.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor        // 🔥 CLAVE
@AllArgsConstructor
public class UsuarioRegistroDTO {

    @NotBlank
    private String nombreCompleto;

    @NotBlank
    private String dni;

    @NotBlank
    private String password;

    @NotBlank
    private String email;
}
