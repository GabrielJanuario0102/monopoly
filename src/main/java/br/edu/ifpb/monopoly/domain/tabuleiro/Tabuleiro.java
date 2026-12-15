package br.edu.ifpb.monopoly.domain.tabuleiro;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.Casa;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;

import java.math.BigDecimal;
import java.util.List;

public class Tabuleiro {

    private final List<Casa> casas;
    private final List<Propriedade> propriedades;

    public Tabuleiro(
            List<Casa> casas,
            List<Propriedade> propriedades
    ) {
        if (casas == null || casas.isEmpty()) {
            throw new IllegalArgumentException(
                    "O tabuleiro deve possuir casas."
            );
        }

        this.casas = List.copyOf(casas);
        this.propriedades = List.copyOf(propriedades);

        if (!this.casas.containsAll(this.propriedades)) {
            throw new IllegalArgumentException(
                    "Existem propriedades externas ao tabuleiro."
            );
        }

        if (this.propriedades.stream().distinct().count()
                != this.propriedades.size()) {
            throw new IllegalArgumentException(
                    "Existem propriedades duplicadas."
            );
        }

        if (getRecompensaVolta().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Casa inicial inválida."
            );
        }
    }

    public Casa getCasa(int posicao) {
        return casas.get(posicao);
    }

    public List<Casa> getCasas() {
        return casas;
    }

    public List<Propriedade> getPropriedades() {
        return propriedades;
    }

    public List<Propriedade> getPropriedadesDe(Jogador jogador) {
        return propriedades.stream()
                .filter(propriedade -> propriedade.pertenceA(jogador))
                .toList();
    }

    public int getQuantidadeCasas() {
        return casas.size();
    }

    public BigDecimal getRecompensaVolta() {
        return casas.getFirst().recompensaPorVolta();
    }

    public int calcularNovaPosicao(int posicaoAtual, int passos) {
        return Math.floorMod(
                posicaoAtual + passos,
                casas.size()
        );
    }

    public boolean completouVolta(int posicaoAtual, int passos) {
        return posicaoAtual + passos >= casas.size();
    }
}