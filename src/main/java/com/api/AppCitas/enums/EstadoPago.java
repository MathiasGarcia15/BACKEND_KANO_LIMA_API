package com.api.AppCitas.enums;

public enum EstadoPago {
    PENDIENTE,      // Pago creado pero no completado
    PROCESANDO,     // En proceso de pago
    APROBADO,       // Pago aprobado (Mercado Pago usa "approved")
    RECHAZADO,      // Pago rechazado
    CANCELADO,      // Pago cancelado
    REEMBOLSADO     // Pago devuelto
}
