package org.example.negocio.user;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.example.negocio.veiculos.BicicletaEletrica;
import org.example.negocio.veiculos.BicicletaMecanica;
import org.example.negocio.veiculos.PatineteEletrico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PlanoUniversitario")
class PlanoUniversitarioTest {

    private Plano plano;

    @BeforeEach
    void criarPlano() {
        plano = new PlanoUniversitario();
    }

    @Test
    @DisplayName("Ana: bicicleta elétrica, 25 minutos = (2,00 + 25 x 0,30) x 50% = R$ 4,75")
    void anaBicicletaEletrica() {
        BigDecimal valor = plano.calcularValor(new BicicletaEletrica("BE-01", "Caloi"), 25);

        assertEquals(new BigDecimal("4.75"), valor);
    }

    @Test
    @DisplayName("Diego: patinete, 10 minutos paga o preço cheio de R$ 7,00 (sem desconto)")
    void diegoPatineteSemDesconto() {
        BigDecimal valor = plano.calcularValor(new PatineteEletrico("PE-01", "Xiaomi"), 10);

        assertEquals(new BigDecimal("7.00"), valor);
    }

    @Test
    @DisplayName("bicicleta mecânica, 12 minutos recebe 50%: R$ 1,40")
    void bicicletaMecanicaComDesconto() {
        BigDecimal valor = plano.calcularValor(new BicicletaMecanica("BM-01", "Caloi"), 12);

        assertEquals(new BigDecimal("1.40"), valor);
    }

    @Test
    @DisplayName("arredonda meio centavo para cima: 1 minuto = 1,15 x 50% = R$ 0,58")
    void arredondaParaCima() {
        BigDecimal valor = plano.calcularValor(new BicicletaMecanica("BM-01", "Caloi"), 1);

        assertEquals(new BigDecimal("0.58"), valor);
    }

    @Test
    @DisplayName("o nome do plano é \"Plano Universitário\"")
    void nome() {
        assertEquals("Plano Universitário", plano.getNome());
    }
}