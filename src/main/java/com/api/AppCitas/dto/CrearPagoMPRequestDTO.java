package com.api.AppCitas.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrearPagoMPRequestDTO {
    private Long citaId;
    private String email;
    private String telefono;
}
