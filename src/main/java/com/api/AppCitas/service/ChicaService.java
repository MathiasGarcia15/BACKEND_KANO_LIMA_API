package com.api.AppCitas.service;

import com.api.AppCitas.dto.ChicaRequestDTO;
import com.api.AppCitas.dto.ChicaResponseDTO;
import com.api.AppCitas.enums.Distrito;
import com.api.AppCitas.enums.TipoChica;

import java.util.List;

public interface ChicaService {
    ChicaResponseDTO crearChica(ChicaRequestDTO requestDTO);
    List<ChicaResponseDTO> listarTodas();
    List<ChicaResponseDTO> listarPorTipo(TipoChica tipo);
    List<ChicaResponseDTO> listarPorDistrito(Distrito distrito);
    List<ChicaResponseDTO> listarPorEdad(int edadMin, int edadMax);
    List<ChicaResponseDTO> listarFiltrado(Distrito distrito, TipoChica tipo, int edadMin, int edadMax);
    ChicaResponseDTO obtenerPorId(Long id);
    void eliminarChica(Long id);
}
