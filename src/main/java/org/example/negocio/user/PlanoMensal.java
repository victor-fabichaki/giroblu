package org.example.negocio.user;

import org.example.negocio.veiculos.Veiculo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PlanoMensal implements Plano {
    public static final int MINUTOS_GRATUITOS = 15;

    @Override
    public BigDecimal calcularValor(Veiculo veiculo, int minutos) {

        int minutosPagos = Math.max(0, minutos - MINUTOS_GRATUITOS);

        return BigDecimal.valueOf(minutosPagos)
                .multiply(veiculo.getTarifa().getValorPorMinuto())
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNome() {
        return "Plano Mensal";
    }
}