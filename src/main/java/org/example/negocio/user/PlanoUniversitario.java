package org.example.negocio.user;

import org.example.negocio.veiculos.Veiculo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PlanoUniversitario implements Plano {

    public static final BigDecimal PERCENTUAL_DESCONTO = new BigDecimal("0.50");

    @Override
    public BigDecimal calcularValor(Veiculo veiculo, int minutos) {
        BigDecimal valor = veiculo.getTarifa().valorCheio(minutos);

        if (veiculo.permiteDescontoUniversitario()) {
            valor = valor.multiply(PERCENTUAL_DESCONTO);
        }

        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNome() {
        return "Plano Universitário";
    }
}