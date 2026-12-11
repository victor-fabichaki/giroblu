package org.example.negocio.veiculos;

import java.math.BigDecimal;

public class BicicletaMecanica extends Veiculo {

    //VARIÁVEIS
    private static final Tarifa TARIFA = new Tarifa(new BigDecimal("1.00"), new BigDecimal("0.15"));

    //CONSTRUTOR
    public BicicletaMecanica(String codigo, String modelo) {
        super(codigo, modelo);
    }

    //GETTERS
    @Override
    public Tarifa getTarifa() {
        return TARIFA;
    }

    @Override
    public String getNomeTipo() {
        return "Bicicleta Mecânica";
    }
}