package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class EncerrarTurnoCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Encerrar turno";
    }

    @Override
    public void executar(Turno turno, DadosComando dadosComando) {
        turno.encerrar();
    }
}