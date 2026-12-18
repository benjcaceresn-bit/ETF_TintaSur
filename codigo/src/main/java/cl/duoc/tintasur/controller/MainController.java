package cl.duoc.tintasur.controller;

import cl.duoc.tintasur.dao.FabricaDAO;
import cl.duoc.tintasur.dao.PersistenciaException;
import cl.duoc.tintasur.model.Cliente;
import cl.duoc.tintasur.model.Orden;
import cl.duoc.tintasur.repository.OrdenRepository;
import cl.duoc.tintasur.App;
import cl.duoc.tintasur.exception.ValidacionException;
import java.io.IOException;
import java.util.Optional;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;
import cl.duoc.tintasur.model.Opciones;
import javafx.scene.control.ComboBox;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class MainController {

    @FXML private TableView<Orden> tablaOrdenes;
    @FXML private TableColumn<Orden, String> colCodigo;
    @FXML private TableColumn<Orden, String> colTipo;
    @FXML private TableColumn<Orden, Cliente> colCliente;
    @FXML private TableColumn<Orden, String> colEstado;
    @FXML private TableColumn<Orden, String> colPrecio;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblCotizacion;
    @FXML private Label lblMensaje;

    private final OrdenRepository repositorio =
            new OrdenRepository(FabricaDAO.crearOrdenDAO(), FabricaDAO.crearClienteDAO());
    private FilteredList<Orden> filtradas;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioTexto"));

        cbFiltroTipo.getItems().add("Todos");
        cbFiltroTipo.getItems().addAll(Opciones.TIPOS);
        cbFiltroTipo.setValue("Todos");

        filtradas = new FilteredList<>(repositorio.getOrdenes(), o -> true);
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        tablaOrdenes.setItems(filtradas);

        tablaOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nueva) ->
                mostrarCotizacion(nueva));
        mostrarCotizacion(null);

        lblMensaje.setText("");
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            repositorio.cargarDatos();
        } catch (PersistenciaException e) {
            lblMensaje.setText("No se pudieron cargar los datos. Revisa la conexión a la base de datos. "
                    + e.getDetalle());
        }
    }

    private void mostrarCotizacion(Orden orden) {
        if (orden == null) {
            lblCotizacion.setText("Seleccione una orden de la tabla para ver su cotización.");
        } else {
            lblCotizacion.setText(orden.generarDetalleCotizacion() + "\nPrecio: " + orden.getPrecioTexto());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText();
        String tipo = cbFiltroTipo.getValue();
        filtradas.setPredicate(orden -> coincideTipo(orden, tipo) && coincide(orden, texto));
    }

    private boolean coincideTipo(Orden orden, String tipo) {
        return tipo == null || tipo.equals("Todos") || orden.getTipo().equals(tipo);
    }

    private boolean coincide(Orden orden, String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return orden.getCodigo().toLowerCase().contains(buscado)
                || orden.getCliente().getNombre().toLowerCase().contains(buscado)
                || orden.getCliente().getRut().toLowerCase().contains(buscado);
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onAvanzar() {
        Orden seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Seleccione una orden de la tabla para avanzar su estado.");
            return;
        }
        try {
            repositorio.avanzarEstado(seleccionada);
            tablaOrdenes.refresh();
            lblMensaje.setText("La orden " + seleccionada.getCodigo() + " ahora está en estado "
                    + seleccionada.getEstado() + ".");
        } catch (ValidacionException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getDetalle());
        }
    }

    @FXML
    private void onEditar() {
        Orden seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Seleccione una orden de la tabla para editarla.");
            return;
        }
        if (seleccionada.estaEnUltimoEstado()) {
            lblMensaje.setText("Una orden en estado " + seleccionada.getEstado() + " no se puede editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        Orden seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Seleccione una orden de la tabla para eliminarla.");
            return;
        }
        if (seleccionada.estaEnUltimoEstado()) {
            lblMensaje.setText("Una orden en estado " + seleccionada.getEstado() + " no se puede eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la orden " + seleccionada.getCodigo() + "? Esta acción no se puede deshacer.",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminarOrden(seleccionada);
                lblMensaje.setText("Orden " + seleccionada.getCodigo() + " eliminada.");
            } catch (ValidacionException e) {
                lblMensaje.setText(e.getMessage());
            } catch (PersistenciaException e) {
                lblMensaje.setText(e.getDetalle());
            }
        }
    }

    private void abrirFormulario(Orden orden) {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource("view/form-view.fxml"));
            Parent raiz = cargador.load();
            FormController formulario = cargador.getController();
            formulario.setDatos(repositorio, orden);

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(App.class.getResource("css/tintasur.css").toExternalForm());
            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaOrdenes.getScene().getWindow());
            ventana.setTitle(orden == null ? "Nueva orden" : "Editar orden " + orden.getCodigo());
            ventana.setScene(escena);
            ventana.showAndWait();

            lblMensaje.setText("");
            mostrarCotizacion(tablaOrdenes.getSelectionModel().getSelectedItem());
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage()).showAndWait();
        }
    }
}
