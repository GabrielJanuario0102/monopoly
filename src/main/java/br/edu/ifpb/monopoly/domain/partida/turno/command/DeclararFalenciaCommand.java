package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class DeclararFalenciaCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Declarar falência";
    }

    @Override
    public void executar(Turno turno, DadosComando dados) {
        turno.declararFalencia();
    }
}