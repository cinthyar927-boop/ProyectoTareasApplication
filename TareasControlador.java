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
    @FXML
    public TextField txtBuscarTitulo;
    @FXML
    public Button btnBuscar;
    @FXML
    public Button btnMostrarTodas;
    @FXML
    public Button btnTodas;
    @FXML
    public Button btnPendientes;
    @FXML
    public Button btnRealizadas;
    @FXML
    public Label lblFiltroEstado;

    @FXML
    public Button btnEliminarRealizadas;

    private ObservableList<Tarea> observableList;
    private boolean sincronizandoLista = false;

    @FXML
    public void initialize() {
        observableList = FXCollections.observableArrayList();
        lstVwListaDeTareas.setItems(observableList);

        cargarTodasLasTareas();

        observableList.addListener((ListChangeListener<Tarea>) change -> {
            if (sincronizandoLista) {
                return;
            }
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
                        if (tareasServicio != null && tareaRemovida.getId() != null) {
                            tareasServicio.delete(tareaRemovida.getId());
                        }
                        lstVwListaDeTareas.getSelectionModel().clearSelection();
                    }
                } else if (change.wasUpdated()) {
                    System.out.println("--- Detección de Actualización de Tarea ---");
                    for (int i = change.getFrom(); i < change.getTo(); i++) {
                        Tarea tareaModificada = observableList.get(i);
                        if (tareasServicio != null) {
                            tareasServicio.update(tareaModificada.getId(), tareaModificada);
                        }
                        lstVwListaDeTareas.refresh();
                    }
                }
            }
        });

        lstVwListaDeTareas.getSelectionModel().selectedItemProperty().addListener(
                (ObservableValue<? extends Tarea> _, Tarea _, Tarea newValue) -> {
                    if (newValue != null) {
                        txtFldTitulo.setText(newValue.getTitulo());
                        txtArDescripcion.setText(newValue.getDescripcion());
                        chkBxRealizada.setAllowIndeterminate(false);
                        chkBxRealizada.setIndeterminate(false);
                        chkBxRealizada.setSelected(Boolean.TRUE.equals(newValue.getRealizada()));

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
    public void onActionBuscar(ActionEvent actionEvent) {
        if (tareasServicio == null) {
            return;
        }
        String texto = txtBuscarTitulo != null && txtBuscarTitulo.getText() != null
                ? txtBuscarTitulo.getText().trim()
                : "";

        if (texto.isEmpty()) {
            cargarTodasLasTareas();
            actualizarLabelFiltro("Mostrando: Todas");
            return;
        }

        List<Tarea> resultados = tareasServicio.findByTituloContainingIgnoreCase(texto);
        if (resultados.isEmpty()) {
            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sin resultados",
                    "No se encontraron tareas con el texto: \"" + texto + "\"."
            );
        } else {
            reemplazarItemsLista(resultados);
            actualizarLabelFiltro("Mostrando: Búsqueda \"" + texto + "\" (" + resultados.size() + ")");
        }
    }

    @FXML
    public void onActionMostrarTodas(ActionEvent actionEvent) {
        if (txtBuscarTitulo != null) {
            txtBuscarTitulo.clear();
        }
        cargarTodasLasTareas();
        actualizarLabelFiltro("Mostrando: Todas");
    }

    @FXML
    public void onActionTodas(ActionEvent actionEvent) {
        cargarTodasLasTareas();
        actualizarLabelFiltro("Mostrando: Todas");
    }

    @FXML
    public void onActionPendientes(ActionEvent actionEvent) {
        if (tareasServicio == null) {
            return;
        }
        List<Tarea> pendientes = tareasServicio.findByRealizada(false);
        reemplazarItemsLista(pendientes);
        actualizarLabelFiltro("Mostrando: Pendientes (" + pendientes.size() + ")");
    }

    @FXML
    public void onActionRealizadas(ActionEvent actionEvent) {
        if (tareasServicio == null) {
            return;
        }
        List<Tarea> realizadas = tareasServicio.findByRealizada(true);
        reemplazarItemsLista(realizadas);
        actualizarLabelFiltro("Mostrando: Realizadas (" + realizadas.size() + ")");
    }

    @FXML
    public void onActionEliminarRealizadas(ActionEvent actionEvent) {
        if (tareasServicio == null) {
            return;
        }

        List<Tarea> realizadas = tareasServicio.findByRealizada(true);
        if (realizadas.isEmpty()) {
            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sin tareas realizadas",
                    "No hay tareas realizadas para eliminar."
            );
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Por favor confirme la acción");
        alert.setHeaderText("¿Eliminar " + realizadas.size() + " tarea(s) realizada(s)?");
        alert.setContentText("Solo se eliminarán las tareas marcadas como realizadas.");

        Optional<ButtonType> resp = alert.showAndWait();
        if (resp.isPresent() && resp.get() == ButtonType.OK) {
            for (Tarea tarea : realizadas) {
                tareasServicio.delete(tarea.getId());
            }
            cargarTodasLasTareas();
            actualizarLabelFiltro("Mostrando: Todas");
        }
    }

    private void reemplazarItemsLista(List<Tarea> nuevasTareas) {
        if (tareasServicio != null && observableList != null) {
            sincronizandoLista = true;
            try {
                observableList.setAll(nuevasTareas);
            } finally {
                sincronizandoLista = false;
            }
            lstVwListaDeTareas.getSelectionModel().clearSelection();
        }
    }

    private void cargarTodasLasTareas() {
        if (tareasServicio != null) {
            reemplazarItemsLista(tareasServicio.findAll());
        }
    }

    private void actualizarLabelFiltro(String texto) {
        if (lblFiltroEstado != null) {
            lblFiltroEstado.setText(texto);
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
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
        alert.setContentText("Elige tu respuesta.");
        Optional<ButtonType> resp = alert.showAndWait();
        return resp.isPresent() && resp.get() == ButtonType.OK;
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

    public void reseleccionar() {
        int selectedIndex = lstVwListaDeTareas.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            lstVwListaDeTareas.getSelectionModel().clearSelection();
            lstVwListaDeTareas.getSelectionModel().select(selectedIndex);
            lstVwListaDeTareas.refresh();
        } else {
            lstVwListaDeTareas.getSelectionModel().clearSelection();
        }
    }

    public void onActionSalir(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        WindowEvent closeEvent = new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST);
        stage.fireEvent(closeEvent);
    }
}