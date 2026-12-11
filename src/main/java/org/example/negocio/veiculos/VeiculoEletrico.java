package org.example.negocio.veiculos;

import org.example.negocio.excecoes.VeiculoIndisponivelException;

public abstract class VeiculoEletrico extends Veiculo {

    //VARIÁVEIS
    private int bateria = 100;
    public static final int CARGA_MINIMA = 20;

    //CONSTRUTOR
    public VeiculoEletrico(String codigo, String modelo) {
        super(codigo, modelo);
    }

    //MÉTODOS
    @Override
    public void recarregar() throws VeiculoIndisponivelException {
        if (getStatus() == StatusVeiculo.EM_USO) {
            throw new VeiculoIndisponivelException("Veículo " + getCodigo() + " em uso não pode ser recarregado");
        }
        bateria = 100;
    }

    @Override
    protected void validarLiberacao() throws VeiculoIndisponivelException {
        super.validarLiberacao();
        if (bateria < CARGA_MINIMA) {
            throw new VeiculoIndisponivelException("Bateria abaixo do mínimo (" + bateria + "%)");
        }
    }

    @Override
    protected void aplicarDesgaste(int minutosUso) {
        bateria = Math.max(0, bateria - getConsumoPorMinuto() * minutosUso);
    }

    //GETTERS
    @Override
    public String getDescricao() {
        return super.getDescricao() + "\nBateria: " + bateria + "%";
    }

    protected abstract int getConsumoPorMinuto();

    public int getBateria() {
        return bateria;
    }
}
