package br.edu.ifpb.monopoly.domain.jogador;

public record Personagem(
        String nome,
        String caminhoImagem
) {

    public Personagem {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome inválido.");
        }

        if (caminhoImagem == null || caminhoImagem.isBlank()) {
            throw new IllegalArgumentException("Caminho inválido.");
        }
    }
}