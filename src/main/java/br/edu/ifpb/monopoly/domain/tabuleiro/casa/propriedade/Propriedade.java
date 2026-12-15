package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.Casa;

import java.math.BigDecimal;

public class Propriedade extends Casa {

    private final BigDecimal precoCompra;
    private final BigDecimal aluguelBase;
    private Jogador proprietario;

    public Propriedade(String nome, Jogador proprietario, BigDecimal aluguelBase, BigDecimal precoCompra) {
        super(nome);
        this.proprietario = proprietario;
        this.aluguelBase = aluguelBase;
        this.precoCompra = precoCompra;
    }

    public boolean isDisponivel() {
        return proprietario == null;
    }
}
