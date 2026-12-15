package br.edu.ifpb.monopoly.domain.negociacao;

import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;

import java.math.BigDecimal;
import java.util.List;

public record Proposta(
        BigDecimal dinheiroOferecido,
        BigDecimal dinheiroSolicitado,
        List<Propriedade> propriedadesOferecidas,
        List<Propriedade> propriedadesSolicitadas
) {}