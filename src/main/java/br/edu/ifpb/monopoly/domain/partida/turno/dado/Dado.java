package br.edu.ifpb.monopoly.domain.partida.turno.dado;

import java.util.concurrent.ThreadLocalRandom;

public class Dado {

    private final int quantidadeFaces;

    public Dado(int quantidadeFaces) {
        if (quantidadeFaces < 2) {
            throw new IllegalArgumentException(
                    "O dado deve possuir pelo menos duas faces."
            );
        }

        this.quantidadeFaces = quantidadeFaces;
    }

    public int lancar() {
        return ThreadLocalRandom.current()
                .nextInt(quantidadeFaces) + 1;
    }

    public int getQuantidadeFaces() {
        return quantidadeFaces;
    }
}