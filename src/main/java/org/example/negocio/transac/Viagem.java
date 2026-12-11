package org.example.negocio.transac;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.example.negocio.excecoes.RegraNegocioException;
import org.example.negocio.sys.Estacao;
import org.example.negocio.user.Usuario;
import org.example.negocio.veiculos.Veiculo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class Viagem implements Lancamento {

    //VARIÁVEIS
    private final Usuario usuario;
    private final Veiculo veiculo;
    private final Estacao origem;
    private Estacao destino;
    private final LocalDateTime inicio;
    private LocalDateTime fim;
    private int duracaoMinutos;
    private BigDecimal valorCobrado;

    //CONSTRUTOR
    public Viagem(Usuario usuario, Veiculo veiculo, Estacao origem, LocalDateTime inicio)
            throws DadosInvalidosException {
        if (usuario == null || veiculo == null || origem == null || inicio == null) {
            throw new DadosInvalidosException("Usuário, veículo, estação de origem e data/hora de início são obrigatórios");
        }
        this.usuario = usuario;
        this.veiculo = veiculo;
        this.origem = origem;
        this.inicio = inicio;
    }

    //MÉTODOS
    public void encerrar(Estacao destino, LocalDateTime fim) throws RegraNegocioException {
        if (!isEmAndamento()) {
            throw new RegraNegocioException("Viagem já foi encerrada");
        }
        if (destino == null) {
            throw new DadosInvalidosException("Estação de destino não pode ser nula");
        }
        if (fim == null) {
            throw new DadosInvalidosException("Data e hora de término não podem ser nulas");
        }
        if (!fim.isAfter(inicio)) {
            throw new DadosInvalidosException("Data e hora de término devem ser posteriores ao início");
        }

        int minutos = (int) Duration.between(inicio, fim).toMinutes();
        BigDecimal valor = usuario.calcularValorViagem(veiculo, minutos).setScale(2, RoundingMode.HALF_UP);

        destino.estacionar(veiculo);
        try {
            veiculo.devolver(minutos);
        } catch (RegraNegocioException e) {
            destino.retirar(veiculo);
            throw e;
        }

        this.destino = destino;
        this.fim = fim;
        this.duracaoMinutos = minutos;
        this.valorCobrado = valor;

        usuario.getCarteira().debitar(this);
    }

    public boolean isEmAndamento() {
        return fim == null;
    }

    //GETTERS
    @Override
    public LocalDateTime getDataHora() {
        return fim;
    }

    @Override
    public BigDecimal getValorLancamento() {
        if (valorCobrado == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return valorCobrado.negate();
    }

    @Override
    public String getDescricao() {
        return "Viagem - " + veiculo.getNomeTipo() + " (" + veiculo.getCodigo() + ") - " + duracaoMinutos + " min";
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public Estacao getOrigem() {
        return origem;
    }

    public Estacao getDestino() {
        return destino;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFim() {
        return fim;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public BigDecimal getValorCobrado() {
        return valorCobrado;
    }
}
