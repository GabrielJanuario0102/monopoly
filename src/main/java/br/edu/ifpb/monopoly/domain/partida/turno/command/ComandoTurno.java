package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public interface ComandoTurno {

    String getNome();

    void executar(Turno turno, DadosComando dados);
}