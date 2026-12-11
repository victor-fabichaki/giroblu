package org.example.negocio.sys;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.example.negocio.excecoes.EstacaoLotadaException;
import org.example.negocio.veiculos.BicicletaMecanica;
import org.example.negocio.veiculos.Veiculo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Estacao")
class EstacaoTest {

    private Estacao estacao;

    @BeforeEach
    void criarEstacao() throws DadosInvalidosException {
        estacao = new Estacao("Centro", 2);
    }

    private Veiculo bike(String codigo) {
        return new BicicletaMecanica(codigo, "Caloi");
    }

    @Nested
    @DisplayName("Criação")
    class Criacao {

        @Test
        @DisplayName("guarda nome e número de vagas, e começa vazia")
        void guardaDados() {
            assertEquals("Centro", estacao.getNome());
            assertEquals(2, estacao.getVagas());
            assertEquals(0, estacao.getQuantidadeVeiculos());
        }

        @ParameterizedTest(name = "nome \"{0}\" lança exceção")
        @ValueSource(strings = {"", "   "})
        @DisplayName("nome vazio ou só com espaços lança DadosInvalidosException")
        void nomeVazioLancaExcecao(String nome) {
            assertThrows(DadosInvalidosException.class, () -> new Estacao(nome, 2));
        }

        @Test
        @DisplayName("nome nulo lança DadosInvalidosException")
        void nomeNuloLancaExcecao() {
            assertThrows(DadosInvalidosException.class, () -> new Estacao(null, 2));
        }

        @ParameterizedTest(name = "{0} vagas lança exceção")
        @ValueSource(ints = {0, -1})
        @DisplayName("menos de 1 vaga lança DadosInvalidosException")
        void vagasInvalidasLancaExcecao(int vagas) {
            assertThrows(DadosInvalidosException.class, () -> new Estacao("Centro", vagas));
        }
    }

    @Nested
    @DisplayName("Estacionar")
    class Estacionar {

        @Test
        @DisplayName("aumenta a quantidade de veículos")
        void aumentaQuantidade() throws Exception {

            estacao.estacionar(bike("BM-01"));
            assertEquals(1, estacao.getQuantidadeVeiculos());

            estacao.estacionar(bike("BM-02"));
            assertEquals(2, estacao.getQuantidadeVeiculos());
        }

        @Test
        @DisplayName("estação cheia lança EstacaoLotadaException e mantém a quantidade")
        void lotadaLancaExcecao() throws Exception {
            estacao.estacionar(bike("BM-01"));
            estacao.estacionar(bike("BM-02"));

            assertThrows(EstacaoLotadaException.class, () -> estacao.estacionar(bike("BM-03")));
            assertEquals(2, estacao.getQuantidadeVeiculos());
        }

        @Test
        @DisplayName("veículo nulo lança DadosInvalidosException")
        void veiculoNuloLancaExcecao() {
            assertThrows(DadosInvalidosException.class, () -> estacao.estacionar(null));
            assertEquals(0, estacao.getQuantidadeVeiculos());
        }
    }

    @Nested
    @DisplayName("Vagas")
    class Vagas {

        @Test
        @DisplayName("há vaga livre enquanto não estiver cheia")
        void temVagaEnquantoNaoCheia() throws Exception {

            assertTrue(estacao.temVagaLivre());

            estacao.estacionar(bike("BM-01"));

            assertTrue(estacao.temVagaLivre());
        }

        @Test
        @DisplayName("não há vaga livre quando está cheia")
        void semVagaQuandoCheia() throws Exception {
            estacao.estacionar(bike("BM-01"));
            estacao.estacionar(bike("BM-02"));

            assertFalse(estacao.temVagaLivre());
        }

        @Test
        @DisplayName("retirar um veículo libera a vaga")
        void retirarLiberaVaga() throws Exception {

            Veiculo primeira = bike("BM-01");
            estacao.estacionar(primeira);
            estacao.estacionar(bike("BM-02"));

            estacao.retirar(primeira);

            assertEquals(1, estacao.getQuantidadeVeiculos());
            assertTrue(estacao.temVagaLivre());
        }
    }

    @Nested
    @DisplayName("Contém")
    class Contem {

        @Test
        @DisplayName("é verdadeiro para veículo estacionado e falso depois de retirá-lo")
        void contemEstacionadoERetirado() throws Exception {

            Veiculo bike = bike("BM-01");
            estacao.estacionar(bike);
            assertTrue(estacao.contem(bike));

            estacao.retirar(bike);

            assertFalse(estacao.contem(bike));
        }

        @Test
        @DisplayName("é falso para veículo que nunca esteve na estação")
        void naoContemOutro() {
            assertFalse(estacao.contem(bike("BM-99")));
        }
    }

    @Nested
    @DisplayName("Listar disponíveis")
    class ListarDisponiveis {

        @Test
        @DisplayName("devolve os veículos disponíveis")
        void devolveDisponiveis() throws Exception {

            Veiculo a = bike("BM-01");
            Veiculo b = bike("BM-02");
            estacao.estacionar(a);
            estacao.estacionar(b);

            assertEquals(List.of(a, b), estacao.listarDisponiveis());
        }

        @Test
        @DisplayName("veículo em manutenção ocupa vaga, mas não aparece")
        void manutencaoOcupaVagaENaoAparece() throws Exception {

            Veiculo disponivel = bike("BM-01");
            Veiculo emManutencao = bike("BM-02");
            estacao.estacionar(disponivel);
            estacao.estacionar(emManutencao);

            emManutencao.enviarParaManutencao();

            assertEquals(List.of(disponivel), estacao.listarDisponiveis());
            assertEquals(2, estacao.getQuantidadeVeiculos());
            assertFalse(estacao.temVagaLivre());
        }

        @Test
        @DisplayName("veículo em uso não aparece")
        void emUsoNaoAparece() throws Exception {

            Veiculo emUso = bike("BM-01");
            estacao.estacionar(emUso);

            emUso.liberar();

            assertTrue(estacao.listarDisponiveis().isEmpty());
        }

        @Test
        @DisplayName("estação vazia devolve lista vazia")
        void vaziaDevolveListaVazia() {
            assertTrue(estacao.listarDisponiveis().isEmpty());
        }
    }
}