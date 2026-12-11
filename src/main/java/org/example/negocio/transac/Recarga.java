package org.example.negocio.transac;

import org.example.negocio.excecoes.DadosInvalidosException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class Recarga implements Lancamento {

    //VARIÁVEIS
    private final LocalDateTime dataHora;
    private final BigDecimal valor;

    //CONSTRUTOR
    public Recarga(LocalDateTime dataHora, BigDecimal valor) throws DadosInvalidosException {
        if (dataHora == null) {
            throw new DadosInvalidosException("Data e hora da recarga não podem ser nulas");
        }
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadosInvalidosException("Valor da recarga deve ser positivo");
        }
        this.dataHora = dataHora;
        this.valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    //GETTERS
    @Override
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    @Override
    public BigDecimal getValorLancamento() {
        return valor;
    }

    @Override
    public String getDescricao() {
        return "Recarga de créditos";
    }
}
