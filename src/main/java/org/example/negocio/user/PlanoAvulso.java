package org.example.negocio.user;

import org.example.negocio.veiculos.Veiculo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PlanoAvulso implements Plano {

    @Override
    public BigDecimal calcularValor(Veiculo veiculo, int minutos) {
        return veiculo.getTarifa().valorCheio(minutos).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNome() {
        return "Plano Avulso";
    }
}
