package br.edu.ifpb.monopoly;

import br.edu.ifpb.monopoly.infrastructure.javafx.MonopolyFxApplication;
import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MonopolyApplication {
    public static void main(String[] args) {
        Application.launch(MonopolyFxApplication.class, args);
    }
}
