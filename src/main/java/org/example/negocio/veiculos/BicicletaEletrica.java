package org.example.negocio.veiculos;

import java.math.BigDecimal;

public class BicicletaEletrica extends VeiculoEletrico {

    //VARIÁVEIS
    private static final Tarifa TARIFA = new Tarifa(new BigDecimal("2.00"), new BigDecimal("0.30"));

    //CONSTRUTOR
    public BicicletaEletrica(String codigo, String modelo) {
        super(codigo, modelo);
    }

    //GETTERS
    @Override
    protected int getConsumoPorMinuto() {
        return 1;
    }

    @Override
    public Tarifa getTarifa() {
        return TARIFA;
    }

    @Override
    public String getNomeTipo() {
        return "Bicicleta Elétrica";
    }
}
