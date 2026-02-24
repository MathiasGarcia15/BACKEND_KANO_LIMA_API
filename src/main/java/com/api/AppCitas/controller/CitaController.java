package com.api.AppCitas.controller;

import com.api.AppCitas.dto.CitaDetalleDTO;
import com.api.AppCitas.dto.CitaResponseDTO;
import com.api.AppCitas.dto.CrearCitaRequestDTO;
import com.api.AppCitas.service.CitaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/citas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@Slf4j
public class CitaController {
    private final CitaService citaService;

    @PostMapping
    public ResponseEntity<CitaResponseDTO> crearCita(
            @RequestBody @Valid CrearCitaRequestDTO request
    ) {
        return ResponseEntity.ok(
                citaService.crearCita(request)
        );
    }


    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<CitaResponseDTO> obtenerPorCodigo(
            @PathVariable UUID codigo
    ) {
        return ResponseEntity.ok(
                citaService.obtenerPorCodigo(codigo)
        );
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<CitaDetalleDTO>> obtenerCitasPorUsuario(@PathVariable Long usuarioId) {
        try {
            log.info("📥 Request: Obtener citas del usuario {}", usuarioId);
            List<CitaDetalleDTO> citas = citaService.obtenerCitasPorUsuario(usuarioId);
            log.info("📤 Response: {} citas encontradas", citas.size());
            return ResponseEntity.ok(citas);
        } catch (Exception e) {
            log.error("❌ Error al obtener citas: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
