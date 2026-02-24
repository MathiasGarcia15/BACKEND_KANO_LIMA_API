package com.api.AppCitas.controller;

import com.api.AppCitas.dto.LoginRequestDTO;
import com.api.AppCitas.dto.UsuarioRegistroDTO;
import com.api.AppCitas.dto.UsuarioResponseDTO;
import com.api.AppCitas.service.UsuarioService;
import jakarta.validation.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class UsuarioController {
    private final UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> registrar(
            @RequestBody @Valid UsuarioRegistroDTO dto
    ) {
        return ResponseEntity.ok(
                usuarioService.registrarUsuario(dto)
        );
    }
    @PostMapping("/login")
    public ResponseEntity<UsuarioResponseDTO> login(
            @RequestBody LoginRequestDTO dto
    ) {
        try {
            UsuarioResponseDTO usuario = usuarioService.login(dto);
            return ResponseEntity.ok(usuario);
        } catch (RuntimeException e) {
            // Si las credenciales son incorrectas, retornar 401
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }



    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorId(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                usuarioService.obtenerUsuarioPorId(id)
        );
    }
}
