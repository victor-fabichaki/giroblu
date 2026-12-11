package org.example.negocio.sys;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.example.negocio.excecoes.EstacaoLotadaException;
import org.example.negocio.veiculos.Veiculo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Estacao implements Serializable {

    //VARIÁVEIS
    private final List<Veiculo> veiculos = new ArrayList<>();
    private final String nome;
    private final int vagas;

    //CONSTRUTOR
    public Estacao(String nome, int vagas) throws DadosInvalidosException {
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException("Nome não deve ser vazio");
        }
        if (vagas < 1) {
            throw new DadosInvalidosException("Quantia de vagas inválida");
        }
        this.nome = nome.trim();
        this.vagas = vagas;
    }

    //MÉTODOS
    public void estacionar(Veiculo veiculo) throws EstacaoLotadaException, DadosInvalidosException {
        if (veiculo == null) {
            throw new DadosInvalidosException("Veículo não pode ser nulo");
        }
        if (veiculos.contains(veiculo)) {
            throw new DadosInvalidosException("Veículo já está nesta estação");
        }
        if (veiculos.size() >= vagas) {
            throw new EstacaoLotadaException("A estação " + nome + " está lotada");
        }
        veiculos.add(veiculo);
    }

    public boolean temVagaLivre() {
        return veiculos.size() < vagas;
    }

    public void retirar(Veiculo veiculo) {
        veiculos.remove(veiculo);
    }

    public List<Veiculo> listarDisponiveis() {
        return veiculos.stream().filter(Veiculo::isDisponivel).toList();
    }

    public boolean contem(Veiculo veiculo) {
        return veiculos.contains(veiculo);
    }

    @Override
    public String toString() {
        return nome + " (" + veiculos.size() + "/" + vagas + " vagas ocupadas)";
    }

    //GETTERS
    public int getQuantidadeVeiculos() {
        return veiculos.size();
    }

    public List<Veiculo> getVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }

    public String getNome() {
        return nome;
    }

    public int getVagas() {
        return vagas;
    }
}
