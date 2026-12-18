package controller;

import dao.MascotaDAOImpl;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Mascota;
import repository.MascotaRepository;

import java.sql.SQLException;

public class MainController {
    @FXML private TextField txtBuscar;
    @FXML private TableView<Mascota> tablaMascotas;
    @FXML private TableColumn<Mascota, String> colCodigo;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, String> colPropietario;
    @FXML private TableColumn<Mascota, String> colEstado;
    @FXML private TableColumn<Mascota, String> colCosto;
    @FXML private Label lblResumen;

    private final MascotaRepository repository = new MascotaRepository(new MascotaDAOImpl());
    private final ObservableList<Mascota> masterData = FXCollections.observableArrayList();
    private FilteredList<Mascota> filteredData;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colPropietario.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPropietario().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().name()));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(String.format("$%,.0f", d.getValue().calcularCosto())));

        filteredData = new FilteredList<>(masterData, p -> true);
        tablaMascotas.setItems(filteredData);

        txtBuscar.textProperty().addListener((obs, oldV, newV) -> {
            String filtro = newV == null ? "" : newV.trim().toLowerCase();
            filteredData.setPredicate(m -> filtro.isEmpty()
                || m.getCodigo().toLowerCase().contains(filtro)
                || m.getNombre().toLowerCase().contains(filtro)
                || m.getPropietario().getNombre().toLowerCase().contains(filtro));
            actualizarResumen();
        });

        cargarDatos();
    }

    private void cargarDatos() {
        try {
            masterData.setAll(repository.obtenerTodas());
            actualizarResumen();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "No se pudieron cargar los datos: " + e.getMessage());
        }
    }

    private void actualizarResumen() {
        double total = filteredData.stream().mapToDouble(Mascota::calcularCosto).sum();
        lblResumen.setText("Registros: " + filteredData.size() + "   |   Total estimado: " + String.format("$%,.0f", total));
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una mascota para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        Mascota seleccionada = tablaMascotas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una mascota para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar " + seleccionada.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    repository.eliminar(seleccionada.getCodigo());
                    cargarDatos();
                } catch (SQLException e) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
                }
            }
        });
    }

    private void abrirFormulario(Mascota mascota) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/FormView.fxml"));
            Scene scene = new Scene(loader.load(), 460, 460);
            scene.getStylesheets().add(getClass().getResource("/view/styles.css").toExternalForm());

            FormController controller = loader.getController();
            controller.setData(repository, mascota);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(mascota == null ? "Registrar Mascota" : "Editar Mascota");
            modal.setScene(scene);
            modal.showAndWait();

            if (controller.isGuardado()) {
                cargarDatos();
            }
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de vista", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
