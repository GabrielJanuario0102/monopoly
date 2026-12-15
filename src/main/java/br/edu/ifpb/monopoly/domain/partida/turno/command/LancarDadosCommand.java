package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class LancarDadosCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Lançar dados";
    }

    @Override
    public void executar(Turno turno, DadosComando dados) {
        turno.lancarDados();
    }
}