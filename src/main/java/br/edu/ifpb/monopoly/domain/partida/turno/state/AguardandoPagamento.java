package br.edu.ifpb.monopoly.domain.partida.turno.state;

import br.edu.ifpb.monopoly.domain.partida.turno.command.*;

import java.util.List;

public class AguardandoPagamento extends EstadoTurno {

    public AguardandoPagamento() {
        super(List.of(
                new PagarCommand(),
                new VenderMelhoriaCommand(),
                new VenderPropriedadeCommand(),
                new NegociarCommand(),
                new DeclararFalenciaCommand()
        ));
    }
}