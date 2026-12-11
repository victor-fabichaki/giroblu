package org.example.negocio.user;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.example.negocio.transac.Carteira;
import org.example.negocio.veiculos.Veiculo;

import java.io.Serializable;
import java.math.BigDecimal;

public class Usuario implements Serializable {

    //VARIÁVEIS
    private final String nome;
    private final String email;
    private final Plano plano;
    private final Carteira carteira;

    //CONSTRUTOR
    public Usuario(String nome, String email, Plano plano) throws DadosInvalidosException {
        if (nome == null || nome.isBlank() || email == null || email.isBlank() || plano == null) {
            throw new DadosInvalidosException("Nome, email e plano devem estar preenchidos");
        }
        this.nome = nome.trim();
        this.email = email.trim();
        this.plano = plano;
        this.carteira = new Carteira();
    }

    //MÉTODOS
    public BigDecimal calcularValorViagem(Veiculo veiculo, int minutos) {
        return plano.calcularValor(veiculo, minutos);
    }

    @Override
    public String toString() {
        return nome + " (" + email + ") - " + plano.getNome();
    }

    //GETTERS
    public Plano getPlano() {
        return plano;
    }

    public String getEmail() {
        return email;
    }

    public String getNome() {
        return nome;
    }

    public Carteira getCarteira() {
        return carteira;
    }
}
