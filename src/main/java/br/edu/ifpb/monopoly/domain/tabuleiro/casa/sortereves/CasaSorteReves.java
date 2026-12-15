package br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.Casa;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.carta.Carta;

import java.util.Objects;

public class CasaSorteReves extends Casa {

    private final Baralho baralho;

    public CasaSorteReves(String nome, Baralho baralho) {
        super(nome);
        this.baralho = Objects.requireNonNull(baralho);
    }

    @Override
    public void executarAcao(Turno turno) {
        Carta carta = baralho.sortear();

        carta.executar(turno);
    }
}