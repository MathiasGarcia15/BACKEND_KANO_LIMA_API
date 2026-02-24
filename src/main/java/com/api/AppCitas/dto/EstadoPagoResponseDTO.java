package com.api.AppCitas.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadoPagoResponseDTO {
    private Long pagoId;
    private String mercadoPagoId;
    private String estado;
    private BigDecimal monto;
    private String metodoPago;
    private String mensaje;
}
