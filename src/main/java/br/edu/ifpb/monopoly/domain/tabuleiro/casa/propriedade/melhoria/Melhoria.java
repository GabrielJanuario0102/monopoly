package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria;

import java.math.BigDecimal;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Terreno;

public interface Melhoria {

    BigDecimal getCusto();

    BigDecimal getAdicionalAluguel();

    boolean removerDe(Terreno terreno);
}