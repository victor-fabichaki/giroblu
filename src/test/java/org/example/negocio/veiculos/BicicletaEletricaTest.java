package org.example.negocio.veiculos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.example.negocio.excecoes.VeiculoIndisponivelException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("BicicletaEletrica")
class BicicletaEletricaTest {

    private BicicletaEletrica bike;

    @BeforeEach
    void criarBicicleta() {
        bike = new BicicletaEletrica("BE-01", "Caloi E-Vibe");
    }

    private void usar(int minutos) throws VeiculoIndisponivelException {
        bike.liberar();
        bike.devolver(minutos);
    }

    @Nested
    @DisplayName("Desgaste da bateria")
    class Desgaste {

        @Test
        @DisplayName("80% menos 25 minutos de uso dá 55%")
        void oitentaMenosVinteECincoDa55() throws VeiculoIndisponivelException {
            usar(20);
            assertEquals(80, bike.getBateria());

            usar(25);

            assertEquals(55, bike.getBateria());
        }

        @Test
        @DisplayName("depois de um uso longo a bateria é 0, nunca negativa")
        void usoLongoDeixaBateriaEmZero() throws VeiculoIndisponivelException {
            usar(150);

            assertEquals(0, bike.getBateria());
        }
    }

    @Nested
    @DisplayName("Liberação")
    class Liberacao {

        @Test
        @DisplayName("com exatamente 20% de bateria funciona")
        void comVintePorCentoLibera() throws VeiculoIndisponivelException {
            usar(80);

            bike.liberar();

            assertEquals(StatusVeiculo.EM_USO, bike.getStatus());
        }

        @Test
        @DisplayName("com 19% de bateria lança exceção e continua disponível")
        void comDezenovePorCentoNaoLibera() throws VeiculoIndisponivelException {
            usar(81);

            assertThrows(VeiculoIndisponivelException.class, bike::liberar);
            assertEquals(StatusVeiculo.DISPONIVEL, bike.getStatus());
        }
    }

    @Nested
    @DisplayName("Recarga")
    class Recarga {

        @Test
        @DisplayName("bicicleta descarregada volta a 100%")
        void descarregadaVoltaA100() throws VeiculoIndisponivelException {
            usar(150);                              // 0%

            bike.recarregar();

            assertEquals(100, bike.getBateria());
        }

        @Test
        @DisplayName("bicicleta em uso lança exceção e mantém a bateria")
        void emUsoLancaExcecao() throws VeiculoIndisponivelException {
            bike.liberar();

            assertThrows(VeiculoIndisponivelException.class, bike::recarregar);
            assertEquals(100, bike.getBateria());
        }

        @Test
        @DisplayName("bicicleta em manutenção recarrega e continua EM_MANUTENCAO")
        void emManutencaoRecarregaEMantemStatus() throws VeiculoIndisponivelException {
            usar(80);
            bike.enviarParaManutencao();

            bike.recarregar();

            assertEquals(100, bike.getBateria());
            assertEquals(StatusVeiculo.EM_MANUTENCAO, bike.getStatus());
        }
    }

    @Nested
    @DisplayName("Tarifa")
    class TarifaDaBicicleta {

        @Test
        @DisplayName("12 minutos custam R$ 5,60 (2,00 + 12 x 0,30)")
        void valorCheioEm12Minutos() {
            assertEquals(new BigDecimal("5.60"), bike.getTarifa().valorCheio(12));
        }
    }
}