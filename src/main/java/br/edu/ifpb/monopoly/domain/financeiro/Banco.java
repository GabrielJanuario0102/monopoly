package br.edu.ifpb.monopoly.domain.financeiro;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;

import java.math.BigDecimal;
import java.util.Objects;

public class Banco {

    public void recompensar(Jogador jogador, BigDecimal valor) {
        Objects.requireNonNull(jogador);

        jogador.receber(valor);
    }

    public void cobrar(Jogador jogador, BigDecimal valor) {
        Objects.requireNonNull(jogador);

        jogador.pagar(valor);
    }

    public void transferir(
            Jogador origem,
            Jogador destino,
            BigDecimal valor
    ) {
        Objects.requireNonNull(origem);
        Objects.requireNonNull(destino);

        if (origem == destino) {
            throw new IllegalArgumentException(
                    "Não é possível transferir para si mesmo."
            );
        }

        origem.pagar(valor);
        destino.receber(valor);
    }
}