package com.api.AppCitas.repository;

import com.api.AppCitas.entity.Cita;

import java.time.LocalDateTime;
import java.util.UUID;

import com.api.AppCitas.enums.EstadoCita;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {
    Optional<Cita> findByCodigoCita(UUID codigoCita);

    // NUEVO: También buscar por String (para compatibilidad con MercadoPago)
    @Query("SELECT c FROM Cita c WHERE CAST(c.codigoCita AS string) = :codigoCita")
    Optional<Cita> findByCodigoCitaString(@Param("codigoCita") String codigoCita);

    List<Cita> findByUsuarioId(Long usuarioId);

    // Buscar citas por chica
    List<Cita> findByChicaId(Long chicaId);

    // Buscar citas por fecha
    List<Cita> findByFecha(LocalDate fecha);

    // Buscar citas por chica y fecha
    List<Cita> findByChicaIdAndFecha(Long chicaId, LocalDate fecha);

    List<Cita> findByUsuarioIdOrderByFechaDesc(Long usuarioId);

    @Query("""
    SELECT COUNT(c) > 0
    FROM Cita c
    WHERE c.chica.id = :chicaId
      AND c.fecha = :fecha
      AND :horaInicio < c.horaFin
      AND :horaFin > c.horaInicio
      AND c.estado IN ('PENDIENTE', 'PAGADA')
    """)
    boolean existeCruceHorario(
            @Param("chicaId") Long chicaId,
            @Param("fecha") LocalDate fecha,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFin") LocalTime horaFin
    );

    // 1. Buscar citas expiradas
    @Query("""
    SELECT c FROM Cita c
    WHERE c.estado = :estado
      AND c.fechaCompra < :tiempoLimite
    """)
    List<Cita> findCitasExpiradas(
            @Param("estado") EstadoCita estado,
            @Param("tiempoLimite") LocalDateTime tiempoLimite
    );

    // 2. Buscar por estado
    List<Cita> findByEstado(EstadoCita estado);
}
