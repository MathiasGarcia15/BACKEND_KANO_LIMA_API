package com.api.AppCitas.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class UsuarioResponseDTO {
    private Long id;
    private String nombreCompleto;
    private String dni;
}
