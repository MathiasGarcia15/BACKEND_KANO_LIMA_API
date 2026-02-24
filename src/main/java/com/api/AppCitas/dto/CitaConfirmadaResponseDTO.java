package com.api.AppCitas.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CitaConfirmadaResponseDTO {
    private String codigoCita;
    private String nombreChica;
    private String telefonoChica; // Solo si está desbloqueado
    private String fecha;
    private String horaInicio;
    private String horaFin;
    private BigDecimal total;
    private String estado;
    private boolean pagoCompletado;
    private String mensajeWhatsApp;
}
