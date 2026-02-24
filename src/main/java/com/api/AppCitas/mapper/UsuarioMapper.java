package com.api.AppCitas.mapper;

import com.api.AppCitas.dto.UsuarioRegistroDTO;
import com.api.AppCitas.dto.UsuarioResponseDTO;
import com.api.AppCitas.entity.Usuario;

import java.time.LocalDateTime;

public class UsuarioMapper {
    private UsuarioMapper() {}

    public static Usuario toEntity(UsuarioRegistroDTO dto) {
        String nombreCompleto = dto.getNombreCompleto().trim();
        String[] partes = nombreCompleto.split("\\s+", 2);

        String nombres = partes[0];
        String apellidos = partes.length > 1 ? partes[1] : "";

        return Usuario.builder()
                .nombres(nombres)
                .apellidos(apellidos)
                .dni(dto.getDni())
                .email(dto.getEmail())
                .fechaRegistro(LocalDateTime.now())
                .activo(true)
                .build();
    }

    public static UsuarioResponseDTO toResponse(Usuario usuario) {
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .nombreCompleto(
                        usuario.getNombres() + " " + usuario.getApellidos()
                )
                .dni(usuario.getDni())
                .build();
    }
}
