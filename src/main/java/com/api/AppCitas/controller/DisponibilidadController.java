package com.api.AppCitas.controller;

import com.api.AppCitas.dto.DisponibilidadRequestDTO;
import com.api.AppCitas.dto.DisponibilidadResponseDTO;
import com.api.AppCitas.service.DisponibilidadService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/disponibilidades")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class DisponibilidadController {
    private final DisponibilidadService disponibilidadService;

    @PostMapping
    public ResponseEntity<DisponibilidadResponseDTO> crear(@RequestBody DisponibilidadRequestDTO dto) {
        return ResponseEntity.ok(disponibilidadService.crearDisponibilidad(dto));
    }

    @GetMapping("/{chicaId}")
    public ResponseEntity<List<DisponibilidadResponseDTO>> listar(@PathVariable Long chicaId) {
        return ResponseEntity.ok(disponibilidadService.listarDisponibilidad(chicaId));
    }

    @GetMapping("/verificar")
    public ResponseEntity<Boolean> estaDisponible(
            @RequestParam Long chicaId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFin
    ) {
        DayOfWeek diaSemana = fecha.getDayOfWeek();

        boolean disponible = disponibilidadService.estaDisponible(
                chicaId,
                diaSemana,
                horaInicio,
                horaFin
        );
        return ResponseEntity.ok(disponible);
    }
}
