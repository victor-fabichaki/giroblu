package org.example.apresentacao;

import org.example.negocio.sys.Estacao;
import org.example.negocio.sys.Persistencia;
import org.example.negocio.sys.SistemaGiroBlu;
import org.example.negocio.transac.Faturamento;
import org.example.negocio.transac.ItemExtrato;
import org.example.negocio.transac.Viagem;
import org.example.negocio.user.Plano;
import org.example.negocio.user.PlanoAvulso;
import org.example.negocio.user.PlanoMensal;
import org.example.negocio.user.PlanoUniversitario;
import org.example.negocio.user.Usuario;
import org.example.negocio.veiculos.BicicletaEletrica;
import org.example.negocio.veiculos.BicicletaMecanica;
import org.example.negocio.veiculos.PatineteEletrico;
import org.example.negocio.veiculos.Veiculo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TelaPrincipal extends JFrame {

    //VARIÁVEIS
    private static final DateTimeFormatter FMT_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Persistencia persistencia = new Persistencia();
    private SistemaGiroBlu sistema;

    private final JComboBox<Estacao> cbEstacaoVeiculo = new JComboBox<>();
    private final JComboBox<Usuario> cbUsuarioRecarga = new JComboBox<>();
    private final JComboBox<Usuario> cbUsuarioInicio = new JComboBox<>();
    private final JComboBox<Estacao> cbEstacaoOrigem = new JComboBox<>();
    private final JComboBox<Veiculo> cbVeiculoInicio = new JComboBox<>();
    private final JComboBox<Usuario> cbUsuarioFim = new JComboBox<>();
    private final JComboBox<Estacao> cbEstacaoDestino = new JComboBox<>();
    private final JComboBox<Veiculo> cbVeiculoFrota = new JComboBox<>();
    private final JComboBox<Estacao> cbEstacaoConsulta = new JComboBox<>();
    private final JComboBox<Usuario> cbUsuarioExtrato = new JComboBox<>();

    private final JTextArea txtResultado = new JTextArea(14, 55);

    //CONSTRUTOR
    public TelaPrincipal() {
        super("GiroBlu");
        carregarSistema();

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salvarSistema();
                dispose();
            }
        });

        setLayout(new BorderLayout(8, 8));

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Cadastros", criarAbaCadastros());
        abas.addTab("Recarga e Viagens", criarAbaViagens());
        abas.addTab("Frota", criarAbaFrota());
        abas.addTab("Consultas", criarAbaConsultas());
        add(abas, BorderLayout.CENTER);

        atualizarCombos();
        pack();
        setLocationRelativeTo(null);
    }

    //MÉTODOS
    private JPanel criarAbaCadastros() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

        JPanel pEstacao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pEstacao.setBorder(BorderFactory.createTitledBorder("Cadastrar Estação"));
        JTextField txtNomeEstacao = new JTextField(15);
        JTextField txtVagas = new JTextField(4);
        JButton btnEstacao = new JButton("Cadastrar");
        btnEstacao.addActionListener(e -> {
            try {
                int vagas = Integer.parseInt(txtVagas.getText().trim());
                sistema.cadastrarEstacao(txtNomeEstacao.getText(), vagas);
                salvarSistema();
                atualizarCombos();
                txtNomeEstacao.setText("");
                txtVagas.setText("");
                mostrarInfo("Estação cadastrada com sucesso.");
            } catch (NumberFormatException ex) {
                mostrarErro("Informe um número inteiro válido para vagas.");
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });
        pEstacao.add(new JLabel("Nome:"));
        pEstacao.add(txtNomeEstacao);
        pEstacao.add(new JLabel("Vagas:"));
        pEstacao.add(txtVagas);
        pEstacao.add(btnEstacao);

        JPanel pVeiculo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pVeiculo.setBorder(BorderFactory.createTitledBorder("Cadastrar Veículo"));
        JComboBox<String> cbTipo = new JComboBox<>(new String[]{
                "Bicicleta Mecânica", "Bicicleta Elétrica", "Patinete Elétrico"
        });
        JTextField txtCodigo = new JTextField(8);
        JTextField txtModelo = new JTextField(12);
        JButton btnVeiculo = new JButton("Cadastrar");
        btnVeiculo.addActionListener(e -> {
            try {
                String codigo = txtCodigo.getText().trim();
                String modelo = txtModelo.getText().trim();
                Veiculo veiculo = switch (cbTipo.getSelectedIndex()) {
                    case 0 -> new BicicletaMecanica(codigo, modelo);
                    case 1 -> new BicicletaEletrica(codigo, modelo);
                    default -> new PatineteEletrico(codigo, modelo);
                };
                Estacao estacao = (Estacao) cbEstacaoVeiculo.getSelectedItem();
                sistema.cadastrarVeiculo(veiculo, estacao);
                salvarSistema();
                atualizarCombos();
                txtCodigo.setText("");
                txtModelo.setText("");
                mostrarInfo("Veículo cadastrado com sucesso.");
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });
        pVeiculo.add(new JLabel("Tipo:"));
        pVeiculo.add(cbTipo);
        pVeiculo.add(new JLabel("Código:"));
        pVeiculo.add(txtCodigo);
        pVeiculo.add(new JLabel("Modelo:"));
        pVeiculo.add(txtModelo);
        pVeiculo.add(new JLabel("Estação:"));
        pVeiculo.add(cbEstacaoVeiculo);
        pVeiculo.add(btnVeiculo);

        JPanel pUsuario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pUsuario.setBorder(BorderFactory.createTitledBorder("Cadastrar Usuário"));
        JTextField txtNomeUser = new JTextField(12);
        JTextField txtEmail = new JTextField(15);
        JComboBox<String> cbPlano = new JComboBox<>(new String[]{"Avulso", "Mensal", "Universitário"});
        JButton btnUsuario = new JButton("Cadastrar");
        btnUsuario.addActionListener(e -> {
            try {
                Plano plano = switch (cbPlano.getSelectedIndex()) {
                    case 0 -> new PlanoAvulso();
                    case 1 -> new PlanoMensal();
                    default -> new PlanoUniversitario();
                };
                sistema.cadastrarUsuario(txtNomeUser.getText(), txtEmail.getText(), plano);
                salvarSistema();
                atualizarCombos();
                txtNomeUser.setText("");
                txtEmail.setText("");
                mostrarInfo("Usuário cadastrado com sucesso.");
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });
        pUsuario.add(new JLabel("Nome:"));
        pUsuario.add(txtNomeUser);
        pUsuario.add(new JLabel("E-mail:"));
        pUsuario.add(txtEmail);
        pUsuario.add(new JLabel("Plano:"));
        pUsuario.add(cbPlano);
        pUsuario.add(btnUsuario);

        painel.add(pEstacao);
        painel.add(pVeiculo);
        painel.add(pUsuario);
        return painel;
    }

    private JPanel criarAbaViagens() {
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

        JPanel pRecarga = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pRecarga.setBorder(BorderFactory.createTitledBorder("Registrar Recarga"));
        JTextField txtValorRecarga = new JTextField(7);
        JTextField txtDataRecarga = new JTextField(LocalDateTime.now().format(FMT_DATA_HORA), 14);
        JButton btnRecarga = new JButton("Recarregar");
        btnRecarga.addActionListener(e -> {
            try {
                Usuario usuario = (Usuario) cbUsuarioRecarga.getSelectedItem();
                BigDecimal valor = new BigDecimal(txtValorRecarga.getText().trim().replace(",", "."));
                LocalDateTime dataHora = parseDataHora(txtDataRecarga.getText());
                sistema.registrarRecarga(usuario, valor, dataHora);
                salvarSistema();
                txtValorRecarga.setText("");
                mostrarInfo("Recarga registrada. Saldo atual: R$ " + usuario.getCarteira().getSaldo().toPlainString());
            } catch (NumberFormatException ex) {
                mostrarErro("Informe um valor numérico válido.");
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });
        pRecarga.add(new JLabel("Usuário:"));
        pRecarga.add(cbUsuarioRecarga);
        pRecarga.add(new JLabel("Valor (R$):"));
        pRecarga.add(txtValorRecarga);
        pRecarga.add(new JLabel("Data/Hora:"));
        pRecarga.add(txtDataRecarga);
        pRecarga.add(btnRecarga);

        JPanel pInicio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pInicio.setBorder(BorderFactory.createTitledBorder("Iniciar Viagem"));
        JTextField txtDataInicio = new JTextField(LocalDateTime.now().format(FMT_DATA_HORA), 14);
        JButton btnIniciar = new JButton("Iniciar");
        btnIniciar.addActionListener(e -> {
            try {
                Usuario usuario = (Usuario) cbUsuarioInicio.getSelectedItem();
                Estacao origem = (Estacao) cbEstacaoOrigem.getSelectedItem();
                Veiculo veiculo = (Veiculo) cbVeiculoInicio.getSelectedItem();
                LocalDateTime inicio = parseDataHora(txtDataInicio.getText());
                sistema.iniciarViagem(usuario, origem, veiculo, inicio);
                salvarSistema();
                atualizarCombos();
                mostrarInfo("Viagem iniciada com sucesso.");
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });
        pInicio.add(new JLabel("Usuário:"));
        pInicio.add(cbUsuarioInicio);
        pInicio.add(new JLabel("Origem:"));
        pInicio.add(cbEstacaoOrigem);
        pInicio.add(new JLabel("Veículo:"));
        pInicio.add(cbVeiculoInicio);
        pInicio.add(new JLabel("Início:"));
        pInicio.add(txtDataInicio);
        pInicio.add(btnIniciar);

        JPanel pFim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pFim.setBorder(BorderFactory.createTitledBorder("Encerrar Viagem"));
        JTextField txtDataFim = new JTextField(LocalDateTime.now().plusMinutes(15).format(FMT_DATA_HORA), 14);
        JButton btnEncerrar = new JButton("Encerrar");
        btnEncerrar.addActionListener(e -> {
            try {
                Usuario usuario = (Usuario) cbUsuarioFim.getSelectedItem();
                Estacao destino = (Estacao) cbEstacaoDestino.getSelectedItem();
                LocalDateTime fim = parseDataHora(txtDataFim.getText());
                Viagem viagem = sistema.encerrarViagem(usuario, destino, fim);
                salvarSistema();
                atualizarCombos();
                mostrarInfo("Viagem encerrada!\nDuração: " + viagem.getDuracaoMinutos()
                        + " min\nValor cobrado: R$ " + viagem.getValorCobrado().toPlainString()
                        + "\nSaldo atual: R$ " + usuario.getCarteira().getSaldo().toPlainString());
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });
        pFim.add(new JLabel("Usuário:"));
        pFim.add(cbUsuarioFim);
        pFim.add(new JLabel("Destino:"));
        pFim.add(cbEstacaoDestino);
        pFim.add(new JLabel("Término:"));
        pFim.add(txtDataFim);
        pFim.add(btnEncerrar);

        painel.add(pRecarga);
        painel.add(pInicio);
        painel.add(pFim);
        return painel;
    }

    private JPanel criarAbaFrota() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painel.setBorder(BorderFactory.createTitledBorder("Manutenção e Recarga de Bateria"));

        JButton btnManutencao = new JButton("Enviar para Manutenção");
        JButton btnRetornar = new JButton("Retornar à Operação");
        JButton btnRecarregar = new JButton("Recarregar Bateria");

        btnManutencao.addActionListener(e -> {
            try {
                sistema.enviarParaManutencao((Veiculo) cbVeiculoFrota.getSelectedItem());
                salvarSistema();
                atualizarCombos();
                mostrarInfo("Veículo enviado para manutenção.");
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });

        btnRetornar.addActionListener(e -> {
            try {
                sistema.retornarDaManutencao((Veiculo) cbVeiculoFrota.getSelectedItem());
                salvarSistema();
                atualizarCombos();
                mostrarInfo("Veículo retornado à operação.");
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });

        btnRecarregar.addActionListener(e -> {
            try {
                sistema.recarregarBateria((Veiculo) cbVeiculoFrota.getSelectedItem());
                salvarSistema();
                atualizarCombos();
                mostrarInfo("Bateria recarregada para 100%.");
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });

        painel.add(new JLabel("Veículo:"));
        painel.add(cbVeiculoFrota);
        painel.add(btnManutencao);
        painel.add(btnRetornar);
        painel.add(btnRecarregar);
        return painel;
    }

    private JPanel criarAbaConsultas() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        JPanel controles = new JPanel();
        controles.setLayout(new BoxLayout(controles, BoxLayout.Y_AXIS));

        JPanel pDisp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnDisp = new JButton("Consultar Disponíveis");
        btnDisp.addActionListener(e -> {
            try {
                Estacao estacao = (Estacao) cbEstacaoConsulta.getSelectedItem();
                List<Veiculo> disponiveis = sistema.consultarDisponiveis(estacao);
                StringBuilder sb = new StringBuilder("Veículos disponíveis em " + estacao.getNome() + ":\n\n");
                if (disponiveis.isEmpty()) {
                    sb.append("Nenhum veículo disponível.");
                } else {
                    for (Veiculo v : disponiveis) {
                        sb.append(v.getDescricao()).append("\n--------------------\n");
                    }
                }
                txtResultado.setText(sb.toString());
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });
        pDisp.add(new JLabel("Estação:"));
        pDisp.add(cbEstacaoConsulta);
        pDisp.add(btnDisp);

        JPanel pExtrato = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnExtrato = new JButton("Emitir Extrato");
        btnExtrato.addActionListener(e -> {
            try {
                Usuario usuario = (Usuario) cbUsuarioExtrato.getSelectedItem();
                List<ItemExtrato> itens = sistema.emitirExtrato(usuario);
                StringBuilder sb = new StringBuilder("Extrato de " + usuario.getNome() + ":\n\n");
                if (itens.isEmpty()) {
                    sb.append("Nenhum lançamento registrado.");
                } else {
                    for (ItemExtrato item : itens) {
                        sb.append(item).append("\n");
                    }
                }
                sb.append("\nSaldo atual: R$ ").append(usuario.getCarteira().getSaldo().toPlainString());
                txtResultado.setText(sb.toString());
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });
        pExtrato.add(new JLabel("Usuário:"));
        pExtrato.add(cbUsuarioExtrato);
        pExtrato.add(btnExtrato);

        JPanel pFat = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtDataIni = new JTextField(LocalDate.now().withDayOfMonth(1).format(FMT_DATA), 10);
        JTextField txtDataFim = new JTextField(LocalDate.now().format(FMT_DATA), 10);
        JButton btnFat = new JButton("Consultar Faturamento");
        btnFat.addActionListener(e -> {
            try {
                LocalDate ini = parseData(txtDataIni.getText());
                LocalDate fim = parseData(txtDataFim.getText());
                Faturamento fat = sistema.consultarFaturamento(ini, fim);
                txtResultado.setText(fat.toString());
            } catch (Exception ex) {
                mostrarErro(ex.getMessage());
            }
        });
        pFat.add(new JLabel("De (dd/MM/yyyy):"));
        pFat.add(txtDataIni);
        pFat.add(new JLabel("Até:"));
        pFat.add(txtDataFim);
        pFat.add(btnFat);

        controles.add(pDisp);
        controles.add(pExtrato);
        controles.add(pFat);

        txtResultado.setEditable(false);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        painel.add(controles, BorderLayout.NORTH);
        painel.add(new JScrollPane(txtResultado), BorderLayout.CENTER);
        return painel;
    }

    private void atualizarCombos() {
        preencherCombo(cbEstacaoVeiculo, sistema.getEstacoes());
        preencherCombo(cbEstacaoOrigem, sistema.getEstacoes());
        preencherCombo(cbEstacaoDestino, sistema.getEstacoes());
        preencherCombo(cbEstacaoConsulta, sistema.getEstacoes());

        preencherCombo(cbUsuarioRecarga, sistema.getUsuarios());
        preencherCombo(cbUsuarioInicio, sistema.getUsuarios());
        preencherCombo(cbUsuarioFim, sistema.getUsuarios());
        preencherCombo(cbUsuarioExtrato, sistema.getUsuarios());

        preencherCombo(cbVeiculoInicio, sistema.getVeiculos());
        preencherCombo(cbVeiculoFrota, sistema.getVeiculos());

        ListCellRenderer<? super Veiculo> renderVeiculo = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Veiculo v) {
                    setText(v.getCodigo() + " - " + v.getNomeTipo() + " (" + v.getStatus() + ")");
                }
                return this;
            }
        };
        cbVeiculoInicio.setRenderer(renderVeiculo);
        cbVeiculoFrota.setRenderer(renderVeiculo);
    }

    private <T> void preencherCombo(JComboBox<T> combo, List<T> itens) {
        Object selecionado = combo.getSelectedItem();
        combo.removeAllItems();
        for (T item : itens) {
            combo.addItem(item);
        }
        if (selecionado != null) {
            combo.setSelectedItem(selecionado);
        }
    }

    private void salvarSistema() {
        try {
            persistencia.salvar(sistema);
        } catch (Exception ex) {
            mostrarErro("Erro ao salvar dados: " + ex.getMessage());
        }
    }

    private void carregarSistema() {
        try {
            sistema = persistencia.carregar();
        } catch (Exception ex) {
            sistema = new SistemaGiroBlu();
            mostrarErro("Erro ao carregar dados: " + ex.getMessage());
        }
    }

    private LocalDateTime parseDataHora(String texto) {
        try {
            return LocalDateTime.parse(texto.trim(), FMT_DATA_HORA);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Data/hora inválida. Use o formato dd/MM/yyyy HH:mm");
        }
    }

    private LocalDate parseData(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FMT_DATA);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Data inválida. Use o formato dd/MM/yyyy");
        }
    }

    private void mostrarInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "GiroBlu", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarErro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
