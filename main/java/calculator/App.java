package calculator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/calculator.fxml"));
        Scene scene = new Scene(loader.load(), 320, 440);

        stage.setTitle("Калькулятор");
        stage.setScene(scene);

        // Минимальный размер окна, чтобы элементы не схлопывались
        stage.setMinWidth(260);
        stage.setMinHeight(360);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
