package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria;

import java.math.BigDecimal;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Terreno;

public class ConstrucaoCasa extends Construcao {

    public ConstrucaoCasa(
            BigDecimal custo,
            BigDecimal adicionalAluguel
    ) {
        super(custo, adicionalAluguel);
    }

    @Override
    public boolean removerDe(Terreno terreno) {
        return terreno.removerCasa(this);
    }
}