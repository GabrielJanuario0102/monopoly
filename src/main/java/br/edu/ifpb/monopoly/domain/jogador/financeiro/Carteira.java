package br.edu.ifpb.monopoly.domain.jogador.financeiro;

import br.edu.ifpb.monopoly.exceptions.SaldoInsuficienteException;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class Carteira {

    private BigDecimal saldo;

    public Carteira(BigDecimal saldoInicial) {
        validarValor(saldoInicial);
        this.saldo = saldoInicial;
    }

    public void creditar(BigDecimal valor) {
        validarValor(valor);
        saldo = saldo.add(valor);
    }

    public void debitar(BigDecimal valor) {
        validarValor(valor);

        if (!possuiSaldoSuficiente(valor)) {
            throw new SaldoInsuficienteException();
        }

        saldo = saldo.subtract(valor);
    }

    public boolean possuiSaldoSuficiente(BigDecimal valor) {
        validarValor(valor);
        return saldo.compareTo(valor) >= 0;
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("Valor inválido.");
        }
    }
}