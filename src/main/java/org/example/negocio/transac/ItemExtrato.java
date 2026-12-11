package org.example.negocio.transac;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ItemExtrato {

    //VARIÁVEIS
    private final LocalDateTime dataHora;
    private final String descricao;
    private final BigDecimal valor;
    private final BigDecimal saldoApos;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    //CONSTRUTOR
    public ItemExtrato(LocalDateTime dataHora, String descricao,
                       BigDecimal valorLancamento, BigDecimal saldoAcumulado) {
        this.dataHora = dataHora;
        this.descricao = descricao;
        this.valor = valorLancamento.setScale(2, RoundingMode.HALF_UP);
        this.saldoApos = saldoAcumulado.setScale(2, RoundingMode.HALF_UP);
    }

    //MÉTODOS
    @Override
    public String toString() {
        String tipo = valor.compareTo(BigDecimal.ZERO) >= 0 ? "CRÉDITO" : "DÉBITO";
        String sinal = valor.compareTo(BigDecimal.ZERO) >= 0 ? "+" : "-";
        return dataHora.format(FORMATTER)
                + " | " + descricao
                + " | " + tipo + " " + sinal + "R$ " + valor.abs().toPlainString()
                + " | Saldo: R$ " + saldoApos.toPlainString();
    }

    //GETTERS
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public BigDecimal getSaldoApos() {
        return saldoApos;
    }
}
