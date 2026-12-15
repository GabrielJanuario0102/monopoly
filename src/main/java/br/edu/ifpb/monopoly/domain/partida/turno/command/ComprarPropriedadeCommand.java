package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class ComprarPropriedadeCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Comprar propriedade";
    }

    @Override
    public void executar(Turno turno, DadosComando dadosComando) {
        turno.comprarPropriedade();
    }
}