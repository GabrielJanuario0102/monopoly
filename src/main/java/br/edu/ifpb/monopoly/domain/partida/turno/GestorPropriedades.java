package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.tabuleiro.Tabuleiro;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Terreno;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria.Melhoria;

import java.util.Objects;

public class GestorPropriedades {

    public void comprar(Propriedade propriedade, Jogador jogador) {
        Objects.requireNonNull(propriedade);
        Objects.requireNonNull(jogador);
        propriedade.comprar(jogador);
    }

    public void vender(
            Propriedade propriedade,
            Jogador jogador,
            Tabuleiro tabuleiro
    ) {
        Objects.requireNonNull(propriedade);
        Objects.requireNonNull(jogador);
        Objects.requireNonNull(tabuleiro);

        if (!propriedade.pertenceA(jogador)) {
            throw new IllegalStateException(
                    "A propriedade não pertence ao jogador."
            );
        }

        if (!tabuleiro.getCasas().contains(propriedade)) {
            throw new IllegalArgumentException(
                    "A propriedade não pertence ao tabuleiro."
            );
        }

        propriedade.vender(jogador);
    }

    public void construirCasa(
            Terreno terreno,
            Jogador jogador,
            Tabuleiro tabuleiro
    ) {
        validarTerreno(terreno, jogador, tabuleiro);
        terreno.construirCasa(jogador);
    }

    public void construirHotel(
            Terreno terreno,
            Jogador jogador,
            Tabuleiro tabuleiro
    ) {
        validarTerreno(terreno, jogador, tabuleiro);
        terreno.construirHotel(jogador);
    }

    public void venderMelhoria(
            Terreno terreno,
            Melhoria melhoria,
            Jogador jogador,
            Tabuleiro tabuleiro
    ) {
        validarTerreno(terreno, jogador, tabuleiro);
        terreno.removerMelhoria(jogador, melhoria);
    }

    private void validarTerreno(
            Terreno terreno,
            Jogador jogador,
            Tabuleiro tabuleiro
    ) {
        Objects.requireNonNull(terreno);
        Objects.requireNonNull(jogador);
        Objects.requireNonNull(tabuleiro);

        if (!tabuleiro.getPropriedades().contains(terreno)) {
            throw new IllegalArgumentException(
                    "O terreno não pertence ao tabuleiro."
            );
        }

        if (!terreno.pertenceA(jogador)) {
            throw new IllegalStateException(
                    "O jogador não é proprietário do terreno."
            );
        }
    }
}
