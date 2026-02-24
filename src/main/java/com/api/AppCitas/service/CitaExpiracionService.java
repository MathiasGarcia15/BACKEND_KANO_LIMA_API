package com.api.AppCitas.service;

import com.api.AppCitas.entity.Cita;
import com.api.AppCitas.enums.EstadoCita;
import com.api.AppCitas.enums.EstadoPago;
import com.api.AppCitas.repository.CitaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CitaExpiracionService {
    private final CitaRepository citaRepository;

    /**
     * Cancelar citas pendientes que han expirado (más de 5 minutos sin pagar)
     * Se ejecuta cada 1 minuto
     */
    @Scheduled(fixedRate = 60000) // Cada 60 segundos (1 minuto)
    @Transactional
    public void cancelarCitasExpiradas() {
        try {
            // Calcular el tiempo límite (5 minutos atrás)
            LocalDateTime tiempoLimite = LocalDateTime.now().minusMinutes(5);

            // Buscar citas PENDIENTES creadas hace más de 5 minutos
            List<Cita> citasExpiradas = citaRepository.findCitasExpiradas(
                    EstadoCita.PENDIENTE,
                    tiempoLimite
            );

            if (citasExpiradas.isEmpty()) {
                return; // No hay citas para cancelar
            }

            log.info("🔍 Encontradas {} citas expiradas para cancelar", citasExpiradas.size());

            for (Cita cita : citasExpiradas) {
                // Verificar que realmente esté pendiente (doble check)
                if (cita.getEstado() == EstadoCita.PENDIENTE) {

                    // Cancelar la cita
                    cita.setEstado(EstadoCita.CANCELADA);
                    citaRepository.save(cita);

                    // Cancelar el pago asociado si existe
                    if (cita.getPago() != null &&
                            cita.getPago().getEstado() == EstadoPago.PENDIENTE) {
                        cita.getPago().setEstado(EstadoPago.CANCELADO);
                    }

                    log.info("❌ Cita {} cancelada por expiración (creada: {})",
                            cita.getCodigoCita(),
                            cita.getFechaCompra());
                }
            }

            log.info("✅ {} citas canceladas exitosamente", citasExpiradas.size());

        } catch (Exception e) {
            log.error("❌ Error al cancelar citas expiradas", e);
        }
    }

    /**
     * Obtener tiempo restante para una cita pendiente
     */
    public long obtenerMinutosRestantes(Cita cita) {
        if (cita.getEstado() != EstadoCita.PENDIENTE) {
            return 0;
        }

        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime expiracion = cita.getFechaCompra().plusMinutes(5);

        long minutosRestantes = java.time.Duration.between(ahora, expiracion).toMinutes();
        return Math.max(0, minutosRestantes);
    }
}
