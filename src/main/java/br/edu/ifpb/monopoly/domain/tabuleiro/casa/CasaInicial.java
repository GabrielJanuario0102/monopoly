package br.edu.ifpb.monopoly.domain.tabuleiro.casa;

import java.math.BigDecimal;

public class CasaInicial extends Casa{

    public CasaInicial(String nome, BigDecimal recompensa) {
        super(nome);
        this.recompensa = recompensa;
    }

    private final BigDecimal recompensa;
}
