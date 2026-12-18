package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.*;
import repository.MascotaRepository;

public class FormController {
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private ComboBox<EstadoMascota> cbEstado;
    @FXML private TextField txtDetalle;
    @FXML private CheckBox chkEspecifico;
    @FXML private TextField txtRutProp;
    @FXML private TextField txtNombreProp;
    @FXML private TextField txtTelefonoProp;
    @FXML private Label lblDetalle;

    private MascotaRepository repository;
    private boolean modoEdicion = false;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("PERRO", "GATO"));
        cbTipo.getSelectionModel().selectFirst();
        cbEstado.setItems(FXCollections.observableArrayList(EstadoMascota.values()));
        cbEstado.getSelectionModel().select(EstadoMascota.REGISTRADO);
        cbTipo.valueProperty().addListener((obs, o, n) -> actualizarCamposPorTipo(n));
        actualizarCamposPorTipo("PERRO");
    }

    private void actualizarCamposPorTipo(String tipo) {
        if ("PERRO".equals(tipo)) {
            lblDetalle.setText("Raza:");
            chkEspecifico.setText("¿Es de tamaño grande?");
        } else {
            lblDetalle.setText("Tipo de pelo:");
            chkEspecifico.setText("¿Es gato indoor?");
        }
    }

    public void setData(MascotaRepository repository, Mascota mascota) {
        this.repository = repository;
        if (mascota != null) {
            modoEdicion = true;
            txtCodigo.setText(mascota.getCodigo());
            txtCodigo.setDisable(true);
            cbTipo.setValue(mascota.getTipo());
            txtNombre.setText(mascota.getNombre());
            txtEdad.setText(String.valueOf(mascota.getEdad()));
            cbEstado.setValue(mascota.getEstado());
            txtDetalle.setText(mascota.getDetallePrincipal());
            chkEspecifico.setSelected(mascota.getFlagEspecifico());
            txtRutProp.setText(mascota.getPropietario().getRut());
            txtNombreProp.setText(mascota.getPropietario().getNombre());
            txtTelefonoProp.setText(mascota.getPropietario().getTelefono());
        }
    }

    public boolean isGuardado() { return guardado; }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String nombre = txtNombre.getText().trim();
            String detalle = txtDetalle.getText().trim();
            String rut = txtRutProp.getText().trim();
            String nombreProp = txtNombreProp.getText().trim();
            String tel = txtTelefonoProp.getText().trim();

            if (!codigo.matches("MAS-\\d{3}")) {
                throw new IllegalArgumentException("El código debe tener formato MAS-001.");
            }
            if (nombre.isEmpty() || detalle.isEmpty() || rut.isEmpty() || nombreProp.isEmpty() || tel.isEmpty()) {
                throw new IllegalArgumentException("Todos los campos obligatorios deben completarse.");
            }
            int edad = Integer.parseInt(txtEdad.getText().trim());
            if (edad < 0 || edad > 35) {
                throw new IllegalArgumentException("La edad debe estar entre 0 y 35 años.");
            }

            Propietario prop = new Propietario(rut, nombreProp, tel);
            Mascota m = "PERRO".equals(cbTipo.getValue())
                ? new Perro(codigo, nombre, edad, cbEstado.getValue(), prop, detalle, chkEspecifico.isSelected())
                : new Gato(codigo, nombre, edad, cbEstado.getValue(), prop, detalle, chkEspecifico.isSelected());

            if (modoEdicion) {
                repository.editar(m);
            } else {
                repository.registrar(m);
            }
            guardado = true;
            cerrar();
        } catch (NumberFormatException e) {
            mostrarError("La edad debe ser un número entero válido.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    private void mostrarError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Validación");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
