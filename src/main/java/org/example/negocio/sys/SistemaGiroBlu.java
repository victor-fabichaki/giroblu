package org.example.negocio.sys;

import org.example.negocio.excecoes.DadosInvalidosException;
import org.example.negocio.excecoes.RegraNegocioException;
import org.example.negocio.excecoes.SaldoInsuficienteException;
import org.example.negocio.excecoes.VeiculoIndisponivelException;
import org.example.negocio.transac.Faturamento;
import org.example.negocio.transac.ItemExtrato;
import org.example.negocio.transac.Recarga;
import org.example.negocio.transac.Viagem;
import org.example.negocio.user.Plano;
import org.example.negocio.user.Usuario;
import org.example.negocio.veiculos.Veiculo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SistemaGiroBlu implements Serializable {

    //VARIÁVEIS
    private final List<Estacao> estacoes = new ArrayList<>();
    private final List<Veiculo> veiculos = new ArrayList<>();
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Viagem> viagens = new ArrayList<>();

    //MÉTODOS
    public Estacao cadastrarEstacao(String nome, int vagas) throws DadosInvalidosException {
        Estacao nova = new Estacao(nome, vagas);
        boolean duplicada = estacoes.stream()
                .anyMatch(e -> e.getNome().equalsIgnoreCase(nova.getNome()));
        if (duplicada) {
            throw new DadosInvalidosException("Já existe uma estação cadastrada com o nome " + nova.getNome());
        }
        estacoes.add(nova);
        return nova;
    }

    public void cadastrarVeiculo(Veiculo veiculo, Estacao estacao) throws RegraNegocioException {
        if (veiculo == null) {
            throw new DadosInvalidosException("Veículo não pode ser nulo");
        }
        if (veiculo.getCodigo() == null || veiculo.getCodigo().isBlank()
                || veiculo.getModelo() == null || veiculo.getModelo().isBlank()) {
            throw new DadosInvalidosException("Código e modelo do veículo devem estar preenchidos");
        }
        if (estacao == null || !estacoes.contains(estacao)) {
            throw new DadosInvalidosException("Estação inválida ou não cadastrada");
        }
        boolean codigoDuplicado = veiculos.stream()
                .anyMatch(v -> v.getCodigo().equalsIgnoreCase(veiculo.getCodigo().trim()));
        if (codigoDuplicado) {
            throw new DadosInvalidosException("Já existe um veículo cadastrado com o código " + veiculo.getCodigo());
        }
        estacao.estacionar(veiculo);
        veiculos.add(veiculo);
    }

    public Usuario cadastrarUsuario(String nome, String email, Plano plano) throws DadosInvalidosException {
        Usuario novo = new Usuario(nome, email, plano);
        boolean duplicado = usuarios.stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(novo.getEmail()));
        if (duplicado) {
            throw new DadosInvalidosException("Já existe um usuário cadastrado com o e-mail " + novo.getEmail());
        }
        usuarios.add(novo);
        return novo;
    }

    public void registrarRecarga(Usuario usuario, BigDecimal valor, LocalDateTime dataHora)
            throws DadosInvalidosException {
        if (usuario == null || !usuarios.contains(usuario)) {
            throw new DadosInvalidosException("Usuário inválido ou não cadastrado");
        }
        Recarga recarga = new Recarga(dataHora, valor);
        usuario.getCarteira().creditar(recarga);
    }

    public Viagem iniciarViagem(Usuario usuario, Estacao estacao, Veiculo veiculo, LocalDateTime inicio)
            throws RegraNegocioException {
        if (usuario == null || !usuarios.contains(usuario)) {
            throw new DadosInvalidosException("Usuário inválido ou não cadastrado");
        }
        if (estacao == null || !estacoes.contains(estacao)) {
            throw new DadosInvalidosException("Estação inválida ou não cadastrada");
        }
        if (veiculo == null || !veiculos.contains(veiculo)) {
            throw new DadosInvalidosException("Veículo inválido ou não cadastrado");
        }
        if (inicio == null) {
            throw new DadosInvalidosException("Data e hora de início são obrigatórias");
        }
        if (buscarViagemEmAndamento(usuario) != null) {
            throw new RegraNegocioException("Usuário já possui uma viagem em andamento");
        }
        if (!usuario.getCarteira().possuiSaldoMinimo()) {
            throw new SaldoInsuficienteException(
                    "Saldo insuficiente para iniciar viagem (mínimo R$ 5,00; saldo atual R$ "
                            + usuario.getCarteira().getSaldo().toPlainString() + ")");
        }
        if (!estacao.contem(veiculo)) {
            throw new VeiculoIndisponivelException(
                    "Veículo " + veiculo.getCodigo() + " não está estacionado na estação " + estacao.getNome());
        }

        veiculo.liberar();
        estacao.retirar(veiculo);

        Viagem viagem = new Viagem(usuario, veiculo, estacao, inicio);
        viagens.add(viagem);
        return viagem;
    }

    public Viagem encerrarViagem(Usuario usuario, Estacao destino, LocalDateTime fim)
            throws RegraNegocioException {
        if (usuario == null || !usuarios.contains(usuario)) {
            throw new DadosInvalidosException("Usuário inválido ou não cadastrado");
        }
        if (destino == null || !estacoes.contains(destino)) {
            throw new DadosInvalidosException("Estação de destino inválida ou não cadastrada");
        }
        Viagem viagem = buscarViagemEmAndamento(usuario);
        if (viagem == null) {
            throw new RegraNegocioException("Usuário não possui viagem em andamento");
        }
        viagem.encerrar(destino, fim);
        return viagem;
    }

    public void enviarParaManutencao(Veiculo veiculo) throws RegraNegocioException {
        if (veiculo == null) {
            throw new DadosInvalidosException("Veículo não pode ser nulo");
        }
        veiculo.enviarParaManutencao();
    }

    public void retornarDaManutencao(Veiculo veiculo) throws RegraNegocioException {
        if (veiculo == null) {
            throw new DadosInvalidosException("Veículo não pode ser nulo");
        }
        veiculo.retornarDaManutencao();
    }

    public void recarregarBateria(Veiculo veiculo) throws RegraNegocioException {
        if (veiculo == null) {
            throw new DadosInvalidosException("Veículo não pode ser nulo");
        }
        veiculo.recarregar();
    }

    public List<Veiculo> consultarDisponiveis(Estacao estacao) throws DadosInvalidosException {
        if (estacao == null) {
            throw new DadosInvalidosException("Estação não pode ser nula");
        }
        return estacao.listarDisponiveis();
    }

    public List<ItemExtrato> emitirExtrato(Usuario usuario) throws DadosInvalidosException {
        if (usuario == null) {
            throw new DadosInvalidosException("Usuário não pode ser nulo");
        }
        return usuario.getCarteira().gerarExtrato();
    }

    public Faturamento consultarFaturamento(LocalDate dataInicial, LocalDate dataFinal)
            throws DadosInvalidosException {
        Faturamento faturamento = new Faturamento(dataInicial, dataFinal);
        for (Viagem viagem : viagens) {
            faturamento.registrar(viagem);
        }
        return faturamento;
    }

    private Viagem buscarViagemEmAndamento(Usuario usuario) {
        for (Viagem viagem : viagens) {
            if (viagem.isEmAndamento() && viagem.getUsuario().equals(usuario)) {
                return viagem;
            }
        }
        return null;
    }

    //GETTERS
    public List<Estacao> getEstacoes() {
        return Collections.unmodifiableList(estacoes);
    }

    public List<Veiculo> getVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }

    public List<Usuario> getUsuarios() {
        return Collections.unmodifiableList(usuarios);
    }

    public List<Viagem> getViagens() {
        return Collections.unmodifiableList(viagens);
    }

    public List<Viagem> getViagensEmAndamento() {
        return viagens.stream().filter(Viagem::isEmAndamento).toList();
    }
}
