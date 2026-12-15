package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class VenderMelhoriaCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Vender melhoria";
    }

    @Override
    public void executar(Turno turno, DadosComando dados) {
        turno.venderMelhoria(
                dados.terreno(),
                dados.melhoria()
        );
    }
}