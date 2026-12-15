package br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves;

import br.edu.ifpb.monopoly.domain.tabuleiro.casa.Casa;

public class CasaSorteReves extends Casa {

    private final Baralho baralho;

    protected CasaSorteReves(String nome, Baralho baralho) {
        super(nome);
        this.baralho = baralho;
    }

}
