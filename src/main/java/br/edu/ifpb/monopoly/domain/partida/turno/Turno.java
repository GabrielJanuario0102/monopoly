package br.edu.ifpb.monopoly.domain.partida.turno;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.partida.turno.command.ComandoTurno;
import br.edu.ifpb.monopoly.domain.partida.turno.dado.Dado;
import br.edu.ifpb.monopoly.domain.partida.turno.dado.ResultadoDados;
import br.edu.ifpb.monopoly.domain.partida.turno.state.AguardandoDados;
import br.edu.ifpb.monopoly.domain.partida.turno.state.EstadoTurno;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
public class Turno {
    private final Jogador jogador;
    private final Dado primeiroDado;
    private final Dado segundoDado;

    private EstadoTurno estado = new AguardandoDados();
    private ResultadoDados resultadoDados;

    public Turno(Jogador jogador, Dado primeiroDado, Dado segundoDado) {
        this.jogador = jogador;
        this.primeiroDado = primeiroDado;
        this.segundoDado = segundoDado;
    }

    public List<ComandoTurno> getComandosDisponiveis() {
        return estado.getComandos();
    }

    public void executarComando(ComandoTurno comando) {
        estado.executarComando(this, comando);
    }

    public void aguardarEncerramento() {
    }

    public void registrarImposto(BigDecimal valorImposto) {
    }
}
