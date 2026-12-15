package br.edu.ifpb.monopoly.domain.partida;

import br.edu.ifpb.monopoly.domain.jogador.Personagem;
import br.edu.ifpb.monopoly.domain.jogador.StatusJogador;

import java.math.BigDecimal;

public record ResultadoJogador(
        String nome,
        Personagem personagem,
        BigDecimal saldo,
        BigDecimal patrimonio,
        int quantidadePropriedades,
        StatusJogador status
) {}