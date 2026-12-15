package br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade;

import br.edu.ifpb.monopoly.domain.tabuleiro.casa.Casa;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.melhoria.Melhoria;

import java.util.List;

public class Terreno extends Casa {

    private final List<Melhoria> melhorias;

    public Terreno(String nome, List<Melhoria> melhorias) {
        super(nome);
        this.melhorias = melhorias;
    }
}
