package com.api.AppCitas.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios", uniqueConstraints = {
        @UniqueConstraint(columnNames = "dni"),
        @UniqueConstraint(columnNames = "email")
})
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false, length = 8)
    private String dni;


    private String nombres;
    private String apellidos;


    @Column(nullable = false)
    private String email;


    private String password;
    private String telefono;


    private LocalDateTime fechaRegistro;


    private boolean activo = true;
}
