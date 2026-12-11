package org.example.negocio.veiculos;

import java.math.BigDecimal;

public class PatineteEletrico extends VeiculoEletrico {

    //VARIÁVEIS
    private static final Tarifa TARIFA = new Tarifa(new BigDecimal("3.00"), new BigDecimal("0.40"));

    //CONSTRUTOR
    public PatineteEletrico(String codigo, String modelo) {
        super(codigo, modelo);
    }

    //MÉTODOS
    @Override
    public boolean permiteDescontoUniversitario() {
        return false;
    }

    //GETTERS
    @Override
    protected int getConsumoPorMinuto() {
        return 2;
    }

    @Override
    public Tarifa getTarifa() {
        return TARIFA;
    }

    @Override
    public String getNomeTipo() {
        return "Patinete Elétrico";
    }
}
