package com.api.AppCitas.service;

import com.api.AppCitas.dto.DisponibilidadRequestDTO;
import com.api.AppCitas.dto.DisponibilidadResponseDTO;
import com.api.AppCitas.entity.Chica;
import com.api.AppCitas.entity.Disponibilidad;
import com.api.AppCitas.mapper.DisponibilidadMapper;
import com.api.AppCitas.repository.ChicaRepository;
import com.api.AppCitas.repository.DisponibilidadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DisponibilidadServiceImpl implements DisponibilidadService{
    private final DisponibilidadRepository disponibilidadRepository;
    private final ChicaRepository chicaRepository;

    @Override
    public DisponibilidadResponseDTO crearDisponibilidad(DisponibilidadRequestDTO dto) {
        Chica chica = chicaRepository.findById(dto.getChicaId())
                .orElseThrow(() -> new RuntimeException("Chica no existe"));

        Disponibilidad disponibilidad = DisponibilidadMapper.toEntity(dto, chica);
        disponibilidadRepository.save(disponibilidad);

        return DisponibilidadMapper.toResponse(disponibilidad);
    }

    @Override
    public List<DisponibilidadResponseDTO> listarDisponibilidad(Long chicaId) {
        return disponibilidadRepository.findByChicaId(chicaId)
                .stream()
                .map(DisponibilidadMapper::toResponse)
                .toList();
    }

    @Override
    public boolean estaDisponible(Long chicaId, DayOfWeek diaSemana, LocalTime horaInicio, LocalTime horaFin) {
        return disponibilidadRepository.existeDisponibilidadValida(chicaId, diaSemana, horaInicio, horaFin);
    }

    @Override
    public List<Disponibilidad> listarPorChica(Long chicaId) {
        return disponibilidadRepository.findByChicaId(chicaId);
    }
}
