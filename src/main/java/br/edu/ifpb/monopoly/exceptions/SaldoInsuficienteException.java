package br.edu.ifpb.monopoly.exceptions;

public class SaldoInsuficienteException extends IllegalStateException {
    public SaldoInsuficienteException(String message) {
        super(message);
    }
}
