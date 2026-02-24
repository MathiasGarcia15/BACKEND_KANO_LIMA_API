package com.api.AppCitas.mapper;

import com.api.AppCitas.dto.CitaResponseDTO;
import com.api.AppCitas.entity.Cita;
import org.springframework.stereotype.Component;

@Component
public class CitaMapper {
    private CitaMapper() {}

    public static CitaResponseDTO toResponse(Cita cita) {

        return CitaResponseDTO.builder()
                .id(cita.getId())
                .codigoCita(cita.getCodigoCita().toString()) // UUID -> String
                .nombreUsuario(cita.getUsuario().getNombres() + " " + cita.getUsuario().getApellidos())
                .nombreChica(cita.getChica().getNombreArtistico())
                .fecha(cita.getFecha())
                .horaInicio(cita.getHoraInicio())
                .horaFin(cita.getHoraFin())
                .horasReservadas(cita.getHorasReservadas())
                .precioHora(cita.getPrecioHora())
                .total(cita.getTotal())
                .estado(cita.getEstado())
                .telefonoDesbloqueado(cita.isTelefonoDesbloqueado())
                .build();
    }
}
