package com.api.AppCitas.service;

import com.api.AppCitas.dto.*;
import com.api.AppCitas.entity.Cita;
import com.api.AppCitas.entity.Pago;
import com.api.AppCitas.enums.EstadoCita;
import com.api.AppCitas.enums.EstadoPago;
import com.api.AppCitas.repository.CitaRepository;
import com.api.AppCitas.repository.PagoRepository;
import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.*;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MercadoPagoService {
    private final PagoRepository pagoRepository;
    private final CitaRepository citaRepository;

    @Value("${mercadopago.access.token}")
    private String accessToken;

    @Value("${mercadopago.notification.url:http://localhost:9090/api/pagos/webhook/mercadopago}")
    private String notificationUrl;

    @Value("${frontend.url:http://localhost:3000}")
    private String frontendUrl;

    /**
     * Crear preferencia de pago en Mercado Pago
     */
    public PreferenciaMPResponseDTO crearPreferencia(CrearPagoMPRequestDTO request) {
        try {
            log.info("🔵 Iniciando creación de preferencia para cita ID: {}", request.getCitaId());

            // Configurar access token
            MercadoPagoConfig.setAccessToken(accessToken);
            log.info("✅ Access token configurado");

            // Buscar la cita
            Cita cita = citaRepository.findById(request.getCitaId())
                    .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + request.getCitaId()));

            log.info("✅ Cita encontrada: {} - Estado: {}", cita.getCodigoCita(), cita.getEstado());

            // Verificar que no tenga ya un pago aprobado
            if (cita.getPago() != null && cita.getPago().getEstado() == EstadoPago.APROBADO) {
                log.warn("⚠️ Esta cita ya tiene un pago aprobado");
                throw new RuntimeException("Esta cita ya tiene un pago aprobado");
            }

            // Si ya tiene un pago pendiente, lo reutilizamos
            Pago pago = cita.getPago();
            if (pago != null && pago.getPreferenceId() != null) {
                log.info("♻️ Reutilizando preferencia existente: {}", pago.getPreferenceId());
                return PreferenciaMPResponseDTO.builder()
                        .preferenceId(pago.getPreferenceId())
                        .initPoint("https://www.mercadopago.com.pe/checkout/v1/redirect?pref_id=" + pago.getPreferenceId())
                        .sandboxInitPoint("https://sandbox.mercadopago.com.pe/checkout/v1/redirect?pref_id=" + pago.getPreferenceId())
                        .monto(cita.getTotal())
                        .mensaje("Preferencia existente reutilizada")
                        .build();
            }

            // Convertir UUID a String para Mercado Pago
            String codigoCitaStr = cita.getCodigoCita().toString();
            log.info("📝 Código de cita: {}", codigoCitaStr);

            // ✅ Calcular fecha de expiración (5 minutos desde ahora)
            OffsetDateTime fechaExpiracion = OffsetDateTime.now().plusMinutes(5);
            log.info("⏰ Fecha de expiración configurada: {}", fechaExpiracion);

            // Crear item de la preferencia
            PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                    .id(codigoCitaStr.substring(0, Math.min(10, codigoCitaStr.length()))) // MP limita a 10 chars
                    .title("Cita con " + cita.getChica().getNombreArtistico())
                    .description(String.format("Cita el %s a las %s - %d horas",
                            cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                            cita.getHoraInicio().format(DateTimeFormatter.ofPattern("HH:mm")),
                            cita.getHorasReservadas()))
                    .quantity(1)
                    .currencyId("PEN")
                    .unitPrice(cita.getTotal())
                    .build();

            List<PreferenceItemRequest> items = new ArrayList<>();
            items.add(itemRequest);
            log.info("✅ Item creado: {} - S/ {}", itemRequest.getTitle(), cita.getTotal());

            // ✅ LIMPIAR URLs para evitar dobles barras
            String baseUrl = frontendUrl.endsWith("/")
                    ? frontendUrl.substring(0, frontendUrl.length() - 1)
                    : frontendUrl;

            String notificationUrlClean = notificationUrl.trim();

            log.info("🌐 Frontend URL base: {}", baseUrl);
            log.info("🔔 Notification URL: {}", notificationUrlClean);

            // Configurar URLs de retorno
            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success(frontendUrl + "/chica/" + cita.getChica().getId() + "?status=approved&citaId=" + cita.getId())
                    .failure(frontendUrl + "/chica/" + cita.getChica().getId() + "?status=rejected&citaId=" + cita.getId())
                    .pending(frontendUrl + "/chica/" + cita.getChica().getId() + "?status=pending&citaId=" + cita.getId())
                    .build();

            log.info("✅ URLs de retorno configuradas");
            log.info("   Success: {}", backUrls.getSuccess());

            // Configurar payer (comprador)
            PreferencePayerRequest payer = PreferencePayerRequest.builder()
                    .email(request.getEmail())
                    .build();

            // ✅ Crear la preferencia con expiración
            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .items(items)
                    .backUrls(backUrls)
                    .autoReturn("approved")
                    .notificationUrl(notificationUrl)
                    .payer(payer)
                    .statementDescriptor("KANO LIMA")
                    .externalReference(codigoCitaStr)
                    .expirationDateTo(fechaExpiracion)  // ✅ Preferencia expira en 5 minutos
                    .build();

            log.info("📤 Enviando preferencia a Mercado Pago con expiración...");
            log.info("🔔 URL de notificación configurada: {}", notificationUrl);

            // Enviar a Mercado Pago
            PreferenceClient client = new PreferenceClient();
            Preference preference = client.create(preferenceRequest);

            log.info("✅ Preferencia creada exitosamente!");
            log.info("   Preference ID: {}", preference.getId());
            log.info("   Init Point: {}", preference.getInitPoint());
            log.info("   Sandbox Init Point: {}", preference.getSandboxInitPoint());
            log.info("📍 Notification URL: {}", preference.getNotificationUrl());
            log.info("⏰ Expira el: {}", fechaExpiracion);

            // Guardar el pago en estado PENDIENTE
            pago = Pago.builder()
                    .cita(cita)
                    .monto(cita.getTotal())
                    .moneda("PEN")
                    .preferenceId(preference.getId())
                    .estado(EstadoPago.PENDIENTE)
                    .build();

            pago = pagoRepository.save(pago);
            log.info("✅ Pago guardado en BD con ID: {}", pago.getId());

            return PreferenciaMPResponseDTO.builder()
                    .preferenceId(preference.getId())
                    .initPoint(preference.getInitPoint())
                    .sandboxInitPoint(preference.getSandboxInitPoint())
                    .monto(cita.getTotal())
                    .mensaje("Preferencia creada exitosamente")
                    .build();

        } catch (MPException e) {
            log.error("❌ MPException al crear preferencia", e);
            log.error("   Causa: {}", e.getCause());
            log.error("   Mensaje: {}", e.getMessage());
            throw new RuntimeException("Error de Mercado Pago: " + e.getMessage(), e);
        } catch (MPApiException e) {
            log.error("❌ MPApiException al crear preferencia", e);
            log.error("   Status Code: {}", e.getStatusCode());
            log.error("   Mensaje: {}", e.getMessage());
            throw new RuntimeException("Error de API de Mercado Pago: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("❌ Error inesperado al crear preferencia", e);
            throw new RuntimeException("Error al procesar el pago: " + e.getMessage(), e);
        }
    }

    /**
     * Procesar notificación de webhook de Mercado Pago
     */
    public void procesarWebhook(String paymentId) {
        try {
            log.info("🔔 Webhook recibido - Payment ID: {}", paymentId);

            // ⭐ VALIDACIONES INICIALES
            if (paymentId == null || paymentId.trim().isEmpty()) {
                log.warn("⚠️ Payment ID vacío o nulo");
                return;
            }

            // Filtrar webhooks de prueba de Mercado Pago
            if ("123456".equals(paymentId)) {
                log.warn("⚠️ Webhook de prueba ignorado (ID: 123456)");
                return;
            }

            // Validar que sea numérico
            long paymentIdLong;
            try {
                paymentIdLong = Long.parseLong(paymentId);
            } catch (NumberFormatException e) {
                log.error("❌ Payment ID no numérico: {}", paymentId);
                return;
            }

            MercadoPagoConfig.setAccessToken(accessToken);

            // ⭐ CONSULTAR PAGO CON MANEJO DE ERRORES ESPECÍFICO
            Payment payment;
            try {
                PaymentClient paymentClient = new PaymentClient();
                payment = paymentClient.get(paymentIdLong);
                log.info("✅ Pago consultado - ID: {}, Status: {}, External Ref: {}",
                        payment.getId(), payment.getStatus(), payment.getExternalReference());
            } catch (MPApiException e) {
                log.error("❌ Error API de Mercado Pago al consultar pago {}", paymentId);
                log.error("   Status Code: {}", e.getStatusCode());
                log.error("   Message: {}", e.getMessage());

                if (e.getStatusCode() == 404) {
                    log.warn("⚠️ Pago no encontrado (404) - Probablemente webhook de prueba");
                    return;
                }

                throw e;
            }

            // Validar external_reference
            String codigoCitaStr = payment.getExternalReference();
            if (codigoCitaStr == null || codigoCitaStr.trim().isEmpty()) {
                log.error("❌ El pago no tiene external_reference. Payment ID: {}", paymentId);
                return;
            }

            log.info("🔍 Buscando cita con código: {}", codigoCitaStr);

            // Convertir a UUID y buscar cita
            UUID codigoCitaUuid;
            try {
                codigoCitaUuid = UUID.fromString(codigoCitaStr);
            } catch (IllegalArgumentException e) {
                log.error("❌ External reference no es un UUID válido: {}", codigoCitaStr);
                return;
            }

            Cita cita = citaRepository.findByCodigoCita(codigoCitaUuid)
                    .orElseThrow(() -> {
                        log.error("❌ Cita no encontrada con código: {}", codigoCitaStr);
                        return new RuntimeException("Cita no encontrada con código: " + codigoCitaStr);
                    });

            log.info("✅ Cita encontrada - ID: {}, Estado: {}", cita.getId(), cita.getEstado());

            // ⭐ VALIDACIÓN: No procesar si está cancelada
            if (cita.getEstado() == EstadoCita.CANCELADA) {
                log.warn("⚠️ PAGO RECHAZADO: La cita {} está CANCELADA", cita.getCodigoCita());

                Pago pago = cita.getPago();
                if (pago != null) {
                    pago.setEstado(EstadoPago.CANCELADO);
                    pago.setErrorMensaje("Cita cancelada por expiración");
                    pago.setMercadoPagoId(payment.getId().toString());
                    pagoRepository.save(pago);
                }

                log.info("💡 Considerar reembolso automático para payment ID: {}", paymentId);
                return;
            }

            // ⭐ VALIDACIÓN: Solo procesar si está PENDIENTE
            if (cita.getEstado() != EstadoCita.PENDIENTE) {
                log.warn("⚠️ La cita NO está PENDIENTE (estado actual: {})", cita.getEstado());
                return;
            }

            Pago pago = cita.getPago();
            if (pago == null) {
                log.error("❌ Pago no encontrado para la cita: {}", codigoCitaStr);
                return;
            }

            // Actualizar datos del pago
            pago.setMercadoPagoId(payment.getId().toString());
            pago.setEstado(mapearEstado(payment.getStatus()));
            pago.setMetodoPago(payment.getPaymentMethodId());
            pago.setRespuestaMercadoPago(payment.toString());

            if (payment.getCard() != null) {
                pago.setMarcaTarjeta(payment.getCard().getFirstSixDigits());
                pago.setUltimosDigitos(payment.getCard().getLastFourDigits());
            }

            // Procesar según el estado
            if ("approved".equals(payment.getStatus())) {
                log.info("✅ Pago APROBADO - Confirmando cita");
                pago.setFechaPago(LocalDateTime.now());
                confirmarCita(cita);
            } else if ("rejected".equals(payment.getStatus())) {
                log.warn("⚠️ Pago RECHAZADO - Detalle: {}", payment.getStatusDetail());
                pago.setErrorMensaje(payment.getStatusDetail());
            }

            pagoRepository.save(pago);
            log.info("✅ Pago actualizado - Estado: {}", pago.getEstado());

        } catch (Exception e) {
            log.error("❌ Error al procesar webhook de Mercado Pago", e);
        }
    }

    /**
     * Consultar estado de pago por ID de cita
     * ✅ INCLUYE VALIDACIÓN DE CITAS CANCELADAS
     */
    public EstadoPagoResponseDTO consultarEstadoPago(Long citaId) {
        log.info("🔍 Consultando estado de pago para cita ID: {}", citaId);

        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        // ⭐ VALIDACIÓN: Si la cita está cancelada, informarlo claramente
        if (cita.getEstado() == EstadoCita.CANCELADA) {
            log.warn("⚠️ La cita está CANCELADA - No se puede completar el pago");

            Pago pago = cita.getPago();

            return EstadoPagoResponseDTO.builder()
                    .pagoId(pago != null ? pago.getId() : null)
                    .mercadoPagoId(pago != null ? pago.getMercadoPagoId() : null)
                    .estado("CANCELADO")  // ⭐ Devolver CANCELADO
                    .monto(cita.getTotal())
                    .metodoPago(null)
                    .mensaje("La cita fue cancelada porque expiró el tiempo de pago (5 minutos)")
                    .build();
        }

        Pago pago = cita.getPago();
        if (pago == null) {
            log.warn("⚠️ No hay pago asociado a la cita");
            throw new RuntimeException("No hay pago asociado a esta cita");
        }

        log.info("📊 Estado del pago: {}", pago.getEstado());

        return EstadoPagoResponseDTO.builder()
                .pagoId(pago.getId())
                .mercadoPagoId(pago.getMercadoPagoId())
                .estado(pago.getEstado().name())
                .monto(pago.getMonto())
                .metodoPago(pago.getMetodoPago())
                .mensaje(obtenerMensajeEstado(pago.getEstado()))
                .build();
    }

    /**
     * Confirmar cita después del pago exitoso
     */
    private void confirmarCita(Cita cita) {
        log.info("✅ Confirmando cita - Código: {}", cita.getCodigoCita());

        cita.setEstado(EstadoCita.PAGADA);
        cita.setTelefonoDesbloqueado(true);
        citaRepository.save(cita);

        log.info("🔓 Teléfono desbloqueado para cita {}", cita.getCodigoCita());
    }

    /**
     * Mapear estado de Mercado Pago a nuestro enum
     */
    private EstadoPago mapearEstado(String estadoMP) {
        return switch (estadoMP) {
            case "approved" -> EstadoPago.APROBADO;
            case "pending", "in_process" -> EstadoPago.PROCESANDO;
            case "rejected", "cancelled" -> EstadoPago.RECHAZADO;
            case "refunded", "charged_back" -> EstadoPago.REEMBOLSADO;
            default -> EstadoPago.PENDIENTE;
        };
    }

    /**
     * Obtener mensaje amigable del estado
     */
    private String obtenerMensajeEstado(EstadoPago estado) {
        return switch (estado) {
            case APROBADO -> "Pago aprobado exitosamente";
            case PROCESANDO -> "Pago en proceso de verificación";
            case PENDIENTE -> "Esperando confirmación del pago";
            case RECHAZADO -> "Pago rechazado. Intenta con otro método";
            case REEMBOLSADO -> "Pago reembolsado";
            case CANCELADO -> "Pago cancelado";
        };
    }

    /**
     * Obtener detalles de la cita confirmada
     * ✅ VALIDA QUE LA CITA ESTÉ PAGADA (NO CANCELADA)
     */
    public CitaConfirmadaResponseDTO obtenerCitaConfirmada(Long citaId) {
        log.info("📋 Obteniendo cita confirmada - ID: {}", citaId);

        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        // ⭐ Validar que NO esté cancelada
        if (cita.getEstado() == EstadoCita.CANCELADA) {
            log.warn("⚠️ La cita está CANCELADA");
            throw new RuntimeException("Esta cita ha sido cancelada porque expiró el tiempo de pago");
        }

        if (cita.getEstado() != EstadoCita.PAGADA) {
            log.warn("⚠️ La cita no está en estado PAGADA: {}", cita.getEstado());
            throw new RuntimeException("La cita aún no está confirmada. Estado actual: " + cita.getEstado());
        }

        log.info("✅ Cita confirmada encontrada");

        // Formato de mensaje para WhatsApp
        String mensajeWhatsApp = String.format(
                "Hola %s, confirmo mi cita con código %s para el %s a las %s. ¡Gracias!",
                cita.getChica().getNombreArtistico(),
                cita.getCodigoCita().toString(),
                cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                cita.getHoraInicio().format(DateTimeFormatter.ofPattern("HH:mm"))
        );

        return CitaConfirmadaResponseDTO.builder()
                .codigoCita(cita.getCodigoCita().toString())
                .nombreChica(cita.getChica().getNombreArtistico())
                .telefonoChica(cita.getChica().getTelefono())
                .fecha(cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .horaInicio(cita.getHoraInicio().format(DateTimeFormatter.ofPattern("HH:mm")))
                .horaFin(cita.getHoraFin().format(DateTimeFormatter.ofPattern("HH:mm")))
                .total(cita.getTotal())
                .estado(cita.getEstado().name())
                .pagoCompletado(true)
                .mensajeWhatsApp(mensajeWhatsApp)
                .build();
    }
}
