package org.example.negocio.transac;

import org.example.negocio.excecoes.DadosInvalidosException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Faturamento {

    //VARIÁVEIS
    private final LocalDate dataInicial;
    private final LocalDate dataFinal;
    private final Map<String, ItemFaturamento> itens = new LinkedHashMap<>();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    //CONSTRUTOR
    public Faturamento(LocalDate dataInicial, LocalDate dataFinal) throws DadosInvalidosException {
        if (dataInicial == null || dataFinal == null) {
            throw new DadosInvalidosException("Data inicial e data final são obrigatórias");
        }
        if (dataFinal.isBefore(dataInicial)) {
            throw new DadosInvalidosException("Data final não pode ser anterior à data inicial");
        }
        this.dataInicial = dataInicial;
        this.dataFinal = dataFinal;
    }

    //MÉTODOS
    public void registrar(Viagem viagem) {
        if (viagem == null || viagem.isEmAndamento()) {
            return;
        }
        LocalDate dataEncerramento = viagem.getFim().toLocalDate();
        if (dataEncerramento.isBefore(dataInicial) || dataEncerramento.isAfter(dataFinal)) {
            return;
        }
        String tipo = viagem.getVeiculo().getNomeTipo();
        ItemFaturamento item = itens.computeIfAbsent(tipo, ItemFaturamento::new);
        item.acumular(viagem.getValorCobrado());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Faturamento (")
                .append(dataInicial.format(FORMATTER))
                .append(" a ")
                .append(dataFinal.format(FORMATTER))
                .append(")\n");
        if (itens.isEmpty()) {
            sb.append("Nenhuma viagem encerrada no período.\n");
        } else {
            for (ItemFaturamento item : itens.values()) {
                sb.append(" - ").append(item).append("\n");
            }
        }
        sb.append("Total geral: ").append(getQuantidadeTotal())
                .append(" viagem(ns) | R$ ").append(getValorTotal().toPlainString());
        return sb.toString();
    }

    //GETTERS
    public int getQuantidadeTotal() {
        int total = 0;
        for (ItemFaturamento item : itens.values()) {
            total += item.getQuantidade();
        }
        return total;
    }

    public BigDecimal getValorTotal() {
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (ItemFaturamento item : itens.values()) {
            total = total.add(item.getValorArrecadado());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public List<ItemFaturamento> getItens() {
        return Collections.unmodifiableList(new ArrayList<>(itens.values()));
    }

    public LocalDate getDataInicial() {
        return dataInicial;
    }

    public LocalDate getDataFinal() {
        return dataFinal;
    }
}
