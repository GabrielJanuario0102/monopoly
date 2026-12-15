package br.edu.ifpb.monopoly.domain.tabuleiro.casa;

import java.math.BigDecimal;

public class CasaImposto extends Casa{

    private final BigDecimal valorImposto;

    protected CasaImposto(String nome, BigDecimal valorImposto) {
        super(nome);
        this.valorImposto = valorImposto;
    }
}
