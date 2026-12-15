package br.edu.ifpb.monopoly.domain.partida.turno.state;

import br.edu.ifpb.monopoly.domain.partida.turno.command.LancarDadosCommand;

import java.util.List;

public class AguardandoDados extends EstadoTurno {

    public AguardandoDados() {
        super(List.of(
                new LancarDadosCommand()
        ));
    }
}