package org.example.negocio.user;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.example.negocio.veiculos.BicicletaEletrica;
import org.example.negocio.veiculos.BicicletaMecanica;
import org.example.negocio.veiculos.PatineteEletrico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PlanoAvulso")
class PlanoAvulsoTest {

    private Plano plano;

    @BeforeEach
    void criarPlano() {
        plano = new PlanoAvulso();
    }

    @Test
    @DisplayName("Carla: bicicleta mecânica, 12 minutos = R$ 2,80")
    void carlaBicicletaMecanica() {
        BigDecimal valor = plano.calcularValor(new BicicletaMecanica("BM-01", "Caloi"), 12);

        assertEquals(new BigDecimal("2.80"), valor);
    }

    @Test
    @DisplayName("bicicleta elétrica, 12 minutos = R$ 5,60")
    void bicicletaEletrica() {
        BigDecimal valor = plano.calcularValor(new BicicletaEletrica("BE-01", "Caloi"), 12);

        assertEquals(new BigDecimal("5.60"), valor);
    }

    @Test
    @DisplayName("patinete elétrico, 10 minutos = R$ 7,00")
    void patinete() {
        BigDecimal valor = plano.calcularValor(new PatineteEletrico("PE-01", "Xiaomi"), 10);

        assertEquals(new BigDecimal("7.00"), valor);
    }

    @Test
    @DisplayName("o nome do plano é \"Plano Avulso\"")
    void nome() {
        assertEquals("Plano Avulso", plano.getNome());
    }
}