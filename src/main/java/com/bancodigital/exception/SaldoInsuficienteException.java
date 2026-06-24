package com.bancodigital.exception;

public class SaldoInsuficienteException extends RuntimeException {

    public SaldoInsuficienteException(Long contaId) {
        super("Saldo insuficiente na conta: " + contaId);
    }
}
