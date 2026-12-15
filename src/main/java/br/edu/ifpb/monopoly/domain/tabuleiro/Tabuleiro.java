package br.edu.ifpb.monopoly.domain.tabuleiro;

import br.edu.ifpb.monopoly.domain.tabuleiro.casa.Casa;

import java.util.List;

public class Tabuleiro {
    private final List<Casa> casas;

    public Tabuleiro(List<Casa> casas) {
        this.casas = casas;
    }
}
