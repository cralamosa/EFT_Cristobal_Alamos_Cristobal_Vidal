package cl.motorsur;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage escenario) throws Exception {
        Parent raiz = FXMLLoader.load(getClass().getResource("/cl/motorsur/ui/Vehiculos.fxml"));
        escenario.setTitle("Taller MotorSur");
        escenario.setScene(new Scene(raiz, 1150, 540));
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
