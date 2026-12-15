package br.edu.ifpb.monopoly.domain.partida.turno.state;

import br.edu.ifpb.monopoly.domain.partida.turno.command.EncerrarTurnoCommand;

import java.util.List;

public class AguardandoEncerramento extends EstadoTurno {

    public AguardandoEncerramento() {
        super(List.of(
                new EncerrarTurnoCommand()
        ));
    }
}