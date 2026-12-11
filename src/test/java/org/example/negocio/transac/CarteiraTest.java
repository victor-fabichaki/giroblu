package org.example.negocio.transac;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.example.negocio.sys.Estacao;
import org.example.negocio.user.PlanoAvulso;
import org.example.negocio.user.Usuario;
import org.example.negocio.veiculos.BicicletaMecanica;
import org.example.negocio.veiculos.Veiculo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Carteira")
class CarteiraTest {

    @Test
    @DisplayName("começa zerada e verifica saldo mínimo de R$ 5,00")
    void saldoMinimo() throws DadosInvalidosException {
        Carteira carteira = new Carteira();
        assertEquals(new BigDecimal("0.00"), carteira.getSaldo());
        assertFalse(carteira.possuiSaldoMinimo());

        carteira.creditar(new Recarga(LocalDateTime.of(2026, 11, 1, 9, 0), new BigDecimal("4.99")));
        assertFalse(carteira.possuiSaldoMinimo());

        carteira.creditar(new Recarga(LocalDateTime.of(2026, 11, 1, 9, 5), new BigDecimal("0.01")));
        assertTrue(carteira.possuiSaldoMinimo());
        assertEquals(new BigDecimal("5.00"), carteira.getSaldo());
    }

    @Test
    @DisplayName("débito pode deixar saldo negativo e extrato sai em ordem cronológica")
    void extratoCronologicoESaldoNegativo() throws Exception {
        Usuario carla = new Usuario("Carla", "carla@email.com", new PlanoAvulso());
        Carteira carteira = carla.getCarteira();

        LocalDateTime t1 = LocalDateTime.of(2026, 11, 1, 8, 0);
        LocalDateTime t2 = LocalDateTime.of(2026, 11, 1, 9, 0);
        LocalDateTime t3 = LocalDateTime.of(2026, 11, 1, 10, 0);
        LocalDateTime t4 = LocalDateTime.of(2026, 11, 1, 11, 0);

        carteira.creditar(new Recarga(t1, new BigDecimal("5.00")));

        Estacao origem = new Estacao("Prainha", 5);
        Estacao destino = new Estacao("FURB", 5);
        Veiculo bike = new BicicletaMecanica("BM-01", "Caloi");
        bike.liberar();

        // 60 min -> 1.00 + 60 * 0.15 = 10.00 -> saldo fica -5.00
        Viagem viagem = new Viagem(carla, bike, origem, t2);
        viagem.encerrar(destino, t3);

        assertEquals(new BigDecimal("-5.00"), carteira.getSaldo());
        assertFalse(carteira.possuiSaldoMinimo());

        // Recarga posterior de R$ 15,00 -> saldo volta para +10,00
        carteira.creditar(new Recarga(t4, new BigDecimal("15.00")));
        assertEquals(new BigDecimal("10.00"), carteira.getSaldo());

        List<ItemExtrato> extrato = carteira.gerarExtrato();
        assertEquals(3, extrato.size());
        assertEquals(new BigDecimal("5.00"), extrato.get(0).getSaldoApos());
        assertEquals(new BigDecimal("-10.00"), extrato.get(1).getValor());
        assertEquals(new BigDecimal("-5.00"), extrato.get(1).getSaldoApos());
        assertEquals(new BigDecimal("10.00"), extrato.get(2).getSaldoApos());
    }
}
