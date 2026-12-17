package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public interface AcaoPropriedade {

    void executar(Propriedade propriedade, Turno turno);

    AcaoPropriedade DISPONIVEL =
            (propriedade, turno) -> turno.oferecerPropriedade(propriedade);

    AcaoPropriedade PROPRIA =
            (propriedade, turno) -> turno.aguardarEncerramento();

    AcaoPropriedade DE_OUTRO_JOGADOR =
            (propriedade, turno) -> turno.registrarAluguel(propriedade);
}
