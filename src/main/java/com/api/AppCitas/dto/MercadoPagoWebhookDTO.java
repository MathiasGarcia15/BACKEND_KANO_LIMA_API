package com.api.AppCitas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MercadoPagoWebhookDTO {
    private String action; // "payment.created", "payment.updated"
    private String apiVersion;
    private MercadoPagoData data;
    private String dateCreated;
    private Long id;
    private Boolean liveMode;
    private String type; // "payment"
    private String userId;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MercadoPagoData {
        private String id; // ID del pago
    }
}
