package br.edu.ifpb.monopoly.domain.tabuleiro.factory;

import br.edu.ifpb.monopoly.domain.tabuleiro.Tabuleiro;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.*;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.propriedade.*;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.*;
import br.edu.ifpb.monopoly.domain.tabuleiro.casa.sortereves.carta.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TabuleiroPadraoFactory implements TabuleiroFactory {

    @Override
    public Tabuleiro criarTabuleiro() {

        List<Propriedade> propriedades = new ArrayList<>();

        Baralho baralho = criarBaralho();

        List<Casa> casas = List.of(

                // 0 - 9
                new CasaInicial("Início", valor(200)),
                terreno(propriedades, "Rua das Flores", 60, 10),
                new CasaSorteReves("Sorte ou Revés", baralho),
                terreno(propriedades, "Rua das Palmeiras", 60, 15),
                new CasaImposto("Imposto de Renda", valor(200)),
                propriedade(propriedades, "Estação Central", 200, 25),
                terreno(propriedades, "Rua dos Ipês", 100, 20),
                new CasaSorteReves("Sorte ou Revés", baralho),
                terreno(propriedades, "Rua dos Jardins", 100, 20),
                terreno(propriedades, "Avenida Verde", 120, 25),

                // 10 - 19
                new CasaDescanso("Visita à prisão"),
                terreno(propriedades, "Rua do Comércio", 140, 30),
                propriedade(propriedades, "Companhia Elétrica", 150, 30),
                terreno(propriedades, "Rua do Mercado", 140, 30),
                terreno(propriedades, "Avenida Central", 160, 35),
                propriedade(propriedades, "Estação Norte", 200, 25),
                terreno(propriedades, "Rua do Sol", 180, 40),
                new CasaSorteReves("Sorte ou Revés", baralho),
                terreno(propriedades, "Rua da Lua", 180, 40),
                terreno(propriedades, "Avenida das Estrelas", 200, 45),

                // 20 - 29
                new CasaDescanso("Estacionamento Livre"),
                terreno(propriedades, "Rua das Artes", 220, 50),
                new CasaSorteReves("Sorte ou Revés", baralho),
                terreno(propriedades, "Rua dos Museus", 220, 50),
                terreno(propriedades, "Avenida Cultural", 240, 55),
                propriedade(propriedades, "Estação Sul", 200, 25),
                terreno(propriedades, "Rua da Praia", 260, 60),
                terreno(propriedades, "Rua do Porto", 260, 60),
                propriedade(propriedades, "Companhia de Água", 150, 30),
                terreno(propriedades, "Avenida Atlântica", 280, 65),

                // 30 - 39
                new CasaPrisao("Vá para a prisão", 1),
                terreno(propriedades, "Rua Imperial", 300, 70),
                terreno(propriedades, "Rua Real", 300, 70),
                new CasaSorteReves("Sorte ou Revés", baralho),
                terreno(propriedades, "Avenida Nobre", 320, 75),
                propriedade(propriedades, "Estação Oeste", 200, 25),
                new CasaSorteReves("Sorte ou Revés", baralho),
                terreno(propriedades, "Avenida Diamante", 350, 85),
                new CasaImposto("Imposto de Luxo", valor(100)),
                terreno(propriedades, "Avenida Imperial", 400, 100)
        );

        return new Tabuleiro(casas, propriedades);
    }

    private Baralho criarBaralho() {
        return new Baralho(List.of(

                new CartaRecompensa(
                        "Você recebeu uma herança.",
                        valor(200)
                ),

                new CartaRecompensa(
                        "Você ganhou um prêmio.",
                        valor(100)
                ),

                new CartaRecompensa(
                        "Você recebeu dividendos.",
                        valor(150)
                ),

                new CartaRecompensa(
                        "Você recebeu uma restituição.",
                        valor(50)
                ),

                new CartaPenalidade(
                        "Pague despesas médicas.",
                        valor(100)
                ),

                new CartaPenalidade(
                        "Pague uma multa.",
                        valor(50)
                ),

                new CartaPenalidade(
                        "Pague despesas administrativas.",
                        valor(75)
                ),

                new CartaPenalidade(
                        "Pague despesas de manutenção.",
                        valor(150)
                )
        ));
    }

    private Terreno terreno(
            List<Propriedade> propriedades,
            String nome,
            int preco,
            int aluguel
    ) {
        Terreno terreno = new Terreno(
                nome,
                valor(preco),
                valor(aluguel)
        );

        propriedades.add(terreno);

        return terreno;
    }

    private Propriedade propriedade(
            List<Propriedade> propriedades,
            String nome,
            int preco,
            int aluguel
    ) {
        Propriedade propriedade = new Propriedade(
                nome,
                valor(preco),
                valor(aluguel)
        );

        propriedades.add(propriedade);

        return propriedade;
    }

    private BigDecimal valor(int valor) {
        return BigDecimal.valueOf(valor);
    }
}