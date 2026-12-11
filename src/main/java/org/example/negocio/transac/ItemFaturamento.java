package org.example.negocio.transac;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ItemFaturamento {

    //VARIÁVEIS
    private final String tipoVeiculo;
    private int quantidade;
    private BigDecimal valorArrecadado = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    //CONSTRUTOR
    public ItemFaturamento(String tipoVeiculo) {
        this.tipoVeiculo = tipoVeiculo;
    }

    //MÉTODOS
    public void acumular(BigDecimal valor) {
        if (valor == null) {
            return;
        }
        quantidade++;
        valorArrecadado = valorArrecadado.add(valor).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return tipoVeiculo + ": " + quantidade + " viagem(ns) | R$ " + valorArrecadado.toPlainString();
    }

    //GETTERS
    public String getTipoVeiculo() {
        return tipoVeiculo;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getValorArrecadado() {
        return valorArrecadado;
    }
}
