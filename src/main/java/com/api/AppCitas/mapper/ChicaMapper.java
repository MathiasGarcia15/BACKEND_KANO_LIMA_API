package com.api.AppCitas.mapper;

import com.api.AppCitas.dto.ChicaRequestDTO;
import com.api.AppCitas.dto.ChicaResponseDTO;
import com.api.AppCitas.entity.Chica;

public class ChicaMapper {
    private ChicaMapper() {}

    public static ChicaResponseDTO toResponse(Chica chica) {
        return ChicaResponseDTO.builder()
                .id(chica.getId())
                .nombreArtistico(chica.getNombreArtistico())
                .telefono(chica.getTelefono())
                .tarifaHora(chica.getTarifaHora())
                .horasMinimas(chica.getHorasMinimas())
                .horasMaximas(chica.getHorasMaximas())
                .edad(chica.getEdad())
                .tipos(chica.getTipos())
                .distritosDisponibles(chica.getDistritosDisponibles())
                .descripcion(chica.getDescripcion())
                .build();
    }

    public static Chica toEntity(ChicaRequestDTO dto) {
        return Chica.builder()
                .nombreArtistico(dto.getNombreArtistico())
                .telefono(dto.getTelefono())
                .tarifaHora(dto.getTarifaHora())
                .horasMinimas(dto.getHorasMinimas())
                .horasMaximas(dto.getHorasMaximas())
                .edad(dto.getEdad())
                .tipos(dto.getTipos())
                .distritosDisponibles(dto.getDistritosDisponibles())
                .descripcion(dto.getDescripcion())
                .activa(true)
                .build();
    }
}
