package br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.carta;

import java.math.BigDecimal;

public record CartaRecompensa(
        String descricao,
        BigDecimal valor
) implements Carta {}