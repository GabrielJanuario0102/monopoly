package br.edu.ifpb.monopoly.domain.tabuleiro.casa;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public abstract class Casa {

    private final String nome;

    protected Casa(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome inválido.");
        }

        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public abstract void executarAcao(Turno turno);
}