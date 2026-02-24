package com.api.AppCitas.service;

import com.api.AppCitas.dto.LoginRequestDTO;
import com.api.AppCitas.dto.UsuarioRegistroDTO;
import com.api.AppCitas.dto.UsuarioResponseDTO;

public interface UsuarioService {
    UsuarioResponseDTO registrarUsuario(UsuarioRegistroDTO dto);
    UsuarioResponseDTO obtenerUsuarioPorId(Long id);
    UsuarioResponseDTO login(LoginRequestDTO dto);

}
