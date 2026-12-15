package br.edu.ifpb.monopoly.domain.partida.turno.state;

import br.edu.ifpb.monopoly.domain.partida.turno.command.*;

import java.util.List;

public class AguardandoEncerramento extends EstadoTurno {

    public AguardandoEncerramento() {
        super(List.of(
                new ConstruirCasaCommand(),
                new ConstruirHotelCommand(),
                new VenderMelhoriaCommand(),
                new VenderPropriedadeCommand(),
                new NegociarCommand(),
                new EncerrarTurnoCommand()
        ));
    }
}