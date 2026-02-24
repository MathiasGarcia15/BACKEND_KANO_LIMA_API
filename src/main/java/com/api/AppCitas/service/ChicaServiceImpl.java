package com.api.AppCitas.service;

import com.api.AppCitas.dto.ChicaRequestDTO;
import com.api.AppCitas.dto.ChicaResponseDTO;
import com.api.AppCitas.entity.Chica;
import com.api.AppCitas.enums.Distrito;
import com.api.AppCitas.enums.TipoChica;
import com.api.AppCitas.mapper.ChicaMapper;
import com.api.AppCitas.repository.ChicaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ChicaServiceImpl implements ChicaService{

    private final ChicaRepository chicaRepository;

    @Override
    public ChicaResponseDTO crearChica(ChicaRequestDTO requestDTO) {
        Chica chica = ChicaMapper.toEntity(requestDTO); // Usamos el mapper profesional
        Chica guardada = chicaRepository.save(chica);
        return ChicaMapper.toResponse(guardada);
    }

    @Override
    public List<ChicaResponseDTO> listarTodas() {
        return chicaRepository.findAll()
                .stream()
                .map(ChicaMapper::toResponse)
                .toList();
    }

    @Override
    public List<ChicaResponseDTO> listarPorTipo(TipoChica tipo) {
        return chicaRepository.findByTipo(tipo) // Ajuste para Set<TipoChica>
                .stream()
                .map(ChicaMapper::toResponse)
                .toList();
    }

    @Override
    public List<ChicaResponseDTO> listarPorDistrito(Distrito distrito) {
        return chicaRepository.findByDistrito(distrito) // Ajuste para Set<Distrito>
                .stream()
                .map(ChicaMapper::toResponse)
                .toList();
    }

    @Override
    public List<ChicaResponseDTO> listarPorEdad(int edadMin, int edadMax) {
        return chicaRepository.findByEdadBetween(edadMin, edadMax)
                .stream()
                .map(ChicaMapper::toResponse)
                .toList();
    }

    @Override
    public List<ChicaResponseDTO> listarFiltrado(Distrito distrito, TipoChica tipo, int edadMin, int edadMax) {
        return chicaRepository.findByDistritosDisponiblesContainingAndTiposContainingAndEdadBetween(
                        distrito, tipo, edadMin, edadMax)
                .stream()
                .map(ChicaMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ChicaResponseDTO obtenerPorId(Long id) {
        Chica chica = chicaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chica no encontrada con ID: " + id));
        return ChicaMapper.toResponse(chica);
    }

    @Override
    public void eliminarChica(Long id) {
        // Verificar que la chica existe
        if (!chicaRepository.existsById(id)) {
            throw new RuntimeException("Chica no encontrada con ID: " + id);
        }

        // Eliminar físicamente de la base de datos
        chicaRepository.deleteById(id);
    }





}
