package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class RecusarCompraCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Recusar compra";
    }

    @Override
    public void executar(Turno turno, DadosComando dadosComando) {
        turno.recusarCompra();
    }
}