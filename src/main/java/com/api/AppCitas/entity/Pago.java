package com.api.AppCitas.entity;

import com.api.AppCitas.enums.EstadoPago;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pago")
@Getter
@Setter
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "cita_id", unique = true)
    private Cita cita;

    @Column(nullable = false)
    private BigDecimal monto;

    @Column(nullable = false)
    private String moneda; // "PEN", "USD"

    // IDs de Mercado Pago
    @Column(unique = true)
    private String mercadoPagoId; // ID del pago en Mercado Pago

    @Column(unique = true)
    private String preferenceId; // ID de la preferencia de pago

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPago estado;

    @Column(length = 100)
    private String metodoPago; // "credit_card", "debit_card", "ticket", etc.

    @Column(length = 100)
    private String tipoTarjeta; // "credit_card", "debit_card"

    @Column(length = 50)
    private String marcaTarjeta; // "visa", "master", etc.

    @Column(length = 4)
    private String ultimosDigitos; // Últimos 4 dígitos

    @Column(columnDefinition = "TEXT")
    private String respuestaMercadoPago; // JSON de la respuesta completa

    @Column(columnDefinition = "TEXT")
    private String errorMensaje; // Si hubo error

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column
    private LocalDateTime fechaPago; // Cuando se confirmó el pago

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
    }
}
