package org.example.negocio.transac;

import org.example.negocio.excecoes.DadosInvalidosException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Carteira implements Serializable {

    //VARIÁVEIS
    private BigDecimal saldo = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private final List<Lancamento> lancamentos = new ArrayList<>();
    public static final BigDecimal SALDO_MINIMO_VIAGEM = new BigDecimal("5.00");

    //MÉTODOS
    public void creditar(Recarga recarga) throws DadosInvalidosException {
        if (recarga == null) {
            throw new DadosInvalidosException("Recarga não pode ser nula");
        }
        saldo = saldo.add(recarga.getValorLancamento()).setScale(2, RoundingMode.HALF_UP);
        lancamentos.add(recarga);
    }

    public void debitar(Viagem viagem) throws DadosInvalidosException {
        if (viagem == null || viagem.isEmAndamento()) {
            throw new DadosInvalidosException("Apenas viagens encerradas podem ser debitadas");
        }
        saldo = saldo.add(viagem.getValorLancamento()).setScale(2, RoundingMode.HALF_UP);
        lancamentos.add(viagem);
    }

    public boolean possuiSaldoMinimo() {
        return saldo.compareTo(SALDO_MINIMO_VIAGEM) >= 0;
    }

    public List<ItemExtrato> gerarExtrato() {
        List<Lancamento> ordenados = new ArrayList<>(lancamentos);
        ordenados.sort(Comparator.comparing(Lancamento::getDataHora));

        List<ItemExtrato> extrato = new ArrayList<>();
        BigDecimal saldoAcumulado = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Lancamento l : ordenados) {
            saldoAcumulado = saldoAcumulado.add(l.getValorLancamento()).setScale(2, RoundingMode.HALF_UP);
            extrato.add(new ItemExtrato(l.getDataHora(), l.getDescricao(),
                    l.getValorLancamento(), saldoAcumulado));
        }
        return extrato;
    }

    //GETTERS
    public BigDecimal getSaldo() {
        return saldo;
    }
}
