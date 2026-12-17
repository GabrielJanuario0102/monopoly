package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.acaoPropriedade;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;

public class AcaoPropriedadeIndisponivel
        extends AcaoPropriedade {

    @Override
    public void executar(Propriedade propriedade, Turno turno) {

        if (propriedade.pertenceA(turno.getJogador())) {
            turno.aguardarEncerramento();
        } else {
            turno.registrarAluguel(propriedade);
        }
    }
}