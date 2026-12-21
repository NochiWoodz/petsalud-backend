package com.petsalud.backendpetsalud.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Tendencia de compra en un periodo: volumen, monto y ticket promedio. */
public record ResumenVentasResponse(
        LocalDate desde,
        LocalDate hasta,
        long cantidadVentas,
        BigDecimal montoTotal,
        BigDecimal ticketPromedio) {
}
