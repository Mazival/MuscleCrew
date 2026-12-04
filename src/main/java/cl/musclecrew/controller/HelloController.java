package cl.musclecrew.controller;

import cl.musclecrew.model.*;
import cl.musclecrew.repository.SocioRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import cl.musclecrew.repository.MembresiaRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public class HelloController {

    private final MembresiaRepository membresiaRepo = new MembresiaRepository();
    private final SocioRepository socioRepo = new SocioRepository();
    private final ObservableList<Membresia> todasLasMembresias = FXCollections.observableArrayList();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private CheckBox chkNuevoSocio;
    @FXML private ComboBox<Socio> cbSociosExistentes;
    @FXML private TextField txtRutSocio;
    @FXML private TextField txtNombreSocio;
    @FXML private TextField txtTelefonoSocio;
    @FXML private TextField txtCorreoSocio;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtFechaInicio;
    @FXML private TextField txtDuracionMeses;
    @FXML private ComboBox<String> cbHorarioAcceso;
    @FXML private CheckBox chkEvaluacionFisica;
    @FXML private TextField txtClasesSemanales;
    @FXML private ComboBox<String> cbDisciplina;
    @FXML private TextField txtSesionesMensuales;
    @FXML private ComboBox<String> cbObjetivo;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TableView<Membresia> tabla;
    @FXML private TableColumn<Membresia, String> colCodigo;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, String> colSocio;
    @FXML private TableColumn<Membresia, Integer> colDuracion;
    @FXML private TableColumn<Membresia, String> colCosto;
    @FXML private Label lblMensaje;

    /** Registro actualmente en edición; null si se está creando uno nuevo. */
    private Membresia enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Sala.TIPO, Clases.TIPO, Personalizada.TIPO));
        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", Sala.TIPO, Clases.TIPO, Personalizada.TIPO));
        cbFiltroTipo.setValue("Todos");

        cbHorarioAcceso.setItems(FXCollections.observableArrayList(Sala.HORARIOS_VALIDOS));
        cbDisciplina.setItems(FXCollections.observableArrayList(Clases.DISCIPLINAS_VALIDAS));
        cbObjetivo.setItems(FXCollections.observableArrayList(Personalizada.OBJETIVOS_VALIDOS));

        cbTipo.valueProperty().addListener((obs, ant, act) -> actualizarCamposPorTipo());
        chkNuevoSocio.selectedProperty().addListener((obs, ant, act) -> actualizarModoSocio());
        cbSociosExistentes.valueProperty().addListener((obs, ant, socioSel) -> {
            if (!chkNuevoSocio.isSelected() && socioSel != null) {
                txtRutSocio.setText(socioSel.getRut());
                txtNombreSocio.setText(socioSel.getNombreCompleto());
                txtTelefonoSocio.setText(socioSel.getTelefono());
                txtCorreoSocio.setText(socioSel.getCorreo());
            }
        });

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoMembresia()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().toString()));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracionMeses()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearMoneda(c.getValue().calcularCostoMensual())));

        tabla.setPlaceholder(new Label("No hay membresías para mostrar."));

        txtBuscar.textProperty().addListener((obs, ant, act) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, ant, act) -> aplicarFiltros());

        cargarSocios();
        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Membresia membresia;
        try {
            membresia = construirDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                membresiaRepo.insertar(membresia);
                cargarSocios();
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(membresia) + " registrada correctamente.");
            } else {
                membresiaRepo.actualizar(membresia);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(membresia) + " actualizada correctamente.");
            }
        } catch (IllegalArgumentException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Membresia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una membresía de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipoMembresia());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigo());
        txtCodigo.setDisable(true);

        txtFechaInicio.setText(String.valueOf(seleccionada.getFechaInicio()));
        txtDuracionMeses.setText(String.valueOf(seleccionada.getDuracionMeses()));
        chkNuevoSocio.setSelected(false);
        chkNuevoSocio.setDisable(true);
        cbSociosExistentes.setDisable(true);
        Socio s = seleccionada.getSocio();
        txtRutSocio.setText(s.getRut());
        txtNombreSocio.setText(s.getNombreCompleto());
        txtTelefonoSocio.setText(s.getTelefono());
        txtCorreoSocio.setText(s.getCorreo());

        if (seleccionada instanceof Sala sala) {
            cbHorarioAcceso.setValue(sala.getHorarioAcceso());
            chkEvaluacionFisica.setSelected(sala.isEvaluacionFisica());
        } else if (seleccionada instanceof Clases clases) {
            txtClasesSemanales.setText(String.valueOf(clases.getClasesSemanales()));
            cbDisciplina.setValue(clases.getDisciplinaPrincipal());
        } else if (seleccionada instanceof Personalizada pers) {
            txtSesionesMensuales.setText(String.valueOf(pers.getSesionesMensuales()));
            cbObjetivo.setValue(pers.getObjetivoEntrenamiento());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando " + describir(seleccionada) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Membresia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una membresía de la tabla para eliminar.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Eliminar membresía " + seleccionada.getCodigo() + "?");
        alerta.setContentText("Socio: " + seleccionada.getSocio().getNombreCompleto()
                + " Plan: " + seleccionada.getTipoMembresia());

        Optional<ButtonType> res = alerta.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                membresiaRepo.eliminar(seleccionada.getCodigo());
                if (enEdicion != null && enEdicion.getCodigo().equals(seleccionada.getCodigo())) {
                    limpiarFormulario();
                }
                cargarTabla();
                mostrarExito(describir(seleccionada) + " eliminada correctamente.");
            } catch (SQLException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        cbFiltroTipo.setValue("Todos");
    }

    private Membresia construirDesdeFormulario() {
        Socio socio;
        if (enEdicion != null) {
            socio = enEdicion.getSocio();
        } else if (chkNuevoSocio.isSelected()) {
            socio = new Socio(
                    txtRutSocio.getText(),
                    txtNombreSocio.getText(),
                    txtTelefonoSocio.getText(),
                    txtCorreoSocio.getText()
            );
        } else {
            socio = cbSociosExistentes.getValue();
            if (socio == null) {
                throw new IllegalArgumentException("Selecciona un socio existente o marca 'Registrar socio nuevo'.");
            }
        }

        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de membresía.");
        }

        String codigo = txtCodigo.getText();
        int fechaInicio = leerEntero(txtFechaInicio.getText(),"La Fecha debe ser mayor a 1");
        int duracion = leerEntero(txtDuracionMeses.getText(), "Duración: debe ser un número entero entre 1 y 12.");

        Membresia membresia;
        if (Sala.TIPO.equals(tipo)) {
            membresia = new Sala(
                    codigo, fechaInicio, duracion, socio,
                    cbHorarioAcceso.getValue(),
                    chkEvaluacionFisica.isSelected()
            );
        } else if (Clases.TIPO.equals(tipo)) {
            int clases = leerEntero(txtClasesSemanales.getText(), "Clases semanales: debe ser un número entero entre 2 y 7.");
            membresia = new Clases(
                    codigo, fechaInicio, duracion, socio,
                    clases,
                    cbDisciplina.getValue()
            );
        } else {
            int sesiones = leerEntero(txtSesionesMensuales.getText(), "Sesiones mensuales: debe ser un número entero entre 4 y 20.");
            membresia = new Personalizada(
                    codigo, fechaInicio, duracion, socio,
                    sesiones,
                    cbObjetivo.getValue()
            );
        }

        return membresia;
    }

    private void cargarSocios() {
        try {
            cbSociosExistentes.setItems(FXCollections.observableArrayList(socioRepo.obtenerTodos()));
        } catch (SQLException e) {
            mostrarError("Error al cargar socios: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            todasLasMembresias.setAll(membresiaRepo.obtenerTodos());
            aplicarFiltros();
        } catch (SQLException e) {
            todasLasMembresias.clear();
            tabla.getItems().clear();
            mostrarError("Error al leer la base de datos: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cbFiltroTipo.getValue();

        List<Membresia> filtradas = todasLasMembresias.stream()
                .filter(m -> {
                    boolean coincideTexto = texto.isEmpty()
                            || m.getCodigo().toLowerCase().contains(texto)
                            || m.getSocio().getRut().toLowerCase().contains(texto)
                            || m.getSocio().getNombreCompleto().toLowerCase().contains(texto);
                    boolean coincideTipo = tipoSeleccionado == null
                            || "Todos".equals(tipoSeleccionado)
                            || m.getTipoMembresia().equals(tipoSeleccionado);
                    return coincideTexto && coincideTipo;
                })
                .collect(Collectors.toList());

        tabla.setItems(FXCollections.observableArrayList(filtradas));

    }


    private int leerEntero(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        boolean esSala = Sala.TIPO.equals(tipo);
        boolean esClases = Clases.TIPO.equals(tipo);
        boolean esPers = Personalizada.TIPO.equals(tipo);

        cbHorarioAcceso.setDisable(!esSala);
        chkEvaluacionFisica.setDisable(!esSala);

        txtClasesSemanales.setDisable(!esClases);
        cbDisciplina.setDisable(!esClases);

        txtSesionesMensuales.setDisable(!esPers);
        cbObjetivo.setDisable(!esPers);
    }

    private void actualizarModoSocio() {
        if (enEdicion != null) return;
        boolean nuevo = chkNuevoSocio.isSelected();
        cbSociosExistentes.setDisable(nuevo);
        txtRutSocio.setDisable(!nuevo);
        txtNombreSocio.setDisable(!nuevo);
        txtTelefonoSocio.setDisable(!nuevo);
        txtCorreoSocio.setDisable(!nuevo);
        if (nuevo) {
            cbSociosExistentes.setValue(null);
            txtRutSocio.clear();
            txtNombreSocio.clear();
            txtTelefonoSocio.clear();
            txtCorreoSocio.clear();
        }
    }

    private void limpiarFormulario() {
        enEdicion = null;

        chkNuevoSocio.setDisable(false);
        chkNuevoSocio.setSelected(false);
        cbSociosExistentes.setDisable(false);
        cbSociosExistentes.setValue(null);
        txtRutSocio.clear();
        txtNombreSocio.clear();
        txtTelefonoSocio.clear();
        txtCorreoSocio.clear();
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtFechaInicio.clear();
        txtDuracionMeses.clear();
        cbHorarioAcceso.setValue(null);
        chkEvaluacionFisica.setSelected(false);
        txtClasesSemanales.clear();
        cbDisciplina.setValue(null);
        txtSesionesMensuales.clear();
        cbObjetivo.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);

        actualizarModoSocio();
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Membresia m) {
        return m.getCodigo() + " (" + m.getTipoMembresia() + ")";
    }

    private String formatearMoneda(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String claseCss) {
        lblMensaje.getStyleClass().setAll(claseCss);
        lblMensaje.setText(mensaje);
    }
}

