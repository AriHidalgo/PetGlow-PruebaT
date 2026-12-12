package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.*;
import model.enums.*;
import repository.PetGlowRepository;

import java.sql.SQLException;

/**
 * CONTROLLER — Vista secundaria: formulario para registrar (RF1) o editar (RF4) una orden.
 * Al elegir el tipo, solo queda habilitado el panel de ese tipo (RF6).
 * Las validaciones las hace el MODELO; aquí solo se muestran sus mensajes (C7).
 */
public class OrdenFormController {

    private static final String BANO = "Baño";
    private static final String LIMPIEZA = "Limpieza";
    private static final String CORTE = "Corte";

    // ----- Orden -----
    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;

    // ----- Tutor -----
    @FXML private ComboBox<Tutor> cbTutor;
    @FXML private CheckBox chkNuevoTutor;
    @FXML private VBox panelNuevoTutor;
    @FXML private TextField txtCodigoTutor;
    @FXML private TextField txtNombreTutor;
    @FXML private TextField txtTelefono;

    // ----- Mascota -----
    @FXML private ComboBox<Mascota> cbMascota;
    @FXML private CheckBox chkNuevaMascota;
    @FXML private VBox panelNuevaMascota;
    @FXML private TextField txtNombreMascota;
    @FXML private TextField txtRaza;
    @FXML private ComboBox<Tamano> cbTamano;
    @FXML private TextField txtEdad;
    @FXML private TextField txtCondicion;
    @FXML private CheckBox chkCuidado;

    // ----- Baño -----
    @FXML private VBox panelBano;
    @FXML private ComboBox<TipoShampoo> cbShampoo;
    @FXML private ComboBox<TipoSecado> cbSecado;
    @FXML private CheckBox chkPerfume;
    @FXML private CheckBox chkDeslanado;

    // ----- Limpieza -----
    @FXML private VBox panelLimpieza;
    @FXML private ComboBox<AcabadoUna> cbAcabado;
    @FXML private ComboBox<MetodoCepillado> cbCepillado;
    @FXML private CheckBox chkOidos;
    @FXML private CheckBox chkLagrimales;

    // ----- Corte -----
    @FXML private VBox panelCorte;
    @FXML private ComboBox<TipoCorte> cbTipoCorte;
    @FXML private ComboBox<NivelEnredos> cbEnredos;
    @FXML private TextField txtLargo;
    @FXML private ComboBox<Accesorio> cbAccesorio;

    // ----- Mensajes -----
    @FXML private Label lblError;

    private PetGlowRepository repository;
    private OrdenAtencion ordenOriginal;   // null = orden nueva; si no, la que se edita
    private boolean guardado = false;

    /** JavaFX lo llama solo al cargar el FXML: llena las listas cerradas (enums). */
    @FXML
    public void initialize() {
        cbTipo.getItems().addAll(BANO, LIMPIEZA, CORTE);
        cbTamano.getItems().setAll(Tamano.values());
        cbShampoo.getItems().setAll(TipoShampoo.values());
        cbSecado.getItems().setAll(TipoSecado.values());
        cbAcabado.getItems().setAll(AcabadoUna.values());
        cbCepillado.getItems().setAll(MetodoCepillado.values());
        cbTipoCorte.getItems().setAll(TipoCorte.values());
        cbEnredos.getItems().setAll(NivelEnredos.values());
        cbAccesorio.getItems().setAll(Accesorio.values());
        cbAccesorio.setValue(Accesorio.NINGUNO);

        // Al elegir un tutor, el combo de mascotas muestra solo las suyas
        cbTutor.valueProperty().addListener((obs, anterior, tutor) -> cargarMascotasDe(tutor));

        onCambiarTipo();
        onCambiarNuevoTutor();
        onCambiarNuevaMascota();
    }

    /**
     * Lo llama MainController después de cargar el FXML.
     * @param orden null para registrar una nueva; una orden existente para editarla.
     */
    public void setDatos(PetGlowRepository repository, OrdenAtencion orden) {
        this.repository = repository;
        this.ordenOriginal = orden;
        cbTutor.getItems().setAll(repository.listarTutores());

        try {
            txtCodigoTutor.setText(repository.siguienteCodigoTutor());
            if (orden == null) {
                lblTitulo.setText("Nueva orden");
                txtCodigo.setText(repository.siguienteCodigoOrden());
            } else {
                lblTitulo.setText("Editar orden " + orden.getCodigo());
                cargarOrden(orden);
            }
        } catch (SQLException e) {
            mostrarError("Error al consultar la base de datos: " + e.getMessage());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    // ======================= Reacciones del formulario =======================

    /** RF6: solo se habilita el panel del tipo elegido. */
    @FXML
    private void onCambiarTipo() {
        String tipo = cbTipo.getValue();
        panelBano.setDisable(!BANO.equals(tipo));
        panelLimpieza.setDisable(!LIMPIEZA.equals(tipo));
        panelCorte.setDisable(!CORTE.equals(tipo));
    }

    /** Registrar un tutor nuevo: se oculta el combo y se habilitan sus campos. */
    @FXML
    private void onCambiarNuevoTutor() {
        boolean nuevo = chkNuevoTutor.isSelected();
        cbTutor.setDisable(nuevo);
        panelNuevoTutor.setDisable(!nuevo);

        // Un tutor nuevo todavía no tiene mascotas: la mascota también debe ser nueva
        if (nuevo) {
            chkNuevaMascota.setSelected(true);
        }
        chkNuevaMascota.setDisable(nuevo);
        onCambiarNuevaMascota();
    }

    @FXML
    private void onCambiarNuevaMascota() {
        boolean nueva = chkNuevaMascota.isSelected();
        cbMascota.setDisable(nueva);
        panelNuevaMascota.setDisable(!nueva);
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ======================= Guardar =======================

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            // 1. Se arman TODOS los objetos primero: si algún dato es inválido,
            //    el modelo lanza la excepción antes de guardar nada en la BD.
            if (cbTipo.getValue() == null) {
                throw new IllegalArgumentException("Tipo de servicio: debe seleccionar una opción.");
            }
            Tutor tutor = obtenerTutor();
            Mascota mascota = obtenerMascota(tutor);
            OrdenAtencion orden = crearOrden(txtCodigo.getText(), mascota);

            // 2. Recién ahora se guarda, en orden: tutor -> mascota -> orden
            if (chkNuevoTutor.isSelected()) {
                repository.agregarTutor(tutor);
            }
            if (chkNuevaMascota.isSelected()) {
                repository.agregarMascota(mascota);
            }
            if (ordenOriginal == null) {
                repository.agregarOrden(orden);                   // RF1
            } else {
                repository.editarOrden(ordenOriginal, orden);     // RF4
            }

            guardado = true;
            cerrar();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());          // mensaje del modelo: dice qué corregir (C7)
        } catch (SQLException e) {
            mostrarError("Error al guardar en la base de datos: " + e.getMessage());
        }
    }

    private Tutor obtenerTutor() {
        if (chkNuevoTutor.isSelected()) {
            if (repository.buscarTutor(txtCodigoTutor.getText().trim()) != null) {
                throw new IllegalArgumentException("Código de tutor: ya existe un tutor con ese código.");
            }
            return new Tutor(txtCodigoTutor.getText(), txtNombreTutor.getText(), txtTelefono.getText());
        }
        if (cbTutor.getValue() == null) {
            throw new IllegalArgumentException("Tutor: debe seleccionar un tutor o registrar uno nuevo.");
        }
        return cbTutor.getValue();
    }

    private Mascota obtenerMascota(Tutor tutor) {
        if (chkNuevaMascota.isSelected()) {
            int edad = leerEntero(txtEdad, "Edad");
            return new Mascota(txtNombreMascota.getText(), txtRaza.getText(), cbTamano.getValue(),
                    edad, txtCondicion.getText(), chkCuidado.isSelected(), tutor);
        }
        if (cbMascota.getValue() == null) {
            throw new IllegalArgumentException("Mascota: debe seleccionar una mascota o registrar una nueva.");
        }
        return cbMascota.getValue();
    }

    /** Crea el objeto de la subclase que corresponde al tipo elegido (polimorfismo). */
    private OrdenAtencion crearOrden(String codigo, Mascota mascota) {
        switch (cbTipo.getValue()) {
            case BANO:
                return new Bano(codigo, mascota, cbShampoo.getValue(), cbSecado.getValue(),
                        chkPerfume.isSelected(), chkDeslanado.isSelected());
            case LIMPIEZA:
                return new Limpieza(codigo, mascota, cbAcabado.getValue(), cbCepillado.getValue(),
                        chkOidos.isSelected(), chkLagrimales.isSelected());
            default:
                int largo = leerEntero(txtLargo, "Largo del pelo");
                return new Corte(codigo, mascota, cbTipoCorte.getValue(), cbEnredos.getValue(),
                        largo, cbAccesorio.getValue());
        }
    }

    /** Convierte el texto a número; si no es un entero, avisa qué campo corregir. */
    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + ": no puede estar vacío.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombreCampo + ": debe ser un número entero.");
        }
    }

    // ======================= Edición (RF4) =======================

    /** Carga en el formulario los datos de la orden que se edita. */
    private void cargarOrden(OrdenAtencion orden) {
        // El código y el tipo no se pueden modificar
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        cbTipo.setValue(orden.getTipo());
        cbTipo.setDisable(true);

        // Al editar solo se eligen tutor y mascota existentes
        chkNuevoTutor.setDisable(true);
        chkNuevaMascota.setDisable(true);
        cbTutor.setValue(orden.getMascota().getTutor());     // esto también carga sus mascotas
        cbMascota.setValue(orden.getMascota());

        if (orden instanceof Bano b) {
            cbShampoo.setValue(b.getTipoShampoo());
            cbSecado.setValue(b.getTipoSecado());
            chkPerfume.setSelected(b.isIncluyePerfume());
            chkDeslanado.setSelected(b.isIncluyeDeslanado());
        } else if (orden instanceof Limpieza l) {
            cbAcabado.setValue(l.getAcabadoUna());
            cbCepillado.setValue(l.getMetodoCepillado());
            chkOidos.setSelected(l.isLimpiezaOidos());
            chkLagrimales.setSelected(l.isLimpiezaLagrimales());
        } else if (orden instanceof Corte c) {
            cbTipoCorte.setValue(c.getTipoCorte());
            cbEnredos.setValue(c.getNivelEnredos());
            txtLargo.setText(String.valueOf(c.getLargoPeloCm()));
            cbAccesorio.setValue(c.getAccesorio());
        }
        onCambiarTipo();
    }

    // ======================= Apoyo =======================

    private void cargarMascotasDe(Tutor tutor) {
        cbMascota.getItems().clear();
        if (tutor != null && repository != null) {
            cbMascota.getItems().setAll(repository.mascotasDe(tutor));
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }

    private void cerrar() {
        Stage ventana = (Stage) lblTitulo.getScene().getWindow();
        ventana.close();
    }
}