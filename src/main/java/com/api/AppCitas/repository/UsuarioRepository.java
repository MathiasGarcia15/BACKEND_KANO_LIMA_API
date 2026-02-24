package com.api.AppCitas.repository;

import com.api.AppCitas.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    boolean existsByDni(String dni);


    boolean existsByEmail(String email);


    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByDni(String dni);
}
