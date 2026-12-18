package cl.duoc.tintasur.controller;

import cl.duoc.tintasur.dao.PersistenciaException;
import cl.duoc.tintasur.exception.ValidacionException;
import cl.duoc.tintasur.model.Cliente;
import cl.duoc.tintasur.model.Opciones;
import cl.duoc.tintasur.model.Orden;
import cl.duoc.tintasur.model.OrdenGranFormato;
import cl.duoc.tintasur.model.OrdenPapeleria;
import cl.duoc.tintasur.model.OrdenTextil;
import cl.duoc.tintasur.repository.OrdenRepository;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormController {

    private static final String GRAN_FORMATO = "Gran formato";
    private static final String PAPELERIA = "Papelería";
    private static final String TEXTIL = "Textil";

    @FXML private Label lblTitulo;
    @FXML private Label lblError;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;

    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private GridPane paneClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    @FXML private GridPane paneGranFormato;
    @FXML private TextField txtAncho;
    @FXML private TextField txtAlto;
    @FXML private ComboBox<String> cbMaterial;

    @FXML private GridPane panePapeleria;
    @FXML private ComboBox<String> cbFormato;
    @FXML private ComboBox<String> cbPapel;
    @FXML private CheckBox chkDobleCara;

    @FXML private GridPane paneTextil;
    @FXML private ComboBox<String> cbPrenda;
    @FXML private TextField txtColores;

    @FXML private Button btnCancelar;

    private OrdenRepository repositorio;
    private Orden orden;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Opciones.TIPOS));
        cbMaterial.setItems(FXCollections.observableArrayList(Opciones.MATERIALES));
        cbFormato.setItems(FXCollections.observableArrayList(Opciones.FORMATOS));
        cbPapel.setItems(FXCollections.observableArrayList(Opciones.PAPELES));
        cbPrenda.setItems(FXCollections.observableArrayList(Opciones.PRENDAS));

        dpFecha.setValue(LocalDate.now());
        lblError.setText("");

        cbTipo.valueProperty().addListener((obs, anterior, nuevo) -> habilitarPaneles(nuevo));
        habilitarPaneles(null);

        chkClienteNuevo.selectedProperty().addListener((obs, anterior, nuevo) -> {
            paneClienteNuevo.setDisable(!nuevo);
            cbCliente.setDisable(nuevo);
        });
        paneClienteNuevo.setDisable(true);
    }

    private void habilitarPaneles(String tipo) {
        paneGranFormato.setDisable(!GRAN_FORMATO.equals(tipo));
        panePapeleria.setDisable(!PAPELERIA.equals(tipo));
        paneTextil.setDisable(!TEXTIL.equals(tipo));
    }

    public void setDatos(OrdenRepository repositorio, Orden orden) {
        this.repositorio = repositorio;
        this.orden = orden;
        cbCliente.setItems(repositorio.getClientes());
        if (orden == null) {
            return;
        }
        lblTitulo.setText("Editar orden");
        cbTipo.setValue(orden.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        dpFecha.setValue(orden.getFechaIngreso());
        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidad()));
        cbCliente.setValue(orden.getCliente());
        cbCliente.setDisable(true);
        chkClienteNuevo.setDisable(true);

        if (orden instanceof OrdenGranFormato) {
            OrdenGranFormato gf = (OrdenGranFormato) orden;
            txtAncho.setText(String.valueOf(gf.getAnchoCm()));
            txtAlto.setText(String.valueOf(gf.getAltoCm()));
            cbMaterial.setValue(gf.getMaterial());
        } else if (orden instanceof OrdenPapeleria) {
            OrdenPapeleria pa = (OrdenPapeleria) orden;
            cbFormato.setValue(pa.getFormato());
            cbPapel.setValue(pa.getPapel());
            chkDobleCara.setSelected(pa.isDobleCara());
        } else if (orden instanceof OrdenTextil) {
            OrdenTextil tx = (OrdenTextil) orden;
            cbPrenda.setValue(tx.getPrenda());
            txtColores.setText(String.valueOf(tx.getColores()));
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            if (cbTipo.getValue() == null) {
                throw new ValidacionException("Seleccione el tipo de orden.");
            }
            boolean registrando = (orden == null);
            Cliente cliente = registrando ? obtenerCliente() : orden.getCliente();
            String codigo = registrando ? txtCodigo.getText() : orden.getCodigo();
            LocalDate fecha = dpFecha.getValue();

            Orden nueva = construirOrden(codigo, fecha, cliente);

            if (registrando) {
                repositorio.registrarOrden(nueva, chkClienteNuevo.isSelected());
            } else {
                nueva.setEstado(orden.getEstado());
                repositorio.reemplazarOrden(orden, nueva);
            }
            cerrar();
        } catch (ValidacionException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            lblError.setText(e.getDetalle());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Cliente obtenerCliente() throws ValidacionException {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText(), txtCorreo.getText());
        }
        Cliente elegido = cbCliente.getValue();
        if (elegido == null) {
            throw new ValidacionException("Seleccione un cliente o marque 'Registrar cliente nuevo'.");
        }
        return elegido;
    }

    private Orden construirOrden(String codigo, LocalDate fecha, Cliente cliente) throws ValidacionException {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de orden.");
        }
        String descripcion = txtDescripcion.getText();
        int cantidad = leerEntero(txtCantidad, "Cantidad");

        switch (tipo) {
            case GRAN_FORMATO:
                return new OrdenGranFormato(codigo, fecha, descripcion, cantidad, cliente,
                        leerDecimal(txtAncho, "Ancho (cm)"), leerDecimal(txtAlto, "Alto (cm)"),
                        cbMaterial.getValue());
            case PAPELERIA:
                return new OrdenPapeleria(codigo, fecha, descripcion, cantidad, cliente,
                        cbFormato.getValue(), cbPapel.getValue(), chkDobleCara.isSelected());
            default:
                return new OrdenTextil(codigo, fecha, descripcion, cantidad, cliente,
                        cbPrenda.getValue(), leerEntero(txtColores, "Colores de estampado"));
        }
    }

    private int leerEntero(TextField campo, String nombre) throws ValidacionException {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + nombre + "' debe ser un número entero.");
        }
    }

    private double leerDecimal(TextField campo, String nombre) throws ValidacionException {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + nombre + "' debe ser un número.");
        }
    }

    private void cerrar() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}
