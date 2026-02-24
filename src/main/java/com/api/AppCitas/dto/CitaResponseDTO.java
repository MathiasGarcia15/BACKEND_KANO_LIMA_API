package com.api.AppCitas.dto;

import com.api.AppCitas.enums.EstadoCita;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

@Data
@Builder
public class CitaResponseDTO {
    private Long id;
    private String codigoCita;
    private String nombreUsuario;
    private String nombreChica;

    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;

    private int horasReservadas;
    private BigDecimal precioHora;
    private BigDecimal total;

    private EstadoCita estado;
    private boolean telefonoDesbloqueado;
}
