package org.example.negocio.transac;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.example.negocio.excecoes.EstacaoLotadaException;
import org.example.negocio.excecoes.RegraNegocioException;
import org.example.negocio.sys.Estacao;
import org.example.negocio.user.PlanoAvulso;
import org.example.negocio.user.Usuario;
import org.example.negocio.veiculos.BicicletaEletrica;
import org.example.negocio.veiculos.BicicletaMecanica;
import org.example.negocio.veiculos.StatusVeiculo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Viagem")
class ViagemTest {

    @Test
    @DisplayName("encerra viagem corretamente, desconta bateria, estaciona e debita carteira")
    void encerrarViagemComSucesso() throws Exception {
        Usuario user = new Usuario("Ana", "ana@email.com", new PlanoAvulso());
        user.getCarteira().creditar(new Recarga(LocalDateTime.of(2026, 11, 1, 8, 0), new BigDecimal("20.00")));
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("Vila Germânica", 5);
        BicicletaEletrica bike = new BicicletaEletrica("BE-01", "Caloi");
        bike.liberar();

        LocalDateTime inicio = LocalDateTime.of(2026, 11, 1, 9, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 11, 1, 9, 25);

        Viagem viagem = new Viagem(user, bike, origem, inicio);
        assertTrue(viagem.isEmAndamento());

        viagem.encerrar(destino, fim);

        assertFalse(viagem.isEmAndamento());
        assertEquals(25, viagem.getDuracaoMinutos());
        assertEquals(new BigDecimal("9.50"), viagem.getValorCobrado());
        assertEquals(new BigDecimal("-9.50"), viagem.getValorLancamento());
        assertEquals(fim, viagem.getDataHora());
        assertEquals(75, bike.getBateria());
        assertEquals(StatusVeiculo.DISPONIVEL, bike.getStatus());
        assertTrue(destino.contem(bike));
        assertEquals(new BigDecimal("10.50"), user.getCarteira().getSaldo());
    }

    @Test
    @DisplayName("encerrar com data anterior ou igual ao início lança DadosInvalidosException")
    void fimAnteriorAoInicio() throws Exception {
        Usuario user = new Usuario("Carla", "carla@email.com", new PlanoAvulso());
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bike = new BicicletaMecanica("BM-01", "Caloi");
        bike.liberar();

        LocalDateTime inicio = LocalDateTime.of(2026, 11, 1, 9, 0);
        Viagem viagem = new Viagem(user, bike, estacao, inicio);

        assertThrows(DadosInvalidosException.class, () -> viagem.encerrar(estacao, inicio));
        assertThrows(DadosInvalidosException.class, () -> viagem.encerrar(estacao, inicio.minusMinutes(5)));
        assertTrue(viagem.isEmAndamento());
    }

    @Test
    @DisplayName("encerrar em estação lotada lança EstacaoLotadaException sem alterar estado")
    void destinoLotadoNaoAlteraEstado() throws Exception {
        Usuario user = new Usuario("Carla", "carla@email.com", new PlanoAvulso());
        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("Cheia", 1);
        destino.estacionar(new BicicletaMecanica("BM-99", "Caloi"));

        BicicletaMecanica bike = new BicicletaMecanica("BM-01", "Caloi");
        bike.liberar();

        LocalDateTime inicio = LocalDateTime.of(2026, 11, 1, 9, 0);
        Viagem viagem = new Viagem(user, bike, origem, inicio);

        assertThrows(EstacaoLotadaException.class, () -> viagem.encerrar(destino, inicio.plusMinutes(10)));
        assertTrue(viagem.isEmAndamento());
        assertEquals(StatusVeiculo.EM_USO, bike.getStatus());
        assertEquals(new BigDecimal("0.00"), user.getCarteira().getSaldo());
    }

    @Test
    @DisplayName("encerrar viagem já encerrada lança RegraNegocioException")
    void encerrarDuasVezes() throws Exception {
        Usuario user = new Usuario("Carla", "carla@email.com", new PlanoAvulso());
        Estacao estacao = new Estacao("Prainha", 5);
        BicicletaMecanica bike = new BicicletaMecanica("BM-01", "Caloi");
        bike.liberar();

        LocalDateTime inicio = LocalDateTime.of(2026, 11, 1, 9, 0);
        Viagem viagem = new Viagem(user, bike, estacao, inicio);
        viagem.encerrar(estacao, inicio.plusMinutes(10));

        assertThrows(RegraNegocioException.class, () -> viagem.encerrar(estacao, inicio.plusMinutes(15)));
    }
}
