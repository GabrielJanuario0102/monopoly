package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria;

import java.math.BigDecimal;

public abstract class Construcao implements Melhoria{
    private final BigDecimal custo;
    private final BigDecimal adicionalAluguel;

    public Construcao(BigDecimal custo, BigDecimal adicionalAluguel) {
        this.custo = custo;
        this.adicionalAluguel = adicionalAluguel;
    }
}
