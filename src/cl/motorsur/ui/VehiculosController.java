package cl.motorsur.ui;

import cl.motorsur.dao.PropietarioDAO;
import cl.motorsur.dao.PropietarioDAOImpl;
import cl.motorsur.dao.VehiculoDAO;
import cl.motorsur.dao.VehiculoDAOImpl;
import cl.motorsur.model.*;
import cl.motorsur.service.Validador;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

/** Controlador de la vista principal (Vehiculos.fxml). Solo conoce las interfaces DAO. */
public class VehiculosController {
    private static final String TODOS = "TODOS";

    private final VehiculoDAO vehiculos = new VehiculoDAOImpl();
    private final PropietarioDAO propietarios = new PropietarioDAOImpl();

    @FXML private TextField buscar, patente, marca, modelo, anio, km, rut, nombre, telefono, dato1;
    @FXML private ComboBox<String> filtroTipo, tipo, estado, dato2;
    @FXML private Label etiqueta1, etiqueta2;
    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colPatente, colTipo, colMarca, colModelo, colPropietario,
            colEstado, colCosto;

    private interface Accion { void run() throws SQLException, IOException; }

    @FXML
    private void initialize() {
        filtroTipo.setItems(FXCollections.observableArrayList(TODOS, "AUTO", "MOTOCICLETA", "CAMION"));
        filtroTipo.setValue(TODOS);
        tipo.setItems(FXCollections.observableArrayList("AUTO", "MOTOCICLETA", "CAMION"));
        estado.setItems(FXCollections.observableArrayList(Vehiculo.ESTADOS));
        estado.getSelectionModel().selectFirst();

        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colPropietario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPropietario().nombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEstado()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty("$" + c.getValue().calcularCosto()));

        tipo.valueProperty().addListener((o, antes, ahora) -> etiquetar());
        tipo.getSelectionModel().selectFirst();
        tabla.getSelectionModel().selectedItemProperty().addListener((o, antes, v) -> { if (v != null) mostrar(v); });
        buscar.textProperty().addListener((o, antes, ahora) -> filtrar());
        filtroTipo.valueProperty().addListener((o, antes, ahora) -> filtrar());

        intentar(this::refrescar);
    }

    // ---- acciones de los botones -------------------------------------------------------------

    @FXML
    private void agregar() {
        intentar(() -> {
            Vehiculo v = leer();
            if (confirmarPropietario(v)) { vehiculos.insertar(v); limpiar(); }
            refrescar();
        });
    }

    @FXML
    private void actualizar() {
        intentar(() -> {
            exigirSeleccion();
            Vehiculo v = leer();
            if (confirmarPropietario(v)) { vehiculos.actualizar(v); limpiar(); }
            refrescar();
        });
    }

    @FXML
    private void eliminar() {
        intentar(() -> {
            exigirSeleccion();
            if (confirmar("Confirmar", "¿Eliminar " + patente.getText() + "?")) {
                vehiculos.eliminar(patente.getText());
                limpiar();
            }
            refrescar();
        });
    }

    @FXML
    private void limpiarFormulario() {
        limpiar();
    }

    // ---- vistas secundarias ------------------------------------------------------------------

    @FXML
    private void verDetalle() {
        intentar(() -> {
            Vehiculo v = tabla.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Selecciona un vehículo de la tabla.");
            DetalleController c = Navegador.abrir("/cl/motorsur/ui/DetalleVehiculo.fxml", "Detalle del vehículo", tabla.getScene().getWindow());
            c.mostrar(v);
        });
    }

    @FXML
    private void dobleClic(MouseEvent e) {
        if (e.getClickCount() == 2) verDetalle();
    }

    @FXML
    private void verPropietarios() {
        intentar(() -> Navegador.<PropietariosController>abrir("/cl/motorsur/ui/Propietarios.fxml", "Propietarios", tabla.getScene().getWindow()));
    }

    // ---- lógica interna ----------------------------------------------------------------------

    private void intentar(Accion a) {
        try {
            a.run();
        } catch (IllegalArgumentException e) {
            alerta(Alert.AlertType.WARNING, "Revisa los datos", e.getMessage());
        } catch (SQLException e) {
            alerta(Alert.AlertType.ERROR, "Error", e.getErrorCode() == 1062 ? "Esa patente ya está registrada." : e.getMessage());
        } catch (IOException e) {
            alerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir la ventana: " + e.getMessage());
        }
    }

    private void alerta(Alert.AlertType t, String titulo, String mensaje) {
        Alert a = new Alert(t, mensaje);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private boolean confirmar(String titulo, String mensaje) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        a.setTitle(titulo);
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void refrescar() throws SQLException {
        String t = filtroTipo.getValue();
        // Sobrecarga: con filtro de tipo se usa buscar(texto, tipo); sin filtro, buscar(texto).
        tabla.setItems(FXCollections.observableArrayList(
                TODOS.equals(t) ? vehiculos.buscar(buscar.getText()) : vehiculos.buscar(buscar.getText(), t)));
    }

    /** Al buscar se pierde la selección, así que el formulario en edición se limpia. */
    private void filtrar() {
        if (!patente.isEditable()) limpiar();
        intentar(this::refrescar);
    }

    /** Pide confirmación antes de sobrescribir los datos de un propietario existente. */
    private boolean confirmarPropietario(Vehiculo v) throws SQLException {
        Propietario nuevo = v.getPropietario();
        Optional<Propietario> actual = propietarios.buscarPorId(nuevo.rut());
        if (actual.isEmpty() || actual.get().equals(nuevo)) return true;
        Propietario a = actual.get();
        return confirmar("Confirmar propietario", "El RUT " + a.rut() + " está registrado como "
                + a.nombre() + " (" + a.telefono() + ").\n¿Reemplazar por "
                + nuevo.nombre() + " (" + nuevo.telefono() + ")?");
    }

    private void etiquetar() {
        int i = Math.max(tipo.getSelectionModel().getSelectedIndex(), 0);
        String[] e = switch (i) {
            case 0 -> new String[]{"Puertas (2-5)", "Combustible"};
            case 1 -> new String[]{"Cilindrada (50-2000)", "Tipo de uso"};
            default -> new String[]{"Carga en ton (máx. 45)", "Ejes"};
        };
        etiqueta1.setText(e[0]);
        etiqueta2.setText(e[1]);
        dato2.setItems(FXCollections.observableArrayList(switch (i) {
            case 0 -> new String[]{"Bencina", "Diésel", "Eléctrico"};
            case 1 -> new String[]{"Urbana", "Deportiva", "Todoterreno"};
            default -> new String[]{"2", "3", "4", "5", "6", "7", "8", "9"};
        }));
        dato2.getSelectionModel().selectFirst();
    }

    private Vehiculo leer() {
        String pat = Validador.texto(patente.getText().toUpperCase(), "(?=.{5,6}$)[A-Z]{2,4}\\d{2,4}",
                "Patente inválida (ej: ABCD12).");
        String ma = Validador.texto(marca.getText(), ".{1,60}", "Ingresa la marca.");
        String mo = Validador.texto(modelo.getText(), ".{1,60}", "Ingresa el modelo.");
        int a = Validador.entero(anio.getText(), 1980, 2026, "Año");
        int k = Validador.entero(km.getText(), 0, 999_999_999, "Kilometraje");
        int est = estado.getSelectionModel().getSelectedIndex() + 1;
        Propietario p = new Propietario(
                Validador.texto(rut.getText().toUpperCase(), "\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dK]", "RUT inválido."),
                Validador.texto(nombre.getText(), ".{2,120}", "Ingresa el nombre."),
                Validador.texto(telefono.getText(), "\\d{9}", "El teléfono debe tener 9 dígitos."));
        return switch (tipo.getSelectionModel().getSelectedIndex()) {
            case 0 -> new Auto(pat, ma, mo, a, k, est, p, Validador.entero(dato1.getText(), 2, 5, "Puertas"),
                    dato2.getValue());
            case 1 -> new Motocicleta(pat, ma, mo, a, k, est, p,
                    Validador.entero(dato1.getText(), 50, 2000, "Cilindrada"), dato2.getValue());
            default -> new Camion(pat, ma, mo, a, k, est, p, Validador.numero(dato1.getText(), 0.01, 45, "Carga"),
                    Integer.parseInt(dato2.getValue()));
        };
    }

    private void mostrar(Vehiculo v) {
        tipo.setValue(v.getTipo());
        tipo.setDisable(true);
        patente.setText(v.getPatente());
        patente.setEditable(false);
        marca.setText(v.getMarca());
        modelo.setText(v.getModelo());
        anio.setText("" + v.getAnio());
        km.setText("" + v.getKilometraje());
        estado.getSelectionModel().select(v.getIdEstado() - 1);
        rut.setText(v.getPropietario().rut());
        nombre.setText(v.getPropietario().nombre());
        telefono.setText(v.getPropietario().telefono());
        dato1.setText("" + v.datosEspecificos()[0]);
        dato2.setValue("" + v.datosEspecificos()[1]);
    }

    private void exigirSeleccion() {
        if (patente.isEditable()) throw new IllegalArgumentException("Selecciona un vehículo de la tabla.");
    }

    private void limpiar() {
        for (TextField t : new TextField[]{patente, marca, modelo, anio, km, rut, nombre, telefono, dato1})
            t.setText("");
        dato2.getSelectionModel().selectFirst();
        tabla.getSelectionModel().clearSelection();
        tipo.setDisable(false);
        patente.setEditable(true);
        estado.getSelectionModel().selectFirst();
    }.
}
