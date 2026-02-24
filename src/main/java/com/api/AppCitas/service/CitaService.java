package com.api.AppCitas.service;

import com.api.AppCitas.dto.CitaDetalleDTO;
import com.api.AppCitas.dto.CitaResponseDTO;
import com.api.AppCitas.dto.CrearCitaRequestDTO;

import java.util.List;
import java.util.UUID;

public interface CitaService {
    CitaResponseDTO crearCita(CrearCitaRequestDTO request);

    //List<CitaResponseDTO> listarCitasUsuario(Long usuarioId);

    CitaResponseDTO obtenerPorCodigo(UUID codigoCita);

    List<CitaDetalleDTO> obtenerCitasPorUsuario(Long usuarioId);

}
