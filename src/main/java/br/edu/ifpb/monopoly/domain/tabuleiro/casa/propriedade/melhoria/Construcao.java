package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria;

import java.math.BigDecimal;

public abstract class Construcao implements Melhoria {

    private final BigDecimal custo;
    private final BigDecimal adicionalAluguel;

    protected Construcao(
            BigDecimal custo,
            BigDecimal adicionalAluguel
    ) {
        if (custo == null || custo.signum() <= 0) {
            throw new IllegalArgumentException("Custo inválido.");
        }

        if (adicionalAluguel == null || adicionalAluguel.signum() < 0) {
            throw new IllegalArgumentException(
                    "Adicional de aluguel inválido."
            );
        }

        this.custo = custo;
        this.adicionalAluguel = adicionalAluguel;
    }

    @Override
    public BigDecimal getCusto() {
        return custo;
    }

    @Override
    public BigDecimal getAdicionalAluguel() {
        return adicionalAluguel;
    }
}