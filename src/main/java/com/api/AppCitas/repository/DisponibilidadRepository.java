package com.api.AppCitas.repository;

import com.api.AppCitas.entity.Disponibilidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Long> {


    @Query("""
    SELECT COUNT(d) > 0
    FROM Disponibilidad d
    WHERE d.chica.id = :chicaId
      AND d.diaSemana = :diaSemana
      AND :horaInicio >= d.horaInicio
      AND :horaFin <= d.horaFin
    """)
    boolean existeDisponibilidadValida(
            @Param("chicaId") Long chicaId,
            @Param("diaSemana") DayOfWeek diaSemana,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFin") LocalTime horaFin
    );

    List<Disponibilidad> findByChicaId(Long chicaId);
}
