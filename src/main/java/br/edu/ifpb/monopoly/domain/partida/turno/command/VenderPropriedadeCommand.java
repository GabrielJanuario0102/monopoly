package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class VenderPropriedadeCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Vender propriedade";
    }

    @Override
    public void executar(Turno turno) {
        turno.venderPropriedade();
    }
}