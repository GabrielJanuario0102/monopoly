package br.edu.ifpb.monopoly.domain.partida.turno.state;

import br.edu.ifpb.monopoly.domain.partida.turno.command.ComprarPropriedadeCommand;
import br.edu.ifpb.monopoly.domain.partida.turno.command.RecusarCompraCommand;

import java.util.List;

public class AguardandoAcao extends EstadoTurno {

    public AguardandoAcao() {
        super(List.of(
                new ComprarPropriedadeCommand(),
                new RecusarCompraCommand()
        ));
    }
}