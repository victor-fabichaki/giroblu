package org.example.negocio.sys;

import org.example.negocio.excecoes.RegraNegocioException;
import org.example.negocio.excecoes.SaldoInsuficienteException;
import org.example.negocio.excecoes.VeiculoIndisponivelException;
import org.example.negocio.transac.Faturamento;
import org.example.negocio.transac.Viagem;
import org.example.negocio.user.PlanoAvulso;
import org.example.negocio.user.PlanoMensal;
import org.example.negocio.user.PlanoUniversitario;
import org.example.negocio.user.Usuario;
import org.example.negocio.veiculos.BicicletaEletrica;
import org.example.negocio.veiculos.BicicletaMecanica;
import org.example.negocio.veiculos.PatineteEletrico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SistemaGiroBlu")
class SistemaGiroBluTest {

    private SistemaGiroBlu sistema;
    private Estacao prainha;
    private Estacao furb;

    @BeforeEach
    void setup() throws Exception {
        sistema = new SistemaGiroBlu();
        prainha = sistema.cadastrarEstacao("Prainha", 5);
        furb = sistema.cadastrarEstacao("FURB Campus 1", 5);
    }

    @Test
    @DisplayName("valida os 5 cenários de exemplo do enunciado")
    void cenariosDoEnunciado() throws Exception {
        LocalDateTime base = LocalDateTime.of(2026, 11, 20, 8, 0);

        Usuario carla = sistema.cadastrarUsuario("Carla", "carla@email.com", new PlanoAvulso());
        Usuario ana = sistema.cadastrarUsuario("Ana", "ana@email.com", new PlanoUniversitario());
        Usuario bruno = sistema.cadastrarUsuario("Bruno", "bruno@email.com", new PlanoMensal());
        Usuario diego = sistema.cadastrarUsuario("Diego", "diego@email.com", new PlanoUniversitario());
        Usuario eva = sistema.cadastrarUsuario("Eva", "eva@email.com", new PlanoMensal());

        for (Usuario u : sistema.getUsuarios()) {
            sistema.registrarRecarga(u, new BigDecimal("20.00"), base);
        }

        // 1. Carla (Avulso), bicicleta mecânica, 12 min -> R$ 2,80
        BicicletaMecanica bm1 = new BicicletaMecanica("BM-01", "Caloi");
        sistema.cadastrarVeiculo(bm1, prainha);
        sistema.iniciarViagem(carla, prainha, bm1, base.plusHours(1));
        Viagem vCarla = sistema.encerrarViagem(carla, furb, base.plusHours(1).plusMinutes(12));
        assertEquals(new BigDecimal("2.80"), vCarla.getValorCobrado());

        // 2. Ana (Universitário), bicicleta elétrica com 80%, 25 min -> R$ 4,75, bateria 55%
        BicicletaEletrica be1 = new BicicletaEletrica("BE-01", "Caloi E-Vibe");
        be1.liberar();
        be1.devolver(20); // deixa em 80%
        sistema.cadastrarVeiculo(be1, prainha);
        sistema.iniciarViagem(ana, prainha, be1, base.plusHours(1));
        Viagem vAna = sistema.encerrarViagem(ana, furb, base.plusHours(1).plusMinutes(25));
        assertEquals(new BigDecimal("4.75"), vAna.getValorCobrado());
        assertEquals(55, be1.getBateria());

        // 3. Bruno (Mensal), patinete com 60%, 20 min -> R$ 2,00, bateria 20%
        PatineteEletrico pe1 = new PatineteEletrico("PE-01", "Xiaomi");
        pe1.liberar();
        pe1.devolver(20); // 100 - 40 = 60%
        sistema.cadastrarVeiculo(pe1, prainha);
        sistema.iniciarViagem(bruno, prainha, pe1, base.plusHours(1));
        Viagem vBruno = sistema.encerrarViagem(bruno, furb, base.plusHours(1).plusMinutes(20));
        assertEquals(new BigDecimal("2.00"), vBruno.getValorCobrado());
        assertEquals(20, pe1.getBateria());

        // 4. Diego (Universitário), patinete com 100%, 10 min -> R$ 7,00, bateria 80%
        PatineteEletrico pe2 = new PatineteEletrico("PE-02", "Xiaomi");
        sistema.cadastrarVeiculo(pe2, prainha);
        sistema.iniciarViagem(diego, prainha, pe2, base.plusHours(1));
        Viagem vDiego = sistema.encerrarViagem(diego, furb, base.plusHours(1).plusMinutes(10));
        assertEquals(new BigDecimal("7.00"), vDiego.getValorCobrado());
        assertEquals(80, pe2.getBateria());

        // 5. Eva (Mensal), bicicleta mecânica, 10 min -> R$ 0,00
        BicicletaMecanica bm2 = new BicicletaMecanica("BM-02", "Caloi");
        sistema.cadastrarVeiculo(bm2, prainha);
        sistema.iniciarViagem(eva, prainha, bm2, base.plusHours(1));
        Viagem vEva = sistema.encerrarViagem(eva, furb, base.plusHours(1).plusMinutes(10));
        assertEquals(new BigDecimal("0.00"), vEva.getValorCobrado());

        // Faturamento total: 2.80 + 4.75 + 2.00 + 7.00 + 0.00 = 16.55
        Faturamento fat = sistema.consultarFaturamento(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 20));
        assertEquals(5, fat.getQuantidadeTotal());
        assertEquals(new BigDecimal("16.55"), fat.getValorTotal());
    }

    @Test
    @DisplayName("impede iniciar viagem sem saldo mínimo ou com outra viagem em andamento")
    void bloqueiosAoIniciarViagem() throws Exception {
        LocalDateTime agora = LocalDateTime.of(2026, 11, 20, 10, 0);
        Usuario carla = sistema.cadastrarUsuario("Carla", "carla@email.com", new PlanoAvulso());
        BicicletaMecanica bm1 = new BicicletaMecanica("BM-01", "Caloi");
        BicicletaMecanica bm2 = new BicicletaMecanica("BM-02", "Caloi");
        sistema.cadastrarVeiculo(bm1, prainha);
        sistema.cadastrarVeiculo(bm2, prainha);

        // Sem saldo
        assertThrows(SaldoInsuficienteException.class,
                () -> sistema.iniciarViagem(carla, prainha, bm1, agora));

        // Recarrega e inicia
        sistema.registrarRecarga(carla, new BigDecimal("10.00"), agora);
        sistema.iniciarViagem(carla, prainha, bm1, agora.plusMinutes(5));

        // Tenta iniciar segunda viagem simultânea
        assertThrows(RegraNegocioException.class,
                () -> sistema.iniciarViagem(carla, prainha, bm2, agora.plusMinutes(10)));

        // Veículo em uso não pode ir para manutenção
        assertThrows(VeiculoIndisponivelException.class,
                () -> sistema.enviarParaManutencao(bm1));
    }
}
