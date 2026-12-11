package org.example.negocio.sys;

import org.example.negocio.transac.Viagem;
import org.example.negocio.user.PlanoAvulso;
import org.example.negocio.user.Usuario;
import org.example.negocio.veiculos.BicicletaEletrica;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Persistencia")
class PersistenciaTest {

    @Test
    @DisplayName("salva e recupera sistema completo incluindo viagens em andamento")
    void salvaERecuperaSistema(@TempDir Path tempDir) throws Exception {
        Path arquivo = tempDir.resolve("giroblu.dat");
        Persistencia persistencia = new Persistencia();

        SistemaGiroBlu original = new SistemaGiroBlu();
        Estacao prainha = original.cadastrarEstacao("Prainha", 5);
        BicicletaEletrica be = new BicicletaEletrica("BE-01", "Caloi");
        original.cadastrarVeiculo(be, prainha);
        Usuario ana = original.cadastrarUsuario("Ana", "ana@email.com", new PlanoAvulso());
        original.registrarRecarga(ana, new BigDecimal("15.00"), LocalDateTime.of(2026, 11, 20, 9, 0));
        original.iniciarViagem(ana, prainha, be, LocalDateTime.of(2026, 11, 20, 9, 10));

        persistencia.salvar(original, arquivo);
        SistemaGiroBlu carregado = persistencia.carregar(arquivo);

        assertEquals(1, carregado.getEstacoes().size());
        assertEquals(1, carregado.getVeiculos().size());
        assertEquals(1, carregado.getUsuarios().size());
        assertEquals(1, carregado.getViagensEmAndamento().size());

        Viagem emAndamento = carregado.getViagensEmAndamento().get(0);
        assertTrue(emAndamento.isEmAndamento());
        assertEquals("Ana", emAndamento.getUsuario().getNome());
        assertEquals("BE-01", emAndamento.getVeiculo().getCodigo());
    }

    @Test
    @DisplayName("carregar arquivo inexistente devolve sistema vazio")
    void carregarInexistente(@TempDir Path tempDir) throws Exception {
        Persistencia persistencia = new Persistencia();
        SistemaGiroBlu sistema = persistencia.carregar(tempDir.resolve("nao-existe.dat"));

        assertNotNull(sistema);
        assertTrue(sistema.getEstacoes().isEmpty());
    }
}
