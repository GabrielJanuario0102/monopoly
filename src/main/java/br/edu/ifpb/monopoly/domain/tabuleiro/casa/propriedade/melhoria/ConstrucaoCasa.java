package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria;

import java.math.BigDecimal;

public class ConstrucaoCasa extends Construcao {

    public ConstrucaoCasa(
            BigDecimal custo,
            BigDecimal adicionalAluguel
    ) {
        super(custo, adicionalAluguel);
    }
}