package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class ConstruirCasaCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Construir casa";
    }

    @Override
    public void executar(Turno turno, DadosComando dados) {
        turno.construirCasa(dados.terreno());
    }
}