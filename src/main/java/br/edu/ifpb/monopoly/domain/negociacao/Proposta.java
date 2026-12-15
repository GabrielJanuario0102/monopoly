package br.edu.ifpb.monopoly.domain.negociacao;

import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

public record Proposta(
        BigDecimal dinheiroOferecido,
        BigDecimal dinheiroSolicitado,
        List<Propriedade> propriedadesOferecidas,
        List<Propriedade> propriedadesSolicitadas
) {

    public Proposta {
        validarValor(dinheiroOferecido);
        validarValor(dinheiroSolicitado);

        propriedadesOferecidas =
                List.copyOf(propriedadesOferecidas);

        propriedadesSolicitadas =
                List.copyOf(propriedadesSolicitadas);

        validarPropriedadesDuplicadas(propriedadesOferecidas);
        validarPropriedadesDuplicadas(propriedadesSolicitadas);

        for (Propriedade propriedade : propriedadesOferecidas) {
            if (propriedadesSolicitadas.contains(propriedade)) {
                throw new IllegalArgumentException(
                        "Uma propriedade não pode estar nos dois lados."
                );
            }
        }

        if (dinheiroOferecido.signum() == 0
                && dinheiroSolicitado.signum() == 0
                && propriedadesOferecidas.isEmpty()
                && propriedadesSolicitadas.isEmpty()) {

            throw new IllegalArgumentException(
                    "A proposta não pode estar vazia."
            );
        }
    }

    private static void validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException(
                    "Valor monetário inválido."
            );
        }
    }

    private static void validarPropriedadesDuplicadas(
            List<Propriedade> propriedades
    ) {
        if (new HashSet<>(propriedades).size()
                != propriedades.size()) {

            throw new IllegalArgumentException(
                    "Existem propriedades duplicadas."
            );
        }
    }
}