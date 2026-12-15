package br.edu.ifpb.monopoly.domain.tabuleiro.casa;

import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class CasaInicial extends Casa {

    private final BigDecimal recompensa;

    public CasaInicial(String nome, BigDecimal recompensa) {
        super(nome);

        if (recompensa == null || recompensa.signum() <= 0) {
            throw new IllegalArgumentException("Recompensa inválida.");
        }

        this.recompensa = recompensa;
    }

    @Override
    public void executarAcao(Turno turno) {
        turno.aguardarEncerramento();
    }

    @Override
    public BigDecimal recompensaPorVolta() {
        return recompensa;
    }
}