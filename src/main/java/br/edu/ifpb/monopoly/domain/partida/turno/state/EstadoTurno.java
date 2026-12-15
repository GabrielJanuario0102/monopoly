package br.edu.ifpb.monopoly.domain.partida.turno.state;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.partida.turno.command.ComandoTurno;
import br.edu.ifpb.monopoly.domain.partida.turno.command.DadosComando;

import java.util.List;
import java.util.Objects;

public abstract class EstadoTurno {

    private final List<ComandoTurno> comandos;

    protected EstadoTurno(List<ComandoTurno> comandos) {
        this.comandos = List.copyOf(comandos);
    }

    public final List<ComandoTurno> getComandos() {
        return comandos;
    }

    public final void executarComando(
            Turno turno,
            ComandoTurno comando,
            DadosComando dados
    ) {
        Objects.requireNonNull(turno);
        Objects.requireNonNull(comando);
        Objects.requireNonNull(dados);

        for (ComandoTurno permitido : comandos) {
            if (permitido == comando) {
                permitido.executar(turno, dados);
                return;
            }
        }

        throw new IllegalStateException(
                "Comando indisponível no estado atual."
        );
    }
}