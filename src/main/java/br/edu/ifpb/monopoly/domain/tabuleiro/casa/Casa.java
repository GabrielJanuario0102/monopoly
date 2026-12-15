package br.edu.ifpb.monopoly.domain.tabuleiro.casa;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

import java.math.BigDecimal;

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

    public BigDecimal recompensaPorVolta() {
        return BigDecimal.ZERO;
    }
}