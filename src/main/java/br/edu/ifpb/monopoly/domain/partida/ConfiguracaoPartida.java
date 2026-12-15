package br.edu.ifpb.monopoly.domain.partida;

import java.math.BigDecimal;

public record ConfiguracaoPartida(
        BigDecimal saldoInicial,
        int minimoJogadores,
        int maximoJogadores
) {}