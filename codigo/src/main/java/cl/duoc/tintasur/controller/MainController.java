package cl.duoc.tintasur.controller;

import cl.duoc.tintasur.dao.FabricaDAO;
import cl.duoc.tintasur.dao.PersistenciaException;
import cl.duoc.tintasur.model.Cliente;
import cl.duoc.tintasur.model.Orden;
import cl.duoc.tintasur.repository.OrdenRepository;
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

        filtradas = new FilteredList<>(repositorio.getOrdenes(), o -> true);
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        tablaOrdenes.setItems(filtradas);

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

    private void aplicarFiltros() {
        String texto = txtBuscar.getText();
        filtradas.setPredicate(orden -> coincide(orden, texto));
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
}
