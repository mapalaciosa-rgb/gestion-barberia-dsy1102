package cl.duoc.gestionbarberia.controller;

import cl.duoc.gestionbarberia.HelloApplication;
import cl.duoc.gestionbarberia.model.AtencionBarberia;
import cl.duoc.gestionbarberia.model.Barba;
import cl.duoc.gestionbarberia.model.Barbero;
import cl.duoc.gestionbarberia.model.CorteCabello;
import cl.duoc.gestionbarberia.model.ServicioCompleto;
import cl.duoc.gestionbarberia.repository.AtencionRepository;
import cl.duoc.gestionbarberia.repository.BarberoRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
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
import java.sql.SQLException;
import java.time.LocalDate;

public class AtencionController {

    private final AtencionRepository atencionRepository = new AtencionRepository();
    private final BarberoRepository barberoRepository = new BarberoRepository();
    private final ObservableList<AtencionBarberia> listaAtenciones = FXCollections.observableArrayList();
    private final ObservableList<Barbero> listaBarberos = FXCollections.observableArrayList();
    private FilteredList<AtencionBarberia> atencionesFiltradas;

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
    private TextField txtBuscar;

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

        cmbBarbero.setItems(listaBarberos);
        dpFecha.setValue(LocalDate.now());

        colId.setCellValueFactory(new PropertyValueFactory<>("idAtencion"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colServicio.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoServicio()));
        colBarbero.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getBarbero().getNombre()));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colHora.setCellValueFactory(new PropertyValueFactory<>("hora"));
        colTotal.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().calcularTotal()));

        configurarFiltroDinamico();

        cargarBarberosDesdeBD();
        cargarAtencionesDesdeBD();

        tblAtenciones.getSelectionModel().selectedItemProperty().addListener((obs, ant, nuevo) -> {
            if (nuevo != null) {
                atencionSeleccionada = nuevo;
                cargarFormulario(nuevo);
            }
        });
    }

    private void configurarFiltroDinamico() {
        atencionesFiltradas = new FilteredList<>(listaAtenciones, p -> true);

        txtBuscar.textProperty().addListener((obs, valorAnterior, textoBusqueda) -> {
            atencionesFiltradas.setPredicate(atencion -> {
                if (textoBusqueda == null || textoBusqueda.trim().isEmpty()) {
                    return true;
                }
                String filtro = textoBusqueda.toLowerCase().trim();
                return atencion.getNombreCliente().toLowerCase().contains(filtro)
                        || atencion.getTipoServicio().toLowerCase().contains(filtro)
                        || atencion.getBarbero().getNombre().toLowerCase().contains(filtro);
            });
            actualizarTotalRecaudado();
        });

        SortedList<AtencionBarberia> atencionesOrdenadas = new SortedList<>(atencionesFiltradas);
        atencionesOrdenadas.comparatorProperty().bind(tblAtenciones.comparatorProperty());
        tblAtenciones.setItems(atencionesOrdenadas);
    }

    private void cargarBarberosDesdeBD() {
        try {
            listaBarberos.setAll(barberoRepository.obtenerTodos());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los barberos: " + e.getMessage());
        }
    }

    private void cargarAtencionesDesdeBD() {
        try {
            listaAtenciones.setAll(atencionRepository.obtenerTodas());
            actualizarTotalRecaudado();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar las atenciones: " + e.getMessage());
        }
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
        AtencionBarberia nueva = construirAtencionDesdeFormulario(0);
        if (nueva == null) return;

        try {
            if (atencionRepository.registrar(nueva)) {
                cargarAtencionesDesdeBD();
                limpiarFormulario();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Atención registrada", nueva.obtenerDetalleBoleta());
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al registrar",
                    "No se pudo guardar la atención en MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void actualizarAtencion() {
        if (atencionSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una atención de la tabla para actualizar.");
            return;
        }
        AtencionBarberia actualizada = construirAtencionDesdeFormulario(atencionSeleccionada.getIdAtencion());
        if (actualizada == null) return;

        try {
            if (atencionRepository.modificar(actualizada)) {
                cargarAtencionesDesdeBD();
                limpiarFormulario();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Atención actualizada",
                        "El registro fue actualizado en MySQL correctamente.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar",
                    "No se pudo actualizar la atención: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarAtencion() {
        if (atencionSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una atención de la tabla para eliminar.");
            return;
        }

        try {
            if (atencionRepository.eliminar(atencionSeleccionada.getIdAtencion())) {
                cargarAtencionesDesdeBD();
                limpiarFormulario();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Atención eliminada",
                        "El registro fue eliminado de la base de datos.");
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar",
                    "No se pudo eliminar la atención: " + e.getMessage());
        }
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
            cargarBarberosDesdeBD();
            cargarAtencionesDesdeBD();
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

        for (Barbero b : listaBarberos) {
            if (b.getIdBarbero() == atencion.getBarbero().getIdBarbero()) {
                cmbBarbero.setValue(b);
                break;
            }
        }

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
        for (AtencionBarberia a : atencionesFiltradas) {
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