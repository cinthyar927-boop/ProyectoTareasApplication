package com.ejemplos.ProyectoTareasApplication;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.net.URL;

@SpringBootApplication
public class ProyectoTareasApplication extends Application {

    private ConfigurableApplicationContext springContext;

    public static void main(String[] args) {
        Application.launch(ProyectoTareasApplication.class, args);
    }

    @Override
    public void init() {
        springContext = new SpringApplicationBuilder(ProyectoTareasApplication.class).run();
    }

    @Override
    public void start(Stage stage) throws Exception {
        // Cambia "/InicioVista.fxml" por el nombre real de tu FXML de inicio en src/main/resources
        String rutaInicio = "/InicioVista.fxml";
        URL fxmlUrl = getClass().getResource(rutaInicio);

        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró el archivo FXML de inicio en: " + rutaInicio);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        loader.setControllerFactory(springContext::getBean);

        Parent root = loader.load();
        stage.setTitle("Inicio - Gestión de Tareas");
        stage.setScene(new Scene(root));
        stage.show();
    }

    @Override
    public void stop() {
        if (springContext != null) {
            springContext.close();
        }
    }
}