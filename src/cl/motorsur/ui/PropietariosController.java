package cl.motorsur.ui;

import cl.motorsur.dao.PropietarioDAO;
import cl.motorsur.dao.PropietarioDAOImpl;
import cl.motorsur.model.ResumenPropietario;
import java.sql.SQLException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Vista secundaria: listado de propietarios con su cantidad de vehículos. */
public class PropietariosController {
    @FXML private TableView<ResumenPropietario> tabla;
    @FXML private TableColumn<ResumenPropietario, String> colRut, colNombre, colTelefono, colVehiculos;

    private final PropietarioDAO dao = new PropietarioDAOImpl();
    .
    @FXML
    private void initialize() {
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().propietario().rut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().propietario().nombre()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().propietario().telefono()));
        colVehiculos.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().vehiculos())));
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.resumen()));
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void cerrar() {
        Navegador.cerrar(tabla);
    }
}
