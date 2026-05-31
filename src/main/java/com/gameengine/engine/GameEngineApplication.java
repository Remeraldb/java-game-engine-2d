package com.gameengine.engine;

import com.gameengine.engine.ui.EngineWindow;
import javafx.application.Application;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Entry point. Boots Spring first (to initialize DB, JPA, services),
 * then hands the ApplicationContext to JavaFX before launching the window.
 */
@SpringBootApplication
public class GameEngineApplication {

    public static void main(String[] args) {
        // Start Spring Boot (initializes DB migrations, seeds data, etc.)
        ConfigurableApplicationContext springContext =
                SpringApplication.run(GameEngineApplication.class, args);

        // Pass Spring context to JavaFX application before launch
        EngineWindow.setSpringContext(springContext);

        // Launch the JavaFX window
        Application.launch(EngineWindow.class, args);
    }
}
