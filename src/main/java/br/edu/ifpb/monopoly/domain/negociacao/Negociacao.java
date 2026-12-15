package br.edu.ifpb.monopoly.domain.negociacao;

import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Negociacao {
    private final Jogador proponente;
    private final Jogador destinatario;
    private final Proposta proposta;

    private StatusNegociacao status;

    public Negociacao(Jogador proponente, Jogador destinatario, Proposta proposta) {
        this.proponente = proponente;
        this.destinatario = destinatario;
        this.proposta = proposta;
    }
}
