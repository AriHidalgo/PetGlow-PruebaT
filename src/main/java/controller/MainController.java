package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.OrdenAtencion;
import repository.PetGlowRepository;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

/**
 * CONTROLLER — Vista principal: muestra la tabla de órdenes (RF2), busca en
 * tiempo real (RF3), elimina con confirmación (RF5) y avanza el estado (C3/C6).
 * No calcula precios ni habla con la base de datos: se lo pide al repository.
 */
public class MainController {

    // Buscador y tabla (cada nombre = su fx:id en el FXML)
    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenAtencion> tablaOrdenes;
    @FXML private TableColumn<OrdenAtencion, String> colCodigo;
    @FXML private TableColumn<OrdenAtencion, String> colTipo;
    @FXML private TableColumn<OrdenAtencion, String> colMascota;
    @FXML private TableColumn<OrdenAtencion, String> colTutor;
    @FXML private TableColumn<OrdenAtencion, String> colEstado;
    @FXML private TableColumn<OrdenAtencion, String> colPrecio;

    // Botones y mensajes
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;
    @FXML private Label lblContador;

    private final PetGlowRepository repository = new PetGlowRepository();
    // La tabla "escucha" esta lista: al cambiarla, se actualiza sola
    private final ObservableList<OrdenAtencion> datos = FXCollections.observableArrayList();
    private final NumberFormat pesos = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    /** JavaFX llama a este método solo, después de cargar el FXML. */
    @FXML
    public void initialize() {
        // Columnas (RF2): el precio lo calcula el MODELO, el controlador solo le da formato
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMascota.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMascota().getNombreMascota()));
        colTutor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMascota().getTutor().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(pesos.format(c.getValue().CalcularPrecioFinal())));
        tablaOrdenes.setItems(datos);

        // Editar, avanzar y eliminar solo se habilitan si hay una fila seleccionada
        btnEditar.disableProperty().bind(tablaOrdenes.getSelectionModel().selectedItemProperty().isNull());
        btnAvanzar.disableProperty().bind(tablaOrdenes.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaOrdenes.getSelectionModel().selectedItemProperty().isNull());

        // Búsqueda en tiempo real (RF3): cada vez que cambia el texto, se filtra
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> refrescarTabla());

        // Carga inicial desde MySQL
        try {
            repository.cargar();
            refrescarTabla();
            mostrarMensaje("Datos cargados correctamente.", false);
        } catch (SQLException e) {
            mostrarMensaje("Error al conectar con la base de datos: " + e.getMessage(), true);
        }
    }

    // ======================= Botones =======================

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        OrdenAtencion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            abrirFormulario(seleccionada);
        }
    }

    /** C3/C6: Registrada -> En atención -> Finalizada. */
    @FXML
    private void onAvanzarEstado() {
        OrdenAtencion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        try {
            repository.avanzarEstado(seleccionada);
            refrescarTabla();
            mostrarMensaje("La orden " + seleccionada.getCodigo() + " pasó a: " + seleccionada.getEstado() + ".", false);
        } catch (IllegalStateException e) {
            mostrarMensaje(e.getMessage(), true);             // ya estaba finalizada
        } catch (SQLException e) {
            mostrarMensaje("Error al guardar el estado: " + e.getMessage(), true);
        }
    }

    /** RF5: elimina la orden seleccionada, previa confirmación. */
    @FXML
    private void onEliminar() {
        OrdenAtencion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar orden");
        confirmacion.setHeaderText("¿Eliminar la orden " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText(seleccionada.getTipo() + " de " + seleccionada.getMascota().getNombreMascota()
                + ". Esta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarMensaje("Eliminación cancelada.", false);
            return;
        }

        try {
            repository.eliminarOrden(seleccionada);
            refrescarTabla();
            mostrarMensaje("Orden " + seleccionada.getCodigo() + " eliminada.", false);
        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar: " + e.getMessage(), true);
        }
    }

    // ======================= Apoyo =======================

    /**
     * Abre el formulario (vista secundaria) para crear (orden = null) o editar (RF1 / RF4).
     * La ventana es modal: la principal queda bloqueada hasta cerrar el formulario.
     */
    private void abrirFormulario(OrdenAtencion orden) {
        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource("/com/example/demo/orden-form.fxml"));
            Scene escena = new Scene(loader.load());

            // Se le entrega al formulario el MISMO repository y la orden a editar
            OrdenFormController formulario = loader.getController();
            formulario.setDatos(repository, orden);

            Stage ventana = new Stage();
            ventana.setTitle(orden == null ? "PetGlow · Nueva orden" : "PetGlow · Editar orden");
            ventana.setScene(escena);
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaOrdenes.getScene().getWindow());
            ventana.setResizable(false);
            ventana.showAndWait();          // espera aquí hasta que se cierre el formulario

            if (formulario.isGuardado()) {
                refrescarTabla();           // también recalcula precios (R4)
                mostrarMensaje(orden == null ? "Orden registrada correctamente." : "Orden actualizada correctamente.", false);
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage(), true);
        }
    }

    /**
     * Vuelve a llenar la tabla con el filtro actual.
     * refresh() obliga a recalcular los precios: si un tutor ganó o perdió
     * órdenes, el descuento R4 cambia en todas sus filas.
     */
    private void refrescarTabla() {
        datos.setAll(repository.buscar(txtBuscar.getText()));
        tablaOrdenes.refresh();
        lblContador.setText(datos.size() + " de " + repository.listarOrdenes().size() + " órdenes");
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.getStyleClass().removeAll("mensaje-error", "mensaje-ok");
        lblMensaje.getStyleClass().add(esError ? "mensaje-error" : "mensaje-ok");
    }
}