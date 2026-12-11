package org.example.negocio.user;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.example.negocio.veiculos.BicicletaMecanica;
import org.example.negocio.veiculos.PatineteEletrico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PlanoMensal")
class PlanoMensalTest {

    private Plano plano;

    @BeforeEach
    void criarPlano() {
        plano = new PlanoMensal();
    }

    @Test
    @DisplayName("Bruno: patinete, 20 minutos = 5 minutos pagos x R$ 0,40 = R$ 2,00")
    void brunoPatinete() {
        BigDecimal valor = plano.calcularValor(new PatineteEletrico("PE-01", "Xiaomi"), 20);

        assertEquals(new BigDecimal("2.00"), valor);
    }

    @Test
    @DisplayName("Eva: bicicleta mecânica, 10 minutos = R$ 0,00 (dentro dos 15 gratuitos)")
    void evaBicicletaMecanica() {
        BigDecimal valor = plano.calcularValor(new BicicletaMecanica("BM-01", "Caloi"), 10);

        assertEquals(new BigDecimal("0.00"), valor);
    }

    @Test
    @DisplayName("exatamente 15 minutos não custam nada")
    void exatamente15Minutos() {
        BigDecimal valor = plano.calcularValor(new BicicletaMecanica("BM-01", "Caloi"), 15);

        assertEquals(new BigDecimal("0.00"), valor);
    }

    @Test
    @DisplayName("16 minutos cobram só 1 minuto (R$ 0,15), sem desbloqueio")
    void dezesseisMinutos() {
        BigDecimal valor = plano.calcularValor(new BicicletaMecanica("BM-01", "Caloi"), 16);

        assertEquals(new BigDecimal("0.15"), valor);
    }

    @Test
    @DisplayName("o nome do plano é \"Plano Mensal\"")
    void nome() {
        assertEquals("Plano Mensal", plano.getNome());
    }
}