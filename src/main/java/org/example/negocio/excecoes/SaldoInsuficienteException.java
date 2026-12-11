package org.example.negocio.excecoes;

public class SaldoInsuficienteException extends RegraNegocioException {
    public SaldoInsuficienteException(String message) {
        super(message);
    }
}
