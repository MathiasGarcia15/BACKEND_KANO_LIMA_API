package com.api.AppCitas.repository;

import com.api.AppCitas.entity.Resena;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {
    boolean existsByCitaId(Long citaId);


    List<Resena> findByCitaChicaId(Long chicaId);
}
