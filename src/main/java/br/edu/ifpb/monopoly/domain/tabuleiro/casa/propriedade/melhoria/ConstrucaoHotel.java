package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria;

import java.math.BigDecimal;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Terreno;

public class ConstrucaoHotel extends Construcao {

    public ConstrucaoHotel(
            BigDecimal custo,
            BigDecimal adicionalAluguel
    ) {
        super(custo, adicionalAluguel);
    }

    @Override
    public boolean removerDe(Terreno terreno) {
        return terreno.removerHotel(this);
    }
}