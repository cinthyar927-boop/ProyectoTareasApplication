package com.ejemplos.ProyectoTareasApplication;

import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TareasControlador {

    @Autowired
    private TareasServicio tareasServicio;

    @FXML
    public ListView<Tarea> lstVwListaDeTareas;
    @FXML
    public TextField txtFldTitulo;
    @FXML
    public TextArea txtArDescripcion;
    @FXML
    public CheckBox chkBxRealizada;
    @FXML
    public Button btnNuevaTarea;
    @FXML
    public Button btnModificar;
    @FXML
    public Button btnEliminar;
    @FXML
    public Button btnGuardar;
    @FXML
    public Button btnSalir;

    private ObservableList<Tarea> observableList;

    @FXML
    public void initialize() {
        // 1. Inicializar la ObservableList y vincularla con el ListView
        observableList = FXCollections.observableArrayList();
        lstVwListaDeTareas.setItems(observableList);

        // 2. Cargar datos iniciales desde el servicio
        if (tareasServicio != null) {
            List<Tarea> tareasIniciales = tareasServicio.findAll();
            observableList.addAll(tareasIniciales);
        }

        // 3. Escuchador de cambios en la lista (agregar, eliminar y actualizar)
        observableList.addListener((ListChangeListener<Tarea>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (Tarea tareaAgregada : change.getAddedSubList()) {
                        if (tareasServicio != null) {
                            tareasServicio.save(tareaAgregada);
                        }
                        System.out.println("Tarea guardada automáticamente: " + tareaAgregada.getTitulo());
                    }
                } else if (change.wasRemoved()) {
                    for (Tarea tareaRemovida : change.getRemoved()) {
                        if (tareasServicio != null) {
                            tareasServicio.delete(tareaRemovida.getId());
                        }
                        lstVwListaDeTareas.getSelectionModel().clearSelection();
                    }
                } else if (change.wasUpdated()) {
                    System.out.println("--- Detección de Actualización de Tarea ---");
                    for (int i = change.getFrom(); i < change.getTo(); i++) {
                        Tarea tareaModificada = observableList.get(i);
                        if (tareasServicio != null) {
                            try {
                                tareasServicio.update(tareaModificada.getId(), tareaModificada);
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                        }
                        lstVwListaDeTareas.refresh();
                    }
                }
            }
        });

        // 4. Escuchador de cambios en la selección del ListView
        lstVwListaDeTareas.getSelectionModel().selectedItemProperty().addListener(
                (ObservableValue<? extends Tarea> _, Tarea _, Tarea newValue) -> {
                    if (newValue != null) {
                        txtFldTitulo.setText(newValue.getTitulo());
                        txtArDescripcion.setText(newValue.getDescripcion());
                        chkBxRealizada.setAllowIndeterminate(false);
                        chkBxRealizada.setIndeterminate(false);
                        chkBxRealizada.setSelected(newValue.getRealizada());

                        txtFldTitulo.setDisable(true);
                        txtArDescripcion.setDisable(true);
                        chkBxRealizada.setDisable(true);

                        btnNuevaTarea.setDisable(false);
                        btnModificar.setDisable(false);
                        btnEliminar.setDisable(false);
                        btnGuardar.setDisable(true);
                    } else {
                        txtFldTitulo.setText("");
                        txtArDescripcion.setText("");
                        chkBxRealizada.setAllowIndeterminate(true);
                        chkBxRealizada.setIndeterminate(true);

                        btnNuevaTarea.setDisable(false);
                        btnModificar.setDisable(true);
                        btnEliminar.setDisable(true);
                        btnGuardar.setDisable(true);
                    }
                }
        );
    }

    @FXML
    public void onActionNuevaTarea(ActionEvent actionEvent) {
        Tarea nuevaTarea = new Tarea("Nueva tarea", "Descripción de la nueva tarea", false);
        observableList.add(nuevaTarea);
        lstVwListaDeTareas.getSelectionModel().select(nuevaTarea);
        lstVwListaDeTareas.scrollTo(nuevaTarea);
        txtFldTitulo.setDisable(false);
        txtArDescripcion.setDisable(false);
        chkBxRealizada.setDisable(false);
        txtFldTitulo.requestFocus();
        btnNuevaTarea.setDisable(true);
        btnModificar.setDisable(true);
        btnEliminar.setDisable(true);
        btnGuardar.setDisable(false);
    }

    @FXML
    public void onActionModificar(ActionEvent actionEvent) {
        txtFldTitulo.setDisable(false);
        txtArDescripcion.setDisable(false);
        chkBxRealizada.setDisable(false);
        txtFldTitulo.requestFocus();
        btnNuevaTarea.setDisable(true);
        btnModificar.setDisable(true);
        btnGuardar.setDisable(false);
        btnEliminar.setDisable(true);
    }

    @FXML
    public void onActionEliminar(ActionEvent actionEvent) {
        Tarea tareaSeleccionada = lstVwListaDeTareas.getSelectionModel().getSelectedItem();
        if (tareaSeleccionada != null && confirmarAccion("Eliminar tarea " + tareaSeleccionada.getTitulo())) {
            observableList.remove(tareaSeleccionada);
        }
    }

    private boolean confirmarAccion(String pregunta) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Por favor confirme la acción");
        alert.setHeaderText("¿" + pregunta + "?");
        alert.setContentText("Elige tu respuesta.0");
        Optional<ButtonType> resp = alert.showAndWait();
        if (resp.isPresent() && resp.get() == ButtonType.OK)
            return true;
        return false;
    }

    @FXML
    public void onActionGuardar(ActionEvent actionEvent) {
        Tarea tareaSeleccionada = lstVwListaDeTareas.getSelectionModel().getSelectedItem();
        if (tareaSeleccionada == null) {
            return;
        }
        tareaSeleccionada.setTitulo(txtFldTitulo.getText());
        tareaSeleccionada.setDescripcion(txtArDescripcion.getText());
        tareaSeleccionada.setRealizada(chkBxRealizada.isSelected());

        int index = observableList.indexOf(tareaSeleccionada);
        if (index != -1) {
            observableList.set(index, tareaSeleccionada);
        }
        btnGuardar.setDisable(true);
        reseleccionar();
    }

    // --- FORZAR NOTIFICACIÓN A selectedItemProperty ---
    public void reseleccionar() {
        int selectedIndex = lstVwListaDeTareas.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            // 1. Forzar la deselección (Dispara el evento con newValue=null)
            lstVwListaDeTareas.getSelectionModel().clearSelection();
            // 2. Forzar la re-selección (Dispara el evento con newValue=Tarea Actualizada)
            lstVwListaDeTareas.getSelectionModel().select(selectedIndex);
            // 3. Redibujar el ListView (para mostrar los nuevos textos)
            lstVwListaDeTareas.refresh();
        } else {
            lstVwListaDeTareas.getSelectionModel().clearSelection();
        }
    }

    @FXML
    public void onActionSalir(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        WindowEvent closeEvent = new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST);
        stage.fireEvent(closeEvent);
    }
}