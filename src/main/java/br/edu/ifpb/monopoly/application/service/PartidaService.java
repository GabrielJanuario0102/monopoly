package br.edu.ifpb.monopoly.application.service;

import br.edu.ifpb.monopoly.domain.jogador.Personagem;
import br.edu.ifpb.monopoly.domain.partida.ConfiguracaoPartida;
import br.edu.ifpb.monopoly.domain.partida.Partida;
import br.edu.ifpb.monopoly.domain.partida.turno.command.ComandoTurno;
import br.edu.ifpb.monopoly.domain.partida.turno.command.DadosComando;
import br.edu.ifpb.monopoly.domain.tabuleiro.factory.TabuleiroPadraoFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PartidaService {
    private Partida partida;

    public record Participante(String nome, Personagem personagem) {}

    public Partida iniciar(List<Participante> participantes) {
        Partida nova = new Partida(new TabuleiroPadraoFactory(),
                new ConfiguracaoPartida(BigDecimal.valueOf(1500), 2, 6));
        for (Participante participante : participantes) {
            nova.adicionarJogador(participante.nome(), participante.personagem());
        }
        nova.iniciar();
        partida = nova;
        return partida;
    }

    public Partida getPartida() {
        if (partida == null) throw new IllegalStateException("Nenhuma partida iniciada.");
        return partida;
    }

    public void executar(ComandoTurno comando, DadosComando dados) {
        getPartida().executarComando(comando, dados);
    }
}
