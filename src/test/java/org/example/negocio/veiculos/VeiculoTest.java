package org.example.negocio.veiculos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.example.negocio.excecoes.RegraNegocioException;
import org.example.negocio.excecoes.VeiculoIndisponivelException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Veículo")
class VeiculoTest {

    private Veiculo bike;

    @BeforeEach
    void criarBicicleta() {
        bike = new BicicletaMecanica("BM-01", "Caloi");
    }

    @Nested
    @DisplayName("Liberação")
    class Liberacao {

        @Test
        @DisplayName("Veículo disponível passa para EM_USO")
        void disponivelViraEmUso() throws VeiculoIndisponivelException {

            bike.liberar();

            assertEquals(StatusVeiculo.EM_USO, bike.getStatus());
        }

        @Test
        @DisplayName("Veículo já em uso lança exceção e mantém EM_USO")
        void emUsoLancaExcecao() throws VeiculoIndisponivelException {

            bike.liberar();

            assertThrows(VeiculoIndisponivelException.class, bike::liberar);
            assertEquals(StatusVeiculo.EM_USO, bike.getStatus());
        }

        @Test
        @DisplayName("Veículo em manutenção lança exceção")
        void emManutencaoLancaExcecao() throws VeiculoIndisponivelException {

            bike.enviarParaManutencao();

            assertThrows(VeiculoIndisponivelException.class, bike::liberar);
        }
    }

    @Nested
    @DisplayName("Devolução")
    class Devolucao {

        @Test
        @DisplayName("Veículo em uso volta para DISPONIVEL")
        void emUsoVoltaParaDisponivel() throws VeiculoIndisponivelException {

            bike.liberar();

            bike.devolver(5);

            assertEquals(StatusVeiculo.DISPONIVEL, bike.getStatus());
        }

        @Test
        @DisplayName("Veículo que não está em uso lança exceção")
        void foraDeUsoLancaExcecao() {
            assertThrows(VeiculoIndisponivelException.class, () -> bike.devolver(5));
        }
    }

    @Nested
    @DisplayName("Manutenção")
    class Manutencao {

        @Test
        @DisplayName("Enviar veículo disponível muda para EM_MANUTENCAO")
        void enviarDisponivel() throws VeiculoIndisponivelException {

            bike.enviarParaManutencao();

            assertEquals(StatusVeiculo.EM_MANUTENCAO, bike.getStatus());
        }

        @Test
        @DisplayName("Enviar veículo em uso lança exceção")
        void enviarEmUsoLancaExcecao() throws VeiculoIndisponivelException {

            bike.liberar();

            assertThrows(VeiculoIndisponivelException.class, bike::enviarParaManutencao);
        }

        @Test
        @DisplayName("Retornar veículo em manutenção volta para DISPONIVEL")
        void retornarEmManutencao() throws VeiculoIndisponivelException {

            bike.enviarParaManutencao();

            bike.retornarDaManutencao();

            assertEquals(StatusVeiculo.DISPONIVEL, bike.getStatus());
        }

        @Test
        @DisplayName("Retornar veículo que não está em manutenção lança exceção")
        void retornarForaDeManutencaoLancaExcecao() {
            assertThrows(VeiculoIndisponivelException.class, bike::retornarDaManutencao);
        }
    }

    @Nested
    @DisplayName("Recarga")
    class Recarga {

        @Test
        @DisplayName("Veículo sem bateria lança RegraNegocioException")
        void semBateriaLancaExcecao() {
            assertThrows(RegraNegocioException.class, bike::recarregar);
        }
    }
}

