package br.edu.ifpb.monopoly.domain.partida.turno.state;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.partida.turno.command.ComandoTurno;
import lombok.Getter;

import java.util.List;

@Getter
public abstract class EstadoTurno {

    private final List<ComandoTurno> comandos;

    protected EstadoTurno(List<ComandoTurno> comandos) {
        this.comandos = List.copyOf(comandos);
    }

    public void executarComando(Turno turno, ComandoTurno comando) {
        if (!comandos.contains(comando)) {
            throw new IllegalStateException(
                    "Comando indisponível no estado atual."
            );
        }

        comando.executar(turno);
    }
}