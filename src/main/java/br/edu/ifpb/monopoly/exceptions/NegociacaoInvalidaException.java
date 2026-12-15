package br.edu.ifpb.monopoly.exceptions;

public class NegociacaoInvalidaException
        extends IllegalStateException {

    public NegociacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}