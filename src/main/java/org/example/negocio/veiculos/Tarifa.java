package org.example.negocio.veiculos;

import java.io.Serializable;
import java.math.BigDecimal;

public class Tarifa implements Serializable {

    //VARIÁVEIS
    private final BigDecimal desbloqueio;
    private final BigDecimal valorPorMinuto;

    //CONSTRUTOR
    public Tarifa(BigDecimal desbloqueio, BigDecimal valorPorMinuto) {
        this.desbloqueio = desbloqueio;
        this.valorPorMinuto = valorPorMinuto;
    }

    //MÉTODOS
    public BigDecimal valorCheio(int minutos) {
        return BigDecimal.valueOf(minutos).multiply(this.valorPorMinuto).add(this.desbloqueio);
    }

    //GETTERS
    public BigDecimal getDesbloqueio() { return desbloqueio; }
    public BigDecimal getValorPorMinuto() { return valorPorMinuto; }
}