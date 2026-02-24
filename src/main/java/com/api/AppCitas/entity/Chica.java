package com.api.AppCitas.entity;

import com.api.AppCitas.enums.Distrito;
import com.api.AppCitas.enums.TipoChica;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "chicas")
@Data
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Chica {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String nombreArtistico;


    private String telefono;


    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "chica_distritos", joinColumns = @JoinColumn(name = "chica_id"))
    @Enumerated(EnumType.STRING)
    private Set<Distrito> distritosDisponibles = new HashSet<>();


    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "chica_tipos", joinColumns = @JoinColumn(name = "chica_id"))
    @Enumerated(EnumType.STRING)
    private Set<TipoChica> tipos = new HashSet<>();


    @Column(nullable = false)
    private BigDecimal tarifaHora;


    private int horasMinimas;
    private int horasMaximas;

    private int edad;

    private String descripcion;


    private boolean activa = true;
}
