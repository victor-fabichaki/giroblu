package org.example.negocio.transac;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Recarga")
class RecargaTest {

    @Test
    @DisplayName("recarga válida armazena data, valor positivo e descrição")
    void recargaValida() throws DadosInvalidosException {
        LocalDateTime agora = LocalDateTime.of(2026, 11, 20, 10, 0);
        Recarga r = new Recarga(agora, new BigDecimal("25.5"));

        assertEquals(agora, r.getDataHora());
        assertEquals(new BigDecimal("25.50"), r.getValorLancamento());
        assertFalse(r.getDescricao().isBlank());
    }

    @Test
    @DisplayName("valor zero, negativo ou nulo lança DadosInvalidosException")
    void valorInvalido() {
        LocalDateTime agora = LocalDateTime.of(2026, 11, 20, 10, 0);
        assertThrows(DadosInvalidosException.class, () -> new Recarga(agora, BigDecimal.ZERO));
        assertThrows(DadosInvalidosException.class, () -> new Recarga(agora, new BigDecimal("-5.00")));
        assertThrows(DadosInvalidosException.class, () -> new Recarga(agora, null));
        assertThrows(DadosInvalidosException.class, () -> new Recarga(null, new BigDecimal("10.00")));
    }
}
