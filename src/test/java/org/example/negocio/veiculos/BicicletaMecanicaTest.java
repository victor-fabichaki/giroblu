package org.example.negocio.veiculos;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Bicicleta Mecânica")
class BicicletaMecanicaTest {

    @Test
    @DisplayName("Tarifa cobra R$ 1,00 de desbloqueio e R$ 0,15 por minuto")
    void tarifa() {

        Tarifa tarifa = new BicicletaMecanica("BM-01", "Caloi").getTarifa();

        assertEquals(new BigDecimal("1.00"), tarifa.getDesbloqueio());
        assertEquals(new BigDecimal("0.15"), tarifa.getValorPorMinuto());
    }

    @Test
    @DisplayName("12 minutos custam R$ 2,80 no preço cheio")
    void valorCheioEm12Minutos() {

        Tarifa tarifa = new BicicletaMecanica("BM-01", "Caloi").getTarifa();

        assertEquals(new BigDecimal("2.80"), tarifa.valorCheio(12));
    }
}
