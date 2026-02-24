package com.api.AppCitas.dto;

import com.api.AppCitas.enums.EstadoCita;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CitaDetalleDTO {
    private Long id;
    private String codigoCita;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer horas;
    private String distrito;
    private EstadoCita estado;
    private BigDecimal total;
    private LocalDateTime fechaCreacion;

    // Datos de la chica
    private Long chicaId;
    private String nombreChica;
    private Integer edadChica;
    private String telefonoChica;
}
