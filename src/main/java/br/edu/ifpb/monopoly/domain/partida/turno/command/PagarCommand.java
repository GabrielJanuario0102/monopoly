package br.edu.ifpb.monopoly.domain.partida.turno.command;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;

public class PagarCommand implements ComandoTurno {

    @Override
    public String getNome() {
        return "Efetuar pagamento";
    }

    @Override
    public void executar(Turno turno, DadosComando dadosComando) {
        turno.pagar();
    }
}