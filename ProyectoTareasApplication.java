
package com.ejemplos.ProyectoTareasApplication;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Optional;

@SpringBootApplication
public class ProyectoTareasApplication extends Application {
	private ConfigurableApplicationContext applicationContext;

	// EL MÉTODO MAIN ES OBLIGATORIO AQUÍ PARA INICIAR JAVAFX
	public static void main(String[] args) {
		launch(args);
	}

	@Override
	public void init() throws Exception {
		String[] args = getParameters().getRaw().toArray(new String[0]);
		applicationContext = new SpringApplicationBuilder(ProyectoTareasApplication.class).headless(false).run(args);
	}

	@Override
	public void start(Stage stage) throws Exception {
		FXMLLoader loader = new FXMLLoader(getClass().getResource("/TareasVista.fxml"));
		// Controladores FXML obtenidos del contexto Spring
		loader.setControllerFactory(applicationContext::getBean);
		Parent root = loader.load();
		stage.setTitle("Tareas");
		stage.setScene(new Scene(root, 400, 600));
		stage.setOnCloseRequest(event -> {
			// Cancela el evento de cierre hasta confirmar
			mostrarDlgConfirmCierre(stage);
			event.consume();
		});
		stage.show();
	}

	@Override
	public void stop() throws Exception {
		applicationContext.close();
		Platform.exit();
	}

	private void mostrarDlgConfirmCierre(Stage stage) {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Confirmar cierre");
		alert.setHeaderText("¿Cerrar la aplicación de Tareas?");
		alert.setContentText("Elige tu respuesta.");

		Optional<ButtonType> resp = alert.showAndWait();
		if (resp.isPresent() && resp.get() == ButtonType.OK) {
			stage.close();
		}
	}
}