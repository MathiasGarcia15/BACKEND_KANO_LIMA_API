package com.api.AppCitas.service;

import com.api.AppCitas.dto.LoginRequestDTO;
import com.api.AppCitas.dto.UsuarioRegistroDTO;
import com.api.AppCitas.dto.UsuarioResponseDTO;
import com.api.AppCitas.entity.Usuario;
import com.api.AppCitas.mapper.UsuarioMapper;
import com.api.AppCitas.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioServiceImpl implements UsuarioService{

    private final UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UsuarioResponseDTO registrarUsuario(UsuarioRegistroDTO dto) {

        // Convertir DTO → Entity
        Usuario usuario = UsuarioMapper.toEntity(dto);

        usuario.setPassword(
                passwordEncoder.encode(dto.getPassword())
        );


        // Guardar
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        // Entity → Response DTO
        return UsuarioMapper.toResponse(usuarioGuardado);
    }

    @Override
    public UsuarioResponseDTO obtenerUsuarioPorId(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return UsuarioMapper.toResponse(usuario);
    }
    @Override
    public UsuarioResponseDTO login(LoginRequestDTO dto) {
        // 1. Buscar usuario por DNI
        Usuario usuario = usuarioRepository.findByDni(dto.getDni())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con DNI: " + dto.getDni()));

        // 2. Verificar contraseña usando BCrypt
        if (!passwordEncoder.matches(dto.getPassword(), usuario.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        // 3. Retornar usuario autenticado
        return UsuarioMapper.toResponse(usuario);
    }
}
