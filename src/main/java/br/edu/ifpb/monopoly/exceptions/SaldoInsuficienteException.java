package br.edu.ifpb.monopoly.exceptions;

public class SaldoInsuficienteException extends IllegalStateException {

    public SaldoInsuficienteException() {
        super("Saldo insuficiente.");
    }

    public SaldoInsuficienteException(String mensagem) {
        super(mensagem);
    }
}