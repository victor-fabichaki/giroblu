package org.example.negocio.user;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.example.negocio.veiculos.BicicletaMecanica;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Usuario")
class UsuarioTest {

    @Test
    @DisplayName("cria usuário válido com carteira zerada")
    void criaUsuarioValido() throws DadosInvalidosException {
        Usuario u = new Usuario("Carla", "carla@email.com", new PlanoAvulso());

        assertEquals("Carla", u.getNome());
        assertEquals("carla@email.com", u.getEmail());
        assertNotNull(u.getCarteira());
        assertEquals(new BigDecimal("0.00"), u.getCarteira().getSaldo());
    }

    @Test
    @DisplayName("dados inválidos lançam DadosInvalidosException")
    void dadosInvalidos() {
        Plano plano = new PlanoAvulso();
        assertThrows(DadosInvalidosException.class, () -> new Usuario(null, "a@b.com", plano));
        assertThrows(DadosInvalidosException.class, () -> new Usuario("   ", "a@b.com", plano));
        assertThrows(DadosInvalidosException.class, () -> new Usuario("Ana", null, plano));
        assertThrows(DadosInvalidosException.class, () -> new Usuario("Ana", "  ", plano));
        assertThrows(DadosInvalidosException.class, () -> new Usuario("Ana", "a@b.com", null));
    }

    @Test
    @DisplayName("calcularValorViagem delega ao plano do usuário")
    void calcularValorViagem() throws DadosInvalidosException {
        Usuario carla = new Usuario("Carla", "carla@email.com", new PlanoAvulso());
        BigDecimal valor = carla.calcularValorViagem(new BicicletaMecanica("BM-01", "Caloi"), 12);

        assertEquals(new BigDecimal("2.80"), valor);
    }
}
