package cl.motorsur.ui;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Abre las vistas secundarias (ventanas modales) y entrega su controlador. */
final class Navegador {
    private Navegador() { }
    .
    static <C> C abrir(String fxml, String titulo, Window dueno) throws IOException {
        FXMLLoader cargador = new FXMLLoader(Navegador.class.getResource(fxml));
        Parent raiz = cargador.load();
        Stage ventana = new Stage();
        ventana.initOwner(dueno);
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(titulo);
        ventana.setScene(new Scene(raiz));
        C controlador = cargador.getController();
        ventana.show();
        return controlador;
    }

    static void cerrar(Parent nodo) {
        nodo.getScene().getWindow().hide();
    }
}
