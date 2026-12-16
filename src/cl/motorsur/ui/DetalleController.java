package cl.motorsur.ui;

import cl.motorsur.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Vista secundaria: ficha completa de un vehículo. */
public class DetalleController {
    @FXML private Label titulo, lblTipo, lblAnioKm, lblEstado, lblPropietario, lblContacto,
            nomEsp1, lblEsp1, nomEsp2, lblEsp2, lblCosto;

    public void mostrar(Vehiculo v) {
        Propietario p = v.getPropietario();
        titulo.setText(v.getPatente() + " — " + v.getMarca() + " " + v.getModelo());
        lblTipo.setText(v.getTipo());
        lblAnioKm.setText(v.getAnio() + " / " + String.format("%,d km", v.getKilometraje()));
        lblEstado.setText(v.getNombreEstado());
        lblPropietario.setText(p.nombre());
        lblContacto.setText(p.rut() + " / " + p.telefono());
        String[] nombres = switch (v.getTipo()) {
            case "AUTO" -> new String[]{"Puertas", "Combustible"};
            case "MOTOCICLETA" -> new String[]{"Cilindrada (cc)", "Tipo de uso"};
            default -> new String[]{"Carga (ton)", "Ejes"};
        };
        Object[] datos = v.datosEspecificos();
        nomEsp1.setText(nombres[0]);
        lblEsp1.setText(String.valueOf(datos[0]));
        nomEsp2.setText(nombres[1]);
        lblEsp2.setText(String.valueOf(datos[1]));
        lblCosto.setText(String.format("$%,d", v.calcularCosto()));
    }
    .
    @FXML
    private void cerrar() {
        Navegador.cerrar(titulo);
    }
}
