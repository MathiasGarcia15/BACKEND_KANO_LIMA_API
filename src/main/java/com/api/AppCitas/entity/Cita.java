package com.api.AppCitas.entity;

import com.api.AppCitas.enums.Distrito;
import com.api.AppCitas.enums.EstadoCita;
import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "citas")
@Data
@NoArgsConstructor
@Setter @Getter
@AllArgsConstructor
@Builder
public class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(unique = true, nullable = false)
    private UUID codigoCita;


    @ManyToOne(optional = false)
    private Usuario usuario;


    @ManyToOne(optional = false)
    private Chica chica;

    @OneToOne(mappedBy = "cita", cascade = CascadeType.ALL)
    private Pago pago;


    @Enumerated(EnumType.STRING)
    private Distrito distritoElegido;


    private LocalDate fecha;


    private LocalTime horaInicio;

    @Column(nullable = false)
    private LocalTime horaFin;




    private int horasReservadas;


    private BigDecimal precioHora;


    private BigDecimal total;


    private LocalDateTime fechaCompra;


    @Enumerated(EnumType.STRING)
    private EstadoCita estado;


    private boolean telefonoDesbloqueado;
}
