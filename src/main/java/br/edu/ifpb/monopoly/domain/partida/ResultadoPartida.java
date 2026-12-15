package br.edu.ifpb.monopoly.domain.partida;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;

import java.util.List;

public record ResultadoPartida(
        Jogador vencedor,
        List<Jogador> jogadores
) {}