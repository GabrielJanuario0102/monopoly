package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

import java.util.Objects;

public class VenderPropriedadeCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Vender propriedade";
    }

    @Override
    public void executar(Turno turno, DadosComando dados) {
        turno.venderPropriedade(
                Objects.requireNonNull(dados.propriedade())
        );
    }
}