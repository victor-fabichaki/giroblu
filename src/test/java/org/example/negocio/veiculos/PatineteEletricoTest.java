package org.example.negocio.veiculos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.example.negocio.excecoes.VeiculoIndisponivelException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("PatineteEletrico")
class PatineteEletricoTest {

    private PatineteEletrico patinete;

    @BeforeEach
    void criarPatinete() {
        patinete = new PatineteEletrico("PE-01", "Xiaomi M365");
    }

    private void usar(int minutos) throws VeiculoIndisponivelException {
        patinete.liberar();
        patinete.devolver(minutos);
    }

    @Nested
    @DisplayName("Desgaste da bateria")
    class Desgaste {

        @Test
        @DisplayName("25 minutos de uso gastam 50% (2% por minuto)")
        void vinteECincoMinutosGastam50() throws VeiculoIndisponivelException {
            usar(25);

            assertEquals(50, patinete.getBateria());
        }

        @Test
        @DisplayName("100 minutos esgotam a bateria, e mais que isso não deixa negativa")
        void usoLongoDeixaBateriaEmZero() throws VeiculoIndisponivelException {
            usar(100);
            assertEquals(0, patinete.getBateria());

            patinete.recarregar();
            usar(150);

            assertEquals(0, patinete.getBateria());
        }
    }

    @Nested
    @DisplayName("Liberação")
    class Liberacao {

        @Test
        @DisplayName("com exatamente 20% de bateria funciona")
        void comVintePorCentoLibera() throws VeiculoIndisponivelException {
            usar(40);

            patinete.liberar();

            assertEquals(StatusVeiculo.EM_USO, patinete.getStatus());
        }

        @Test
        @DisplayName("com 18% de bateria lança exceção e continua disponível")
        void comDezoitoPorCentoNaoLibera() throws VeiculoIndisponivelException {
            usar(41);

            assertThrows(VeiculoIndisponivelException.class, patinete::liberar);
            assertEquals(StatusVeiculo.DISPONIVEL, patinete.getStatus());
        }
    }

    @Nested
    @DisplayName("Tarifa")
    class TarifaDoPatinete {

        @Test
        @DisplayName("10 minutos custam R$ 7,00 (3,00 + 10 x 0,40)")
        void valorCheioEm10Minutos() {
            assertEquals(new BigDecimal("7.00"), patinete.getTarifa().valorCheio(10));
        }
    }

    @Nested
    @DisplayName("Desconto universitário")
    class DescontoUniversitario {

        @Test
        @DisplayName("o patinete não permite o desconto")
        void patineteNaoPermite() {
            assertFalse(patinete.permiteDescontoUniversitario());
        }

        @Test
        @DisplayName("a bicicleta elétrica e a mecânica permitem o desconto")
        void bicicletasPermitem() {
            assertTrue(new BicicletaEletrica("BE-01", "Caloi").permiteDescontoUniversitario());
            assertTrue(new BicicletaMecanica("BM-01", "Caloi").permiteDescontoUniversitario());
        }
    }
}