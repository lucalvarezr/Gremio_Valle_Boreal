package org.example.GremioValleBoreal.Controller;

import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.example.GremioValleBoreal.bbdd.PersistenciaException;
import org.example.GremioValleBoreal.DAO.AventureroDAO;
import org.example.GremioValleBoreal.DAO.AventureroDAOImpl;
import org.example.GremioValleBoreal.DAO.EquipoDAO;
import org.example.GremioValleBoreal.DAO.EquipoDAOImpl;
import org.example.GremioValleBoreal.Model.Aventurero;
import org.example.GremioValleBoreal.Model.Equipo;
import org.example.GremioValleBoreal.Model.Mercenario;
import org.example.GremioValleBoreal.Model.Soporte;
import org.example.GremioValleBoreal.Model.Vanguardia;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class AventurerosController {

    private final AventureroDAO dao = new AventureroDAOImpl();
    private final EquipoDAO equipoDAO = new EquipoDAOImpl();

    private static final String ESTILO_ERROR = "-fx-border-color: #d32f2f; -fx-border-width: 2;";

    private final List<Aventurero> cacheAventureros = new ArrayList<>();

    @FXML
    private ComboBox<String> cmbTipo, cmbAfinidad, cmbArma, cmbArmadura, cmbEnfoque, cmbFiltroTipo;

    @FXML
    private ComboBox<Equipo> cmbEquipo;

    @FXML
    private TextField txtCodigo, txtNombre, txtBuscar;

    @FXML
    private Spinner<Integer> spnNivel, spnVida, spnAtaque, spnAguante, spnMana;

    @FXML
    private DatePicker dpFechaReclutamiento;

    @FXML
    private Button btnCrear, btnEditar, btnAvanzarEstado, btnEliminar, btnLimpiar, btnFiltrar, btnNuevoEquipo;

    @FXML
    private Label lblMensaje;

    @FXML
    private TableView<Aventurero> tblAventureros;

    @FXML
    private TableColumn<Aventurero, Integer> colId, colNivel, colVida;

    @FXML
    private TableColumn<Aventurero, String> colTipo, colCodigo, colNombre, colAfinidad,
            colEstado, colEquipo, colDetalle, colTarifa;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll(Mercenario.TIPO, Vanguardia.TIPO, Soporte.TIPO);
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> habilitarSegunTipo());

        cmbFiltroTipo.getItems().addAll("Todos", Mercenario.TIPO, Vanguardia.TIPO, Soporte.TIPO);
        cmbFiltroTipo.setValue("Todos");

        cmbAfinidad.getItems().addAll("Fuego", "Agua", "Planta", "Rayo", "Neutro");
        cmbArma.getItems().addAll("Espada grande", "Pistola", "Hacha");
        cmbArmadura.getItems().addAll("Ligera", "Media", "Pesada");
        cmbEnfoque.getItems().addAll("Daño", "Curacion", "Mixto");

        spnNivel.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1));
        spnVida.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(50, 2000, 100));
        spnAtaque.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 50));
        spnAguante.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 50));
        spnMana.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 500, 100));

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNivel.setCellValueFactory(new PropertyValueFactory<>("nivel"));
        colVida.setCellValueFactory(new PropertyValueFactory<>("puntosVida"));
        colAfinidad.setCellValueFactory(new PropertyValueFactory<>("afinidadElemental"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colEquipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEquipo()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(formatearDetalle(c.getValue())));
        colTarifa.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", c.getValue().calcularTarifaContratacion())));
        tblAventureros.setPlaceholder(new Label("No hay aventureros registrados."));

        tblAventureros.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarEnFormulario(actual);
            }
        });

        btnCrear.setOnAction(event -> guardarAventurero());
        btnEditar.setOnAction(event -> modificarAventurero());
        btnAvanzarEstado.setOnAction(event -> avanzarEstadoAventurero());
        btnEliminar.setOnAction(event -> eliminarAventurero());
        btnLimpiar.setOnAction(event -> limpiarCampos());
        btnFiltrar.setOnAction(event -> aplicarFiltro());
        btnNuevoEquipo.setOnAction(event -> crearEquipo());

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        cargarEquipos();
        limpiarCampos();
        listarAventureros();
    }



    private void cargarEquipos() {
        try {
            List<Equipo> equipos = equipoDAO.obtenerTodos();
            cmbEquipo.setItems(FXCollections.observableArrayList(equipos));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar equipos: " + e.getMessage());
        }
    }

    private void crearEquipo() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nuevo equipo");
        dialogo.setHeaderText("Registrar un equipo nuevo");
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField txtNombreEquipo = new TextField();
        TextField txtMision = new TextField();
        ComboBox<String> cmbRango = new ComboBox<>();
        cmbRango.getItems().addAll("D", "C", "B", "A", "S");

        GridPane grilla = new GridPane();
        grilla.setHgap(10);
        grilla.setVgap(10);
        grilla.addRow(0, new Label("Nombre:"), txtNombreEquipo);
        grilla.addRow(1, new Label("Misión asignada:"), txtMision);
        grilla.addRow(2, new Label("Rango (D a S):"), cmbRango);
        dialogo.getDialogPane().setContent(grilla);

        Optional<ButtonType> respuesta = dialogo.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            Equipo nuevo = new Equipo(txtNombreEquipo.getText(), txtMision.getText(), cmbRango.getValue());
            equipoDAO.insertar(nuevo);       // INSERT en MySQL (deja el id generado en "nuevo")
            cargarEquipos();                 // se vuelve a leer el ComboBox
            for (Equipo eq : cmbEquipo.getItems()) {
                if (eq.getId() == nuevo.getId()) {
                    cmbEquipo.setValue(eq);
                    break;
                }
            }
            mostrarExito("Equipo " + nuevo.getNombre() + " registrado correctamente.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void listarAventureros() {
        try {
            cacheAventureros.clear();
            cacheAventureros.addAll(dao.obtenerTodos());
            aplicarFiltro();
        } catch (PersistenciaException e) {
            tblAventureros.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoFiltro = cmbFiltroTipo.getValue();

        List<Aventurero> filtrados = new ArrayList<>();
        for (Aventurero a : cacheAventureros) {
            boolean coincideTipo = (tipoFiltro == null || "Todos".equals(tipoFiltro) || tipoFiltro.equals(a.getTipo()));
            boolean coincideTexto = texto.isEmpty()
                    || a.getCodigo().toLowerCase().contains(texto)
                    || a.getNombre().toLowerCase().contains(texto);
            if (coincideTipo && coincideTexto) {
                filtrados.add(a);
            }
        }
        ObservableList<Aventurero> lista = FXCollections.observableArrayList(filtrados);
        tblAventureros.setItems(lista);
    }

    private void guardarAventurero() {
        if (!validarFormulario(false)) {
            return;
        }
        if (tblAventureros.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay un aventurero seleccionado: use EDITAR, o LIMPIAR para registrar uno nuevo.");
            return;
        }
        try {
            Aventurero aventurero = crearDesdeFormulario();
            dao.insertar(aventurero);
            listarAventureros();
            limpiarCampos();
            mostrarExito(aventurero.getNombre() + " registrado correctamente.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void modificarAventurero() {
        Aventurero seleccionado = tblAventureros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el aventurero que desea editar.");
            return;
        }
        if (Aventurero.ESTADO_EN_RECUPERACION.equals(seleccionado.getEstado())) {
            mostrarError("Regla R1: no se puede editar un aventurero en estado En recuperación.");
            return;
        }
        if (!validarFormulario(true)) {
            return;
        }
        try {
            Aventurero editado = crearDesdeFormularioEdicion(seleccionado);
            editado.setId(seleccionado.getId());
            editado.setEstado(seleccionado.getEstado());
            dao.actualizar(editado);
            listarAventureros();
            limpiarCampos();
            mostrarExito(editado.getNombre() + " actualizado correctamente.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private void avanzarEstadoAventurero() {
        Aventurero seleccionado = tblAventureros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el aventurero al que desea avanzar de estado.");
            return;
        }
        if (Aventurero.ESTADO_EN_RECUPERACION.equals(seleccionado.getEstado())) {
            mostrarError("Regla R1: el aventurero ya está en el último estado (En recuperación).");
            return;
        }
        try {
            dao.avanzarEstado(seleccionado.getId());
            listarAventureros();
            limpiarCampos();
            mostrarExito("Estado avanzado para " + seleccionado.getNombre() + ".");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarAventurero() {
        Aventurero seleccionado = tblAventureros.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione en la tabla el aventurero que desea eliminar.");
            return;
        }
        if (Aventurero.ESTADO_EN_RECUPERACION.equals(seleccionado.getEstado())) {
            mostrarError("Regla R1: no se puede eliminar un aventurero en estado En recuperación.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar a " + seleccionado.getNombre() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getId());
            listarAventureros();
            limpiarCampos();
            mostrarExito(seleccionado.getNombre() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }



    private Aventurero crearDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        int nivel = spnNivel.getValue();
        int vida = spnVida.getValue();
        String afinidad = cmbAfinidad.getValue();
        LocalDate fecha = dpFechaReclutamiento.getValue();
        Equipo equipo = cmbEquipo.getValue();

        if (Mercenario.TIPO.equals(tipo)) {
            return new Mercenario(codigo, nombre, nivel, vida, afinidad, fecha, equipo,
                    spnAtaque.getValue(), cmbArma.getValue());
        }
        if (Vanguardia.TIPO.equals(tipo)) {
            return new Vanguardia(codigo, nombre, nivel, vida, afinidad, fecha, equipo,
                    spnAguante.getValue(), cmbArmadura.getValue());
        }
        return new Soporte(codigo, nombre, nivel, vida, afinidad, fecha, equipo,
                spnMana.getValue(), cmbEnfoque.getValue());
    }

    private Aventurero crearDesdeFormularioEdicion(Aventurero original) {
        String tipo = original.getTipo();
        String codigo = original.getCodigo();
        String nombre = txtNombre.getText();
        int nivel = spnNivel.getValue();
        int vida = spnVida.getValue();
        String afinidad = cmbAfinidad.getValue();
        LocalDate fecha = dpFechaReclutamiento.getValue();
        Equipo equipo = cmbEquipo.getValue();

        if (Mercenario.TIPO.equals(tipo)) {
            return new Mercenario(codigo, nombre, nivel, vida, afinidad, fecha, equipo,
                    spnAtaque.getValue(), cmbArma.getValue());
        }
        if (Vanguardia.TIPO.equals(tipo)) {
            return new Vanguardia(codigo, nombre, nivel, vida, afinidad, fecha, equipo,
                    spnAguante.getValue(), cmbArmadura.getValue());
        }
        return new Soporte(codigo, nombre, nivel, vida, afinidad, fecha, equipo,
                spnMana.getValue(), cmbEnfoque.getValue());
    }

    private void cargarEnFormulario(Aventurero aventurero) {
        limpiarErrores();
        cmbTipo.setValue(aventurero.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(aventurero.getCodigo());
        txtCodigo.setEditable(false);
        txtNombre.setText(aventurero.getNombre());
        spnNivel.getValueFactory().setValue(aventurero.getNivel());
        spnVida.getValueFactory().setValue(aventurero.getPuntosVida());
        cmbAfinidad.setValue(aventurero.getAfinidadElemental());
        dpFechaReclutamiento.setValue(aventurero.getFechaReclutamiento());

        for (Equipo eq : cmbEquipo.getItems()) {
            if (eq.getId() == aventurero.getEquipo().getId()) {
                cmbEquipo.setValue(eq);
                break;
            }
        }

        habilitarSegunTipo();
        if (aventurero instanceof Mercenario) {
            Mercenario m = (Mercenario) aventurero;
            spnAtaque.getValueFactory().setValue(m.getAtaque());
            cmbArma.setValue(m.getArma());
        } else if (aventurero instanceof Vanguardia) {
            Vanguardia v = (Vanguardia) aventurero;
            spnAguante.getValueFactory().setValue(v.getAguante());
            cmbArmadura.setValue(v.getArmadura());
        } else if (aventurero instanceof Soporte) {
            Soporte s = (Soporte) aventurero;
            spnMana.getValueFactory().setValue(s.getMana());
            cmbEnfoque.setValue(s.getEnfoque());
        }

        mostrarInfo("Editando a " + aventurero.getNombre() + " (" + aventurero.getEstado() + ").");
    }

    private void habilitarSegunTipo() {
        String tipo = cmbTipo.getValue();
        boolean esMercenario = Mercenario.TIPO.equals(tipo);
        boolean esVanguardia = Vanguardia.TIPO.equals(tipo);
        boolean esSoporte = Soporte.TIPO.equals(tipo);

        spnAtaque.setDisable(!esMercenario);
        cmbArma.setDisable(!esMercenario);

        spnAguante.setDisable(!esVanguardia);
        cmbArmadura.setDisable(!esVanguardia);

        spnMana.setDisable(!esSoporte);
        cmbEnfoque.setDisable(!esSoporte);
    }

    private String formatearDetalle(Aventurero aventurero) {
        if (aventurero instanceof Mercenario) {
            Mercenario m = (Mercenario) aventurero;
            return "ATQ " + m.getAtaque() + " · " + m.getArma();
        }
        if (aventurero instanceof Vanguardia) {
            Vanguardia v = (Vanguardia) aventurero;
            return "AGU " + v.getAguante() + " · " + v.getArmadura();
        }
        if (aventurero instanceof Soporte) {
            Soporte s = (Soporte) aventurero;
            return "MAN " + s.getMana() + " · " + s.getEnfoque();
        }
        return "";
    }

    private boolean validarFormulario(boolean esEdicion) {
        limpiarErrores();
        if (cmbTipo.getValue() == null) {
            return error(cmbTipo, "Tipo: seleccione Mercenario, Vanguardia o Soporte.");
        }
        if (!esEdicion) {
            if (txtCodigo.getText() == null || txtCodigo.getText().isBlank()) {
                return error(txtCodigo, "Código: es un campo obligatorio.");
            }
            if (!txtCodigo.getText().trim().toUpperCase().matches("^(MER|VAN|SUP)-\\d{4}$")) {
                return error(txtCodigo, "Código: use el formato MER-0000, VAN-0000 o SUP-0000.");
            }
        }
        if (txtNombre.getText() == null || txtNombre.getText().isBlank()) {
            return error(txtNombre, "Nombre: es un campo obligatorio.");
        }
        if (cmbAfinidad.getValue() == null) {
            return error(cmbAfinidad, "Afinidad elemental: seleccione una opción.");
        }
        if (dpFechaReclutamiento.getValue() == null) {
            return error(dpFechaReclutamiento, "Fecha de reclutamiento: es obligatoria.");
        }
        if (cmbEquipo.getValue() == null) {
            return error(cmbEquipo, "Equipo: seleccione un equipo.");
        }
        if (Mercenario.TIPO.equals(cmbTipo.getValue()) && cmbArma.getValue() == null) {
            return error(cmbArma, "Arma: seleccione un arma para Mercenario.");
        }
        if (Vanguardia.TIPO.equals(cmbTipo.getValue()) && cmbArmadura.getValue() == null) {
            return error(cmbArmadura, "Armadura: seleccione una armadura para Vanguardia.");
        }
        if (Soporte.TIPO.equals(cmbTipo.getValue()) && cmbEnfoque.getValue() == null) {
            return error(cmbEnfoque, "Enfoque: seleccione un enfoque para Soporte.");
        }
        return true;
    }

    private boolean error(Control campo, String mensaje) {
        campo.setStyle(ESTILO_ERROR);
        mostrarError(mensaje);
        campo.requestFocus();
        return false;
    }

    private void limpiarErrores() {
        Control[] campos = {
                cmbTipo, txtCodigo, txtNombre, cmbAfinidad, dpFechaReclutamiento,
                cmbEquipo, cmbArma, cmbArmadura, cmbEnfoque
        };
        for (Control campo : campos) {
            campo.setStyle("");
        }
    }

    private void limpiarCampos() {
        tblAventureros.getSelectionModel().clearSelection();
        limpiarErrores();
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtCodigo.setEditable(true);
        txtCodigo.clear();
        txtNombre.clear();
        spnNivel.getValueFactory().setValue(1);
        spnVida.getValueFactory().setValue(100);
        cmbAfinidad.setValue(null);
        dpFechaReclutamiento.setValue(LocalDate.now());
        if (!cmbEquipo.getItems().isEmpty()) {
            cmbEquipo.setValue(cmbEquipo.getItems().get(0));
        } else {
            cmbEquipo.setValue(null);
        }
        spnAtaque.getValueFactory().setValue(50);
        cmbArma.setValue(null);
        spnAguante.getValueFactory().setValue(50);
        cmbArmadura.setValue(null);
        spnMana.getValueFactory().setValue(100);
        cmbEnfoque.setValue(null);
        habilitarSegunTipo();
        mostrarInfo("Formulario listo para registrar un aventurero nuevo.");
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1e4620; -fx-background-color: #eef5ec; -fx-padding: 6 10;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1f3a56; -fx-background-color: #eef3f8; -fx-padding: 6 10;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #8a1f1f; -fx-background-color: #fbeeee; -fx-padding: 6 10;");
        lblMensaje.setText(mensaje);
    }
}
