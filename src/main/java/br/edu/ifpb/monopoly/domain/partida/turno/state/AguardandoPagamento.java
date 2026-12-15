package br.edu.ifpb.monopoly.domain.partida.turno.state;

import br.edu.ifpb.monopoly.domain.partida.turno.command.PagarCommand;
import br.edu.ifpb.monopoly.domain.partida.turno.command.VenderPropriedadeCommand;
import br.edu.ifpb.monopoly.domain.partida.turno.command.NegociarCommand;

import java.util.List;

public class AguardandoPagamento extends EstadoTurno {

    public AguardandoPagamento() {
        super(List.of(
                new PagarCommand(),
                new VenderPropriedadeCommand(),
                new NegociarCommand()
        ));
    }
}