package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.acaoPropriedade;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;

public abstract class AcaoPropriedade {

    public abstract void executar(
            Propriedade propriedade,
            Turno turno
    );
}
