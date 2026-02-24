package com.api.AppCitas.repository;

import com.api.AppCitas.entity.Chica;
import com.api.AppCitas.enums.Distrito;
import com.api.AppCitas.enums.TipoChica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChicaRepository extends JpaRepository<Chica, Long> {
    @Query("""
SELECT c FROM Chica c
JOIN c.tipos t
WHERE t = :tipo AND c.activa = true
""")
    List<Chica> findByTipo(@Param("tipo") TipoChica tipo);




    @Query("""
SELECT c FROM Chica c
JOIN c.distritosDisponibles d
WHERE d = :distrito AND c.activa = true
""")
    List<Chica> findByDistrito(@Param("distrito") Distrito distrito);

    List<Chica> findByEdadBetween(@Param("edadMin") int edadMin,
                                  @Param("edadMax") int edadMax);

    // Filtro combinado: distrito + tipo + rango de edad
    @Query("""
        SELECT c FROM Chica c
        JOIN c.tipos t
        JOIN c.distritosDisponibles d
        WHERE t = :tipo
          AND d = :distrito
          AND c.edad BETWEEN :edadMin AND :edadMax
          AND c.activa = true
    """)
    List<Chica> findByDistritosDisponiblesContainingAndTiposContainingAndEdadBetween(
            @Param("distrito") Distrito distrito,
            @Param("tipo") TipoChica tipo,
            @Param("edadMin") int edadMin,
            @Param("edadMax") int edadMax
    );

    // Buscar por ID incluyendo inactivas
    @Query("SELECT c FROM Chica c WHERE c.id = :id")
    Optional<Chica> findByIdIncludingInactive(@Param("id") Long id);

    // Buscar solo activas por ID
    @Query("SELECT c FROM Chica c WHERE c.id = :id AND c.activa = true")
    Optional<Chica> findByIdAndActivaTrue(@Param("id") Long id);
}
