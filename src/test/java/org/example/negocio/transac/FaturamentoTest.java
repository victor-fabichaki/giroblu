package org.example.negocio.transac;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.example.negocio.sys.Estacao;
import org.example.negocio.user.PlanoAvulso;
import org.example.negocio.user.Usuario;
import org.example.negocio.veiculos.BicicletaMecanica;
import org.example.negocio.veiculos.PatineteEletrico;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Faturamento")
class FaturamentoTest {

    @Test
    @DisplayName("período inválido lança DadosInvalidosException")
    void periodoInvalido() {
        LocalDate d1 = LocalDate.of(2026, 11, 10);
        LocalDate d2 = LocalDate.of(2026, 11, 5);
        assertThrows(DadosInvalidosException.class, () -> new Faturamento(d1, d2));
        assertThrows(DadosInvalidosException.class, () -> new Faturamento(null, d2));
        assertThrows(DadosInvalidosException.class, () -> new Faturamento(d1, null));
    }

    @Test
    @DisplayName("agrupa viagens encerradas no período por tipo de veículo e ignora fora do período ou em andamento")
    void agrupaPorTipoEPeriodo() throws Exception {
        Usuario user = new Usuario("Carla", "carla@email.com", new PlanoAvulso());
        Estacao estacao = new Estacao("Prainha", 5);

        BicicletaMecanica bike = new BicicletaMecanica("BM-01", "Caloi");
        bike.liberar();
        Viagem v1 = new Viagem(user, bike, estacao, LocalDateTime.of(2026, 11, 10, 10, 0));
        v1.encerrar(estacao, LocalDateTime.of(2026, 11, 10, 10, 12)); // R$ 2,80

        PatineteEletrico pat = new PatineteEletrico("PE-01", "Xiaomi");
        pat.liberar();
        Viagem v2 = new Viagem(user, pat, estacao, LocalDateTime.of(2026, 11, 12, 14, 0));
        v2.encerrar(estacao, LocalDateTime.of(2026, 11, 12, 14, 10)); // R$ 7,00

        // Fora do período
        estacao.retirar(bike);
        bike.liberar();
        Viagem vFora = new Viagem(user, bike, estacao, LocalDateTime.of(2026, 11, 20, 10, 0));
        vFora.encerrar(estacao, LocalDateTime.of(2026, 11, 20, 10, 10));

        // Em andamento
        estacao.retirar(pat);
        pat.liberar();
        Viagem vAndamento = new Viagem(user, pat, estacao, LocalDateTime.of(2026, 11, 11, 9, 0));

        Faturamento f = new Faturamento(LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 15));
        f.registrar(v1);
        f.registrar(v2);
        f.registrar(vFora);
        f.registrar(vAndamento);

        assertEquals(2, f.getQuantidadeTotal());
        assertEquals(new BigDecimal("9.80"), f.getValorTotal());
        assertEquals(2, f.getItens().size());
    }
}
