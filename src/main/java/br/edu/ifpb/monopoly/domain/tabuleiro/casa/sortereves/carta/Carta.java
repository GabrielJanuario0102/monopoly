package br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.carta;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public interface Carta {

    String descricao();

    void executar(Turno turno);
}