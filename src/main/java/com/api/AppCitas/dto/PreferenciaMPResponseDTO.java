package com.api.AppCitas.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PreferenciaMPResponseDTO {
    private String preferenceId;
    private String initPoint; // URL para redirigir al checkout
    private String sandboxInitPoint; // URL de sandbox para testing
    private BigDecimal monto;
    private String mensaje;
}
