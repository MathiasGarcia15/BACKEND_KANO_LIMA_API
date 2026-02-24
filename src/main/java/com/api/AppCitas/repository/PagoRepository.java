package com.api.AppCitas.repository;

import com.api.AppCitas.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {


    Optional<Pago> findByCitaId(Long citaId);

    // Para Mercado Pago
    Optional<Pago> findByMercadoPagoId(String mercadoPagoId);

    Optional<Pago> findByPreferenceId(String preferenceId);
}
