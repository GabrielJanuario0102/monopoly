package br.edu.ifpb.monopoly.domain.jogador;

import br.edu.ifpb.monopoly.domain.jogador.financeiro.Carteira;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Jogador {
    private final String nome;
    private final Personagem personagem;
    private final Carteira carteira;

    private int posicao;
    private int turnosPenalidade;
    private StatusJogador status;

    public Jogador(String nome, Personagem personagem, Carteira carteira) {
        this.nome = nome;
        this.personagem = personagem;
        this.carteira = carteira;
    }
}
