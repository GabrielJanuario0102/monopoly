package br.edu.ifpb.monopoly.domain.tabuleiro.casa;

public class CasaPrisao extends Casa{

    private final int turnosPenalidade;

    protected CasaPrisao(String nome, int turnosPenalidade) {
        super(nome);
        this.turnosPenalidade = turnosPenalidade;
    }
}
