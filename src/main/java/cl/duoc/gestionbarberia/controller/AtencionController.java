package cl.duoc.gestionbarberia.controller;

import cl.duoc.gestionbarberia.HelloApplication;
import cl.duoc.gestionbarberia.model.AtencionBarberia;
import cl.duoc.gestionbarberia.model.Barba;
import cl.duoc.gestionbarberia.model.Barbero;
import cl.duoc.gestionbarberia.model.CorteCabello;
import cl.duoc.gestionbarberia.model.ServicioCompleto;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class AtencionController {

    private static final ObservableList<AtencionBarberia> LISTA_ATENCIONES = FXCollections.observableArrayList();
    private static int contadorId = 1;

    @FXML
    private TextField txtCliente;

    @FXML
    private ComboBox<String> cmbTipoServicio;

    @FXML
    private ComboBox<Barbero> cmbBarbero;

    @FXML
    private DatePicker dpFecha;

    @FXML
    private TextField txtHora;

    @FXML
    private TextField txtPrecioBase;

    @FXML
    private CheckBox chkExtra;

    @FXML
    private TableView<AtencionBarberia> tblAtenciones;

    @FXML
    private TableColumn<AtencionBarberia, Integer> colId;

    @FXML
    private TableColumn<AtencionBarberia, String> colCliente;

    @FXML
    private TableColumn<AtencionBarberia, String> colServicio;

    @FXML
    private TableColumn<AtencionBarberia, String> colBarbero;

    @FXML
    private TableColumn<AtencionBarberia, LocalDate> colFecha;

    @FXML
    private TableColumn<AtencionBarberia, String> colHora;

    @FXML
    private TableColumn<AtencionBarberia, Number> colTotal;

    @FXML
    private Label lblTotalRecaudado;

    private AtencionBarberia atencionSeleccionada;

    @FXML
    public void initialize() {
        cmbTipoServicio.setItems(FXCollections.observableArrayList(
                "Corte de Cabello",
                "Barba",
                "Servicio Completo"
        ));

        cmbBarbero.setItems(BarberoController.LISTA_BARBEROS);
        dpFecha.setValue(LocalDate.now());

        colId.setCellValueFactory(new PropertyValueFactory<>("idAtencion"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colServicio.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoServicio()));
        colBarbero.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getBarbero().getNombre()));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));
        colTotal.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().calcularTotal()));

        if (LISTA_ATENCIONES.isEmpty() && BarberoController.LISTA_BARBEROS.size() >= 2) {
            LISTA_ATENCIONES.add(new CorteCabello(contadorId++, "Diego Muñoz", LocalDate.now(), "11:00", 12000,
                    BarberoController.LISTA_BARBEROS.get(0), true));
            LISTA_ATENCIONES.add(new Barba(contadorId++, "Felipe Araya", LocalDate.now(), "12:30", 9000,
                    BarberoController.LISTA_BARBEROS.get(1), true));
        }

        tblAtenciones.setItems(LISTA_ATENCIONES);
        actualizarTotalRecaudado();

        tblAtenciones.getSelectionModel().selectedItemProperty().addListener((obs, ant, nuevo) -> {
            if (nuevo != null) {
                atencionSeleccionada = nuevo;
                cargarFormulario(nuevo);
            }
        });
    }

    @FXML
    private void alCambiarTipoServicio() {
        String tipo = cmbTipoServicio.getValue();
        if (tipo == null) {
            chkExtra.setText("Servicio adicional");
            return;
        }
        switch (tipo) {
            case "Corte de Cabello":
                chkExtra.setText("Incluir lavado capilar (+$2.500)");
                if (txtPrecioBase.getText().isEmpty()) txtPrecioBase.setText("12000");
                break;
            case "Barba":
                chkExtra.setText("Incluir ritual toalla caliente (+$2.000)");
                if (txtPrecioBase.getText().isEmpty()) txtPrecioBase.setText("9000");
                break;
            case "Servicio Completo":
                chkExtra.setText("Incluir mascarilla facial (+$3.500 | 10% dcto base)");
                if (txtPrecioBase.getText().isEmpty()) txtPrecioBase.setText("20000");
                break;
        }
    }

    @FXML
    private void registrarAtencion() {
        AtencionBarberia nueva = construirAtencionDesdeFormulario(contadorId);
        if (nueva == null) return;

        contadorId++;
        LISTA_ATENCIONES.add(nueva);
        actualizarTotalRecaudado();
        limpiarFormulario();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Atención registrada", nueva.obtenerDetalleBoleta());
    }

    @FXML
    private void actualizarAtencion() {
        if (atencionSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una atención de la tabla para actualizar.");
            return;
        }
        AtencionBarberia actualizada = construirAtencionDesdeFormulario(atencionSeleccionada.getIdAtencion());
        if (actualizada == null) return;

        int indice = LISTA_ATENCIONES.indexOf(atencionSeleccionada);
        LISTA_ATENCIONES.set(indice, actualizada);
        actualizarTotalRecaudado();
        limpiarFormulario();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Atención actualizada", "El registro fue actualizado correctamente.");
    }

    @FXML
    private void eliminarAtencion() {
        if (atencionSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una atención de la tabla para eliminar.");
            return;
        }
        LISTA_ATENCIONES.remove(atencionSeleccionada);
        actualizarTotalRecaudado();
        limpiarFormulario();
    }

    @FXML
    private void verDetalleBoleta() {
        if (atencionSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una atención de la tabla para ver su boleta.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle de Boleta #" + atencionSeleccionada.getIdAtencion(),
                "Cliente: " + atencionSeleccionada.getNombreCliente() + "\n"
                        + "Fecha y Hora: " + atencionSeleccionada.getFecha() + " " + atencionSeleccionada.getHora() + "\n"
                        + atencionSeleccionada.obtenerDetalleBoleta());
    }

    @FXML
    private void abrirGestionBarberos() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("view/barbero-view.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Gestión de Barberos");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(loader.load(), 780, 520));
            stage.showAndWait();
            cmbBarbero.setItems(BarberoController.LISTA_BARBEROS);
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir la ventana de barberos: " + e.getMessage());
        }
    }

    @FXML
    private void limpiarFormulario() {
        txtCliente.clear();
        cmbTipoServicio.setValue(null);
        cmbBarbero.setValue(null);
        dpFecha.setValue(LocalDate.now());
        txtHora.clear();
        txtPrecioBase.clear();
        chkExtra.setSelected(false);
        chkExtra.setText("Servicio adicional");
        atencionSeleccionada = null;
        tblAtenciones.getSelectionModel().clearSelection();
    }

    private AtencionBarberia construirAtencionDesdeFormulario(int id) {
        if (txtCliente.getText().trim().isEmpty()
                || cmbTipoServicio.getValue() == null
                || cmbBarbero.getValue() == null
                || dpFecha.getValue() == null
                || txtHora.getText().trim().isEmpty()
                || txtPrecioBase.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Complete todos los campos antes de continuar.");
            return null;
        }

        double precioBase;
        try {
            precioBase = Double.parseDouble(txtPrecioBase.getText().trim());
            if (precioBase <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Precio inválido", "Ingrese un monto numérico mayor a cero.");
            return null;
        }

        String cliente = txtCliente.getText().trim();
        LocalDate fecha = dpFecha.getValue();
        String hora = txtHora.getText().trim();
        Barbero barbero = cmbBarbero.getValue();
        boolean extra = chkExtra.isSelected();

        switch (cmbTipoServicio.getValue()) {
            case "Corte de Cabello":
                return new CorteCabello(id, cliente, fecha, hora, precioBase, barbero, extra);
            case "Barba":
                return new Barba(id, cliente, fecha, hora, precioBase, barbero, extra);
            case "Servicio Completo":
                return new ServicioCompleto(id, cliente, fecha, hora, precioBase, barbero, extra);
            default:
                return null;
        }
    }

    private void cargarFormulario(AtencionBarberia atencion) {
        txtCliente.setText(atencion.getNombreCliente());
        cmbTipoServicio.setValue(atencion.getTipoServicio());
        alCambiarTipoServicio();
        cmbBarbero.setValue(atencion.getBarbero());
        dpFecha.setValue(atencion.getFecha());
        txtHora.setText(atencion.getHora());
        txtPrecioBase.setText(String.valueOf((int) atencion.getPrecioBase()));

        if (atencion instanceof CorteCabello) {
            chkExtra.setSelected(((CorteCabello) atencion).isIncluyeLavado());
        } else if (atencion instanceof Barba) {
            chkExtra.setSelected(((Barba) atencion).isToallaCaliente());
        } else if (atencion instanceof ServicioCompleto) {
            chkExtra.setSelected(((ServicioCompleto) atencion).isIncluyeMascarilla());
        }
    }

    private void actualizarTotalRecaudado() {
        double suma = 0;
        for (AtencionBarberia a : LISTA_ATENCIONES) {
            suma += a.calcularTotal();
        }
        lblTotalRecaudado.setText("Total Recaudado: $" + (int) suma);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}