package org.example.negocio.transac;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface Lancamento extends Serializable {
    public LocalDateTime getDataHora();
    public BigDecimal getValorLancamento();
    public String getDescricao();
}
