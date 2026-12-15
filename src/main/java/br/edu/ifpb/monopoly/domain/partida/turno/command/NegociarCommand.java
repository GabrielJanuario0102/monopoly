package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

import java.util.Objects;

public class NegociarCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Negociar";
    }

    @Override
    public void executar(Turno turno, DadosComando dados) {
        turno.negociar(
                Objects.requireNonNull(dados.negociacao())
        );
    }
}