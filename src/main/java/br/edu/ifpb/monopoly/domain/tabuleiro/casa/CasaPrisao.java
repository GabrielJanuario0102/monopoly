package br.edu.ifpb.monopoly.domain.tabuleiro.casa;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class CasaPrisao extends Casa {

    private final int turnosPenalidade;

    public CasaPrisao(String nome, int turnosPenalidade) {
        super(nome);

        if (turnosPenalidade <= 0) {
            throw new IllegalArgumentException("Penalidade inválida.");
        }

        this.turnosPenalidade = turnosPenalidade;
    }

    @Override
    public void executarAcao(Turno turno) {
        turno.getJogador().penalizar(turnosPenalidade);
        turno.aguardarEncerramento();
    }
}