package br.edu.ifpb.monopoly.domain.partida;

import java.math.BigDecimal;

public record ConfiguracaoPartida(
        BigDecimal saldoInicial,
        int minimoJogadores,
        int maximoJogadores
) {

    public ConfiguracaoPartida {
        if (saldoInicial == null || saldoInicial.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Saldo inicial inválido."
            );
        }

        if (minimoJogadores < 2) {
            throw new IllegalArgumentException(
                    "São necessários pelo menos dois jogadores."
            );
        }

        if (maximoJogadores < minimoJogadores) {
            throw new IllegalArgumentException(
                    "Quantidade máxima de jogadores inválida."
            );
        }
    }
}