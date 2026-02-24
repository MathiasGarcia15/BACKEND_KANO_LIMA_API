package com.api.AppCitas.dto;

import com.api.AppCitas.enums.Distrito;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CrearCitaRequestDTO {
    @NotNull
    private Long usuarioId;

    @NotNull
    private Long chicaId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fecha;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
    private LocalTime horaInicio;

    @Min(1)
    private Integer horas;

    @NotNull
    private Distrito distrito;
}
