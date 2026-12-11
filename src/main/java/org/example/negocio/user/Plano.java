package org.example.negocio.user;

import org.example.negocio.veiculos.Veiculo;

import java.io.Serializable;
import java.math.BigDecimal;

public interface Plano extends Serializable {
    public BigDecimal calcularValor(Veiculo veiculo, int minutos);
    public String getNome();
}