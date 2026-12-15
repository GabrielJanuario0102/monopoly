package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria;

import java.math.BigDecimal;

public class ConstrucaoHotel extends Construcao {

    public ConstrucaoHotel(
            BigDecimal custo,
            BigDecimal adicionalAluguel
    ) {
        super(custo, adicionalAluguel);
    }
}