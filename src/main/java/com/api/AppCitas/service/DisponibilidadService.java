package com.api.AppCitas.service;

import com.api.AppCitas.dto.DisponibilidadRequestDTO;
import com.api.AppCitas.dto.DisponibilidadResponseDTO;
import com.api.AppCitas.entity.Disponibilidad;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface DisponibilidadService {
    boolean estaDisponible(
            Long chicaId,
            DayOfWeek diaSemana,
            LocalTime horaInicio,
            LocalTime horaFin
    );

    List<Disponibilidad> listarPorChica(Long chicaId);

    DisponibilidadResponseDTO crearDisponibilidad(DisponibilidadRequestDTO dto);

    List<DisponibilidadResponseDTO> listarDisponibilidad(Long chicaId);
}
