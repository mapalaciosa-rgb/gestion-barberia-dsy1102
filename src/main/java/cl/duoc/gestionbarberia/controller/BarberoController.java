package cl.duoc.gestionbarberia.controller;

import cl.duoc.gestionbarberia.model.Barbero;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class BarberoController {

    // Lista compartida en memoria mientras conectamos MySQL en el Commit 7
    public static final ObservableList<Barbero> LISTA_BARBEROS = FXCollections.observableArrayList(
            new Barbero(1, "Manuel Palacios", "Corte Clásico y Fade", "+56987654321"),
            new Barbero(2, "Tomas Carrasco", "Perfilado de Barba", "+56911223344")
    );
    private static int contadorId = 3;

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

        tblBarberos.setItems(LISTA_BARBEROS);

        // Al hacer clic en una fila de la tabla, carga sus datos en el formulario
        tblBarberos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            if (nuevo != null) {
                barberoSeleccionado = nuevo;
                txtNombre.setText(nuevo.getNombre());
                cmbEspecialidad.setValue(nuevo.getEspecialidad());
                txtTelefono.setText(nuevo.getTelefono());
            }
        });
    }

    @FXML
    private void guardarBarbero() {
        if (!validarCampos()) return;

        Barbero nuevo = new Barbero(
                contadorId++,
                txtNombre.getText().trim(),
                cmbEspecialidad.getValue(),
                txtTelefono.getText().trim()
        );
        LISTA_BARBEROS.add(nuevo);
        limpiarFormulario();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Barbero registrado", "El barbero se agregó correctamente.");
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

        tblBarberos.refresh();
        limpiarFormulario();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Barbero actualizado", "Los datos fueron modificados correctamente.");
    }

    @FXML
    private void eliminarBarbero() {
        if (barberoSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione un barbero de la tabla para eliminar.");
            return;
        }
        LISTA_BARBEROS.remove(barberoSeleccionado);
        limpiarFormulario();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Barbero eliminado", "El registro fue eliminado.");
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