package br.edu.ifpb.monopoly.domain.partida;

import br.edu.ifpb.monopoly.domain.financeiro.Banco;
import br.edu.ifpb.monopoly.domain.jogador.Jogador;
import br.edu.ifpb.monopoly.domain.jogador.Personagem;
import br.edu.ifpb.monopoly.domain.negociacao.Negociacao;
import br.edu.ifpb.monopoly.domain.partida.turno.Turno;
import br.edu.ifpb.monopoly.domain.partida.turno.command.ComandoTurno;
import br.edu.ifpb.monopoly.domain.partida.turno.command.DadosComando;
import br.edu.ifpb.monopoly.domain.tabuleiro.Tabuleiro;
import br.edu.ifpb.monopoly.domain.tabuleiro.factory.TabuleiroFactory;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.Propriedade;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Getter
public class Partida {

    private final Tabuleiro tabuleiro;
    private final List<Jogador> jogadores;
    private final Banco banco;
    private final ConfiguracaoPartida configuracao;

    private Turno turnoAtual;
    private StatusPartida status;

    private int indiceJogadorAtual;

    private ResultadoPartida resultado;

    public Partida(
            TabuleiroFactory factory,
            ConfiguracaoPartida configuracao
    ) {
        Objects.requireNonNull(factory);

        this.configuracao = Objects.requireNonNull(configuracao);
        this.tabuleiro = Objects.requireNonNull(factory.criarTabuleiro());
        this.jogadores = new ArrayList<>();
        this.banco = new Banco();

        this.status = StatusPartida.AGUARDANDO;
        this.indiceJogadorAtual = 0;
    }

    // Gerenciamento de jogadores

    public Jogador adicionarJogador(
            String nome,
            Personagem personagem
    ) {
        validarStatus(StatusPartida.AGUARDANDO);

        Objects.requireNonNull(personagem);

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome inválido.");
        }

        if (jogadores.size() >= configuracao.maximoJogadores()) {
            throw new IllegalStateException(
                    "Limite de jogadores atingido."
            );
        }

        validarNomeDisponivel(nome);
        validarPersonagemDisponivel(personagem);

        Jogador jogador = new Jogador(
                nome,
                personagem,
                configuracao.saldoInicial()
        );

        jogadores.add(jogador);

        return jogador;
    }

    public void removerJogador(Jogador jogador) {
        validarStatus(StatusPartida.AGUARDANDO);

        if (!jogadores.remove(jogador)) {
            throw new IllegalArgumentException(
                    "Jogador não encontrado."
            );
        }
    }

    private void validarNomeDisponivel(String nome) {
        boolean existe = jogadores.stream()
                .anyMatch(jogador ->
                        jogador.getNome().equalsIgnoreCase(nome)
                );

        if (existe) {
            throw new IllegalArgumentException(
                    "Nome já utilizado."
            );
        }
    }

    private void validarPersonagemDisponivel(Personagem personagem) {
        boolean existe = jogadores.stream()
                .anyMatch(jogador ->
                        jogador.getPersonagem().nome()
                                .equalsIgnoreCase(personagem.nome())
                );

        if (existe) {
            throw new IllegalArgumentException(
                    "Personagem já utilizado."
            );
        }
    }

    // Inicialização

    public void iniciar() {
        validarStatus(StatusPartida.AGUARDANDO);

        if (jogadores.size() < configuracao.minimoJogadores()) {
            throw new IllegalStateException(
                    "Quantidade insuficiente de jogadores."
            );
        }

        Collections.shuffle(jogadores);

        this.indiceJogadorAtual = 0;
        this.status = StatusPartida.EM_ANDAMENTO;

        criarTurnoAtual();
    }

    private void criarTurnoAtual() {
        Jogador jogador = jogadores.get(indiceJogadorAtual);

        this.turnoAtual = new Turno(
                jogador,
                tabuleiro,
                banco
        );
    }

    // Execução dos comandos

    public List<ComandoTurno> getComandosDisponiveis() {
        if (status != StatusPartida.EM_ANDAMENTO) {
            return List.of();
        }

        return turnoAtual.getComandosDisponiveis();
    }

    public void executarComando(ComandoTurno comando) {
        executarComando(comando, DadosComando.vazio());
    }

    public void executarComando(
            ComandoTurno comando,
            DadosComando dados
    ) {
        validarStatus(StatusPartida.EM_ANDAMENTO);

        Objects.requireNonNull(comando);
        Objects.requireNonNull(dados);

        validarDadosComando(dados);

        turnoAtual.executarComando(comando, dados);

        if (turnoAtual.isEncerrado()) {
            finalizarTurno();
        }
    }

    private void validarDadosComando(DadosComando dados) {

        if (dados.propriedade() != null) {
            validarPropriedade(dados.propriedade());
        }

        if (dados.terreno() != null) {
            validarPropriedade(dados.terreno());
        }

        if (dados.negociacao() != null) {
            validarNegociacao(dados.negociacao());
        }
    }

    private void validarPropriedade(Propriedade propriedade) {
        if (!tabuleiro.getPropriedades().contains(propriedade)) {
            throw new IllegalArgumentException(
                    "Propriedade externa à partida."
            );
        }
    }

    private void validarNegociacao(Negociacao negociacao) {
        validarParticipante(negociacao.getProponente());
        validarParticipante(negociacao.getDestinatario());

        negociacao.getProposta()
                .propriedadesOferecidas()
                .forEach(this::validarPropriedade);

        negociacao.getProposta()
                .propriedadesSolicitadas()
                .forEach(this::validarPropriedade);
    }

    private void validarParticipante(Jogador jogador) {
        if (!jogadores.contains(jogador)) {
            throw new IllegalArgumentException(
                    "Jogador externo à partida."
            );
        }
    }

    // Controle dos turnos

    private void finalizarTurno() {
        if (verificarFimPartida()) {
            encerrarPartida();
            return;
        }

        avancarJogador();
        criarTurnoAtual();
    }

    private void avancarJogador() {
        do {
            indiceJogadorAtual =
                    (indiceJogadorAtual + 1) % jogadores.size();

        } while (jogadores.get(indiceJogadorAtual).estaFalido());
    }

    public List<Jogador> getJogadoresAtivos() {
        return jogadores.stream()
                .filter(jogador -> !jogador.estaFalido())
                .toList();
    }

    private boolean verificarFimPartida() {
        return getJogadoresAtivos().size() == 1;
    }

    // Resultado da partida

    public BigDecimal calcularPatrimonio(Jogador jogador) {
        validarParticipante(jogador);

        BigDecimal valorPropriedades = tabuleiro
                .getPropriedadesDe(jogador)
                .stream()
                .map(Propriedade::calcularValorPatrimonial)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return jogador.getSaldo().add(valorPropriedades);
    }

    private ResultadoJogador gerarResultadoJogador(
            Jogador jogador
    ) {
        return new ResultadoJogador(
                jogador.getNome(),
                jogador.getPersonagem(),
                jogador.getSaldo(),
                calcularPatrimonio(jogador),
                tabuleiro.getPropriedadesDe(jogador).size(),
                jogador.getStatus()
        );
    }

    private void encerrarPartida() {

        Jogador vencedor = getJogadoresAtivos().getFirst();

        List<ResultadoJogador> resultados = jogadores.stream()
                .map(this::gerarResultadoJogador)
                .sorted(
                        Comparator.comparing(
                                ResultadoJogador::patrimonio
                        ).reversed()
                )
                .toList();

        this.resultado = new ResultadoPartida(
                gerarResultadoJogador(vencedor),
                resultados
        );

        this.status = StatusPartida.ENCERRADA;
        this.turnoAtual = null;
    }

    // Validações

    private void validarStatus(StatusPartida esperado) {
        if (status != esperado) {
            throw new IllegalStateException(
                    "Operação incompatível com o status da partida."
            );
        }
    }

    public boolean estaEncerrada() {
        return status == StatusPartida.ENCERRADA;
    }
}