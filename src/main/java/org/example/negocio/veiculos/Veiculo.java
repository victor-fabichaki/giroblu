package org.example.negocio.veiculos;

import org.example.negocio.excecoes.RegraNegocioException;
import org.example.negocio.excecoes.VeiculoIndisponivelException;

import java.io.Serializable;

public abstract class Veiculo implements Serializable {

    //VARIÁVEIS
    private final String codigo;
    private final String modelo;
    private StatusVeiculo status = StatusVeiculo.DISPONIVEL;

    //CONSTRUTOR
    public Veiculo(String codigo, String modelo) {
        this.codigo = codigo;
        this.modelo = modelo;
    }

    //MÉTODOS
    public boolean isDisponivel(){
        return this.status == StatusVeiculo.DISPONIVEL;
    }

    public void liberar() throws VeiculoIndisponivelException {
        validarLiberacao();
        status = StatusVeiculo.EM_USO;
    }

    public void devolver(int minutosUso) throws VeiculoIndisponivelException {
        if (status == StatusVeiculo.EM_USO) {
            aplicarDesgaste(minutosUso);
            status = StatusVeiculo.DISPONIVEL;
        }
        else {
            throw new VeiculoIndisponivelException("Veículo " + codigo + " não pode ser devolvido fora de uso");
        }
    }

    public void enviarParaManutencao() throws VeiculoIndisponivelException {
        if (status == StatusVeiculo.EM_USO) {
            throw new VeiculoIndisponivelException("Veículo " + codigo + " não pode ser enviado para manutenção durante uso.");
        }
        status = StatusVeiculo.EM_MANUTENCAO;
    }

    public void retornarDaManutencao() throws VeiculoIndisponivelException {
        if (status != StatusVeiculo.EM_MANUTENCAO) {
            throw new VeiculoIndisponivelException("Veículo " + codigo + " não está em manutenção");
        }
        status = StatusVeiculo.DISPONIVEL;
    }

    public void recarregar() throws RegraNegocioException {
        throw new RegraNegocioException("Veículo " + codigo + " não possui bateria");
    }

    public boolean permiteDescontoUniversitario() {
        return true;
    }

    protected void validarLiberacao() throws VeiculoIndisponivelException {
        if (status != StatusVeiculo.DISPONIVEL) {
            throw new VeiculoIndisponivelException("Veículo " + codigo + " indisponível");
        }
    }

    protected void aplicarDesgaste(int minutosUso){}

    //GETTERS
    public abstract Tarifa getTarifa();

    public abstract String getNomeTipo();

    public String getDescricao() {
        return "Tipo: " + getNomeTipo() + "\n" + "Código: " + codigo + "\n" + "Modelo: " + modelo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getModelo() {
        return modelo;
    }

    public StatusVeiculo getStatus() {
        return status;
    }
}