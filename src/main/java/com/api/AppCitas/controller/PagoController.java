package com.api.AppCitas.controller;

import com.api.AppCitas.dto.CitaConfirmadaResponseDTO;
import com.api.AppCitas.dto.CrearPagoMPRequestDTO;
import com.api.AppCitas.dto.EstadoPagoResponseDTO;
import com.api.AppCitas.dto.PreferenciaMPResponseDTO;
import com.api.AppCitas.entity.Cita;
import com.api.AppCitas.entity.Pago;
import com.api.AppCitas.enums.EstadoCita;
import com.api.AppCitas.enums.EstadoPago;
import com.api.AppCitas.repository.CitaRepository;
import com.api.AppCitas.repository.PagoRepository;
import com.api.AppCitas.service.MercadoPagoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@Slf4j
public class PagoController {
    private final MercadoPagoService mercadoPagoService;
    private final PagoRepository pagoRepository;
    private final CitaRepository citaRepository;


    /**
     * Crear preferencia de pago con Mercado Pago
     * POST /api/pagos/crear
     */
    @PostMapping("/crear")
    public ResponseEntity<PreferenciaMPResponseDTO> crearPreferencia(
            @RequestBody CrearPagoMPRequestDTO request) {
        log.info("Creando preferencia de pago para cita: {}", request.getCitaId());
        PreferenciaMPResponseDTO response = mercadoPagoService.crearPreferencia(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Webhook de Mercado Pago para notificaciones IPN
     * POST /api/pagos/webhook/mercadopago
     */
    @PostMapping("/webhook/mercadopago")
    public ResponseEntity<Void> webhookMercadoPago(@RequestBody Map<String, Object> payload) {
        try {
            log.info("Webhook recibido de Mercado Pago: {}", payload);

            // Mercado Pago envía diferentes tipos de notificaciones
            String type = (String) payload.get("type");

            if ("payment".equals(type)) {
                Map<String, Object> data = (Map<String, Object>) payload.get("data");
                String paymentId = data.get("id").toString();

                log.info("Procesando pago ID: {}", paymentId);
                mercadoPagoService.procesarWebhook(paymentId);
            }

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error al procesar webhook", e);
            // Siempre retornar 200 para que MP no reintente
            return ResponseEntity.ok().build();
        }
    }

    /**
     * Consultar estado de pago
     * GET /api/pagos/cita/{citaId}/estado
     */
    @GetMapping("/cita/{citaId}/estado")
    public ResponseEntity<EstadoPagoResponseDTO> consultarEstadoPago(@PathVariable Long citaId) {
        log.info("Consultando estado de pago para cita: {}", citaId);
        EstadoPagoResponseDTO response = mercadoPagoService.consultarEstadoPago(citaId);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtener detalles de cita confirmada después del pago
     * GET /api/pagos/cita/{citaId}/confirmada
     */
    @GetMapping("/cita/{citaId}/confirmada")
    public ResponseEntity<CitaConfirmadaResponseDTO> obtenerCitaConfirmada(@PathVariable Long citaId) {
        log.info("Obteniendo cita confirmada: {}", citaId);
        CitaConfirmadaResponseDTO response = mercadoPagoService.obtenerCitaConfirmada(citaId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cita/{citaId}/aprobar-manual")
    public ResponseEntity<String> aprobarPagoManual(@PathVariable Long citaId) {
        log.warn("⚠️ APROBANDO PAGO MANUALMENTE (SOLO TESTING)");

        try {
            // Buscar la cita
            Cita cita = citaRepository.findById(citaId)
                    .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

            // Buscar el pago
            Pago pago = cita.getPago();
            if (pago == null) {
                throw new RuntimeException("No hay pago asociado a esta cita");
            }

            // Actualizar pago
            pago.setEstado(EstadoPago.APROBADO);
            pago.setFechaPago(LocalDateTime.now());
            pago.setMetodoPago("test_manual");
            pagoRepository.save(pago);

            // Actualizar cita
            cita.setEstado(EstadoCita.PAGADA);
            cita.setTelefonoDesbloqueado(true);
            citaRepository.save(cita);

            log.info("✅ Pago aprobado manualmente para cita: {}", citaId);

            return ResponseEntity.ok("Pago aprobado exitosamente");

        } catch (Exception e) {
            log.error("❌ Error al aprobar manualmente", e);
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}
