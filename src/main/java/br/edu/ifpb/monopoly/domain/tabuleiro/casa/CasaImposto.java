package br.edu.ifpb.monopoly.domain.tabuleiro.casa;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

import java.math.BigDecimal;

public class CasaImposto extends Casa {

    private final BigDecimal valorImposto;

    public CasaImposto(String nome, BigDecimal valorImposto) {
        super(nome);

        if (valorImposto == null || valorImposto.signum() <= 0) {
            throw new IllegalArgumentException("Imposto inválido.");
        }

        this.valorImposto = valorImposto;
    }

    @Override
    public void executarAcao(Turno turno) {
        turno.registrarImposto(valorImposto);
    }
}