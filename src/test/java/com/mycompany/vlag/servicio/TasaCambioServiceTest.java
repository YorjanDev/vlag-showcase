package com.mycompany.vlag.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TasaCambioServiceTest {

    private final TasaCambioService service = new TasaCambioService(null);

    @Test
    void convertirUsdABs_calculaConRedondeoHalfUp() {
        BigDecimal resultado = service.convertirUsdABs(
                new BigDecimal("10.00"),
                new BigDecimal("36.555")
        );
        assertEquals(new BigDecimal("365.55"), resultado);
    }

    @Test
    void convertirUsdABs_conValoresNulosRetornaCero() {
        assertEquals(new BigDecimal("0.00"), service.convertirUsdABs(null, new BigDecimal("36.50")));
        assertEquals(new BigDecimal("0.00"), service.convertirUsdABs(new BigDecimal("10.00"), null));
    }

    @Test
    void convertirBsAUsd_conTasaCeroRetornaCero() {
        BigDecimal resultado = service.convertirBsAUsd(
                new BigDecimal("100.00"),
                BigDecimal.ZERO
        );
        assertEquals(new BigDecimal("0.00"), resultado);
    }
}
