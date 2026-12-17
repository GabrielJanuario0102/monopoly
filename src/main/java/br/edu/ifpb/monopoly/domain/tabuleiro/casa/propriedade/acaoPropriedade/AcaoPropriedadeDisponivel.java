package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.acaoPropriedade;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;

public class AcaoPropriedadeDisponivel
        extends AcaoPropriedade {

    @Override
    public void executar(Propriedade propriedade, Turno turno) {
        turno.oferecerPropriedade(propriedade);
    }
}