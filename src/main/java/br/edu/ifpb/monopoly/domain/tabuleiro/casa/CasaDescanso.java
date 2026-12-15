package br.edu.ifpb.monopoly.domain.tabuleiro.casa;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class CasaDescanso extends Casa {

    public CasaDescanso(String nome) {
        super(nome);
    }

    @Override
    public void executarAcao(Turno turno) {
        turno.aguardarEncerramento();
    }
}