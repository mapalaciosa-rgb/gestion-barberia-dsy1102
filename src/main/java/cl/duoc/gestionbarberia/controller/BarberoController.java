package cl.duoc.gestionbarberia.controller;

import cl.duoc.gestionbarberia.model.Barbero;
import cl.duoc.gestionbarberia.repository.BarberoRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class BarberoController {

    private final BarberoRepository barberoRepository = new BarberoRepository();
    private final ObservableList<Barbero> listaBarberos = FXCollections.observableArrayList();

    @FXML
    private TextField txtNombre;

    @FXML
    private ComboBox<String> cmbEspecialidad;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TableView<Barbero> tblBarberos;

    @FXML
    private TableColumn<Barbero, Integer> colId;

    @FXML
    private TableColumn<Barbero, String> colNombre;

    @FXML
    private TableColumn<Barbero, String> colEspecialidad;

    @FXML
    private TableColumn<Barbero, String> colTelefono;

    private Barbero barberoSeleccionado;

    @FXML
    public void initialize() {
        cmbEspecialidad.setItems(FXCollections.observableArrayList(
                "Corte Clásico y Fade",
                "Perfilado de Barba",
                "Estilismo Completo",
                "Colorimetría Capilar"
        ));

        colId.setCellValueFactory(new PropertyValueFactory<>("idBarbero"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEspecialidad.setCellValueFactory(new PropertyValueFactory<>("especialidad"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));

        tblBarberos.setItems(listaBarberos);
        cargarBarberosDesdeBD();

        tblBarberos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                barberoSeleccionado = nuevo;
                txtNombre.setText(nuevo.getNombre());
                cmbEspecialidad.setValue(nuevo.getEspecialidad());
                txtTelefono.setText(nuevo.getTelefono());
            }
        });
    }

    private void cargarBarberosDesdeBD() {
        try {
            listaBarberos.setAll(barberoRepository.obtenerTodos());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los barberos: " + e.getMessage());
        }
    }

    @FXML
    private void guardarBarbero() {
        if (!validarCampos()) return;

        Barbero nuevo = new Barbero(
                0,
                txtNombre.getText().trim(),
                cmbEspecialidad.getValue(),
                txtTelefono.getText().trim()
        );

        try {
            if (barberoRepository.registrar(nuevo)) {
                cargarBarberosDesdeBD();
                limpiarFormulario();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Barbero registrado",
                        "El barbero se guardó en MySQL correctamente.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar",
                    "No se pudo registrar el barbero: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarBarbero() {
        if (barberoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione un barbero de la tabla para actualizar.");
            return;
        }
        if (!validarCampos()) return;

        barberoSeleccionado.setNombre(txtNombre.getText().trim());
        barberoSeleccionado.setEspecialidad(cmbEspecialidad.getValue());
        barberoSeleccionado.setTelefono(txtTelefono.getText().trim());

        try {
            if (barberoRepository.modificar(barberoSeleccionado)) {
                cargarBarberosDesdeBD();
                limpiarFormulario();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Barbero actualizado",
                        "Los datos fueron modificados en MySQL correctamente.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar",
                    "No se pudo actualizar el barbero: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarBarbero() {
        if (barberoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione un barbero de la tabla para eliminar.");
            return;
        }

        try {
            if (barberoRepository.eliminar(barberoSeleccionado.getIdBarbero())) {
                cargarBarberosDesdeBD();
                limpiarFormulario();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Barbero eliminado",
                        "El registro fue eliminado de la base de datos.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación no permitida",
                    "No se puede eliminar el barbero porque tiene atenciones registradas.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar",
                    "No se pudo eliminar el barbero: " + e.getMessage());
        }
    }

    @FXML
    private void limpiarFormulario() {
        txtNombre.clear();
        cmbEspecialidad.setValue(null);
        txtTelefono.clear();
        barberoSeleccionado = null;
        tblBarberos.getSelectionModel().clearSelection();
    }

    private boolean validarCampos() {
        if (txtNombre.getText().trim().isEmpty()
                || cmbEspecialidad.getValue() == null
                || txtTelefono.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Complete nombre, especialidad y teléfono.");
            return false;
        }
        return true;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}