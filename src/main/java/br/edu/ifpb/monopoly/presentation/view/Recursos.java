package br.edu.ifpb.monopoly.presentation.view;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class Recursos {
    private static final Map<String, Image> IMAGENS = new HashMap<>();
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private Recursos() {}

    public static String moeda(BigDecimal valor) {
        return MOEDA.format(valor);
    }

    public static Image imagem(String caminho) {
        return IMAGENS.computeIfAbsent(caminho, chave -> {
            var url = Recursos.class.getResource(chave);
            if (url == null) throw new IllegalArgumentException("Imagem não encontrada: " + chave);
            return new Image(url.toExternalForm());
        });
    }

    public static ImageView icone(String caminho, double tamanho) {
        ImageView view = new ImageView(imagem(caminho));
        view.setFitWidth(tamanho);
        view.setFitHeight(tamanho);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }
}
