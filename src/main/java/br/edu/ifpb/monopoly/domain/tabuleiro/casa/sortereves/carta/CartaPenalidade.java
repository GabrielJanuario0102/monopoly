package br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.carta;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;

import java.math.BigDecimal;

public record CartaPenalidade(
        String descricao,
        BigDecimal valor
) implements Carta {

    public CartaPenalidade {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descrição inválida.");
        }

        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor inválido.");
        }
    }

    @Override
    public void executar(Jogador jogador) {
        jogador.pagar(valor);
    }
}