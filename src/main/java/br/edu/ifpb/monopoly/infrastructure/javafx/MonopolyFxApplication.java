package br.edu.ifpb.monopoly.infrastructure.javafx;

import br.edu.ifpb.monopoly.MonopolyApplication;
import br.edu.ifpb.monopoly.presentation.controller.PartidaController;
import javafx.application.Application;
import javafx.stage.Stage;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class MonopolyFxApplication extends Application {
    private ConfigurableApplicationContext context;

    @Override
    public void init() {
        context = new SpringApplicationBuilder(MonopolyApplication.class)
                .web(WebApplicationType.NONE)
                .headless(false)
                .run(getParameters().getRaw().toArray(String[]::new));
    }

    @Override
    public void start(Stage stage) {
        context.getBean(PartidaController.class).abrir(stage);
    }

    @Override
    public void stop() {
        if (context != null) context.close();
    }
}
