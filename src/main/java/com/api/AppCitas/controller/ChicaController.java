package com.api.AppCitas.controller;

import com.api.AppCitas.dto.ChicaRequestDTO;
import com.api.AppCitas.dto.ChicaResponseDTO;
import com.api.AppCitas.enums.Distrito;
import com.api.AppCitas.enums.TipoChica;
import com.api.AppCitas.service.ChicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chicas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class ChicaController {
    private final ChicaService chicaService;

    @PostMapping
    public ResponseEntity<ChicaResponseDTO> crearChica(@RequestBody @Valid ChicaRequestDTO requestDTO) {
        ChicaResponseDTO chicaCreada = chicaService.crearChica(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(chicaCreada);
    }

    @GetMapping
    public ResponseEntity<List<ChicaResponseDTO>> listarTodas() {
        List<ChicaResponseDTO> chicas = chicaService.listarTodas();
        return ResponseEntity.ok(chicas);
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<ChicaResponseDTO>> listarPorTipo(@PathVariable TipoChica tipo) {
        List<ChicaResponseDTO> chicas = chicaService.listarPorTipo(tipo);
        return ResponseEntity.ok(chicas);
    }

    @GetMapping("/distrito/{distrito}")
    public ResponseEntity<List<ChicaResponseDTO>> listarPorDistrito(@PathVariable Distrito distrito) {
        List<ChicaResponseDTO> chicas = chicaService.listarPorDistrito(distrito);
        return ResponseEntity.ok(chicas);
    }

    @GetMapping("/edad")
    public ResponseEntity<List<ChicaResponseDTO>> listarPorEdad(
            @RequestParam int edadMin,
            @RequestParam int edadMax
    ) {
        List<ChicaResponseDTO> chicas = chicaService.listarPorEdad(edadMin, edadMax);
        return ResponseEntity.ok(chicas);
    }

    @GetMapping("/filtro")
    public ResponseEntity<List<ChicaResponseDTO>> listarFiltrado(
            @RequestParam TipoChica tipo,
            @RequestParam Distrito distrito,
            @RequestParam int edadMin,
            @RequestParam int edadMax
    ) {
        List<ChicaResponseDTO> chicas = chicaService.listarFiltrado(distrito, tipo, edadMin, edadMax);
        return ResponseEntity.ok(chicas);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarChica(@PathVariable Long id) {
        chicaService.eliminarChica(id);
        return ResponseEntity.noContent().build();
    }




}
