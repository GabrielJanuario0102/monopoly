package br.edu.ifpb.monopoly.domain.partida;

import java.util.List;
import java.util.Objects;

public record ResultadoPartida(
        ResultadoJogador vencedor,
        List<ResultadoJogador> jogadores
) {

    public ResultadoPartida {
        Objects.requireNonNull(vencedor);

        jogadores = List.copyOf(jogadores);
    }
}