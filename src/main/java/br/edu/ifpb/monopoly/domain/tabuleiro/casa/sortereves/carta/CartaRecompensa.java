package br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.carta;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

import java.math.BigDecimal;

public record CartaRecompensa(
        String descricao,
        BigDecimal valor
) implements Carta {

    public CartaRecompensa {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição inválida.");
        }

        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor inválido.");
        }
    }

    @Override
    public void executar(Turno turno) {
        turno.getJogador().receber(valor);
        turno.aguardarEncerramento();
    }
}