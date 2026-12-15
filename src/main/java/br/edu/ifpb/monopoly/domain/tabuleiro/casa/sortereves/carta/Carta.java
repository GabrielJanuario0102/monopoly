package br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.carta;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;

public interface Carta {

    String descricao();

    void executar(Jogador jogador);
}