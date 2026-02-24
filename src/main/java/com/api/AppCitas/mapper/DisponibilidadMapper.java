package com.api.AppCitas.mapper;

import com.api.AppCitas.dto.DisponibilidadRequestDTO;
import com.api.AppCitas.dto.DisponibilidadResponseDTO;
import com.api.AppCitas.entity.Chica;
import com.api.AppCitas.entity.Disponibilidad;

public class DisponibilidadMapper {
    private DisponibilidadMapper() {}

    public static Disponibilidad toEntity(DisponibilidadRequestDTO dto, Chica chica) {
        return Disponibilidad.builder()
                .chica(chica)
                .diaSemana(dto.getDiaSemana())
                .horaInicio(dto.getHoraInicio())
                .horaFin(dto.getHoraFin())
                .build();
    }

    public static DisponibilidadResponseDTO toResponse(Disponibilidad disponibilidad) {
        return DisponibilidadResponseDTO.builder()
                .id(disponibilidad.getId())
                .chicaId(disponibilidad.getChica().getId())
                .diaSemana(disponibilidad.getDiaSemana())
                .horaInicio(disponibilidad.getHoraInicio())
                .horaFin(disponibilidad.getHoraFin())
                .build();
    }
}
