package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class ConstruirHotelCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Construir hotel";
    }

    @Override
    public void executar(Turno turno, DadosComando dados) {
        turno.construirHotel(dados.terreno());
    }
}