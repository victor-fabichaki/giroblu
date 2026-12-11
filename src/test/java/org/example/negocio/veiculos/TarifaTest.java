package org.example.negocio.veiculos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Tarifa")
class TarifaTest {

    @ParameterizedTest(name = "Desbloqueio {0} + {2} min x {1}/min = {3}")
    @CsvSource({
            "1.00, 0.15, 12, 2.80",
            "2.00, 0.30, 25, 9.50",
            "3.00, 0.40, 10, 7.00"
    })
    @DisplayName("valorCheio = desbloqueio + minutos x valor por minuto")
    void valorCheio(String desbloqueio, String porMinuto, int minutos, String esperado) {
        Tarifa tarifa = new Tarifa(new BigDecimal(desbloqueio), new BigDecimal(porMinuto));

        assertEquals(new BigDecimal(esperado), tarifa.valorCheio(minutos));
    }
}
