package br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves;

import br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.carta.Carta;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Baralho {

    private final List<Carta> cartas;

    public Baralho(List<Carta> cartas) {
        if (cartas == null || cartas.isEmpty()) {
            throw new IllegalArgumentException(
                    "O baralho deve possuir cartas."
            );
        }

        this.cartas = List.copyOf(cartas);
    }

    public Carta sortear() {
        int indice = ThreadLocalRandom.current()
                .nextInt(cartas.size());

        return cartas.get(indice);
    }

    public int getQuantidadeCartas() {
        return cartas.size();
    }
}