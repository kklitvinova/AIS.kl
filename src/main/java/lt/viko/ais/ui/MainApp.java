package lt.viko.ais.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import lt.viko.ais.data.DbInitializer;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {


        DbInitializer.initialize();

        URL fxml = getClass().getResource("/loginview.fxml");
        if (fxml == null) {
            throw new RuntimeException("ERROR: loginview.fxml NOT FOUND!");
        }

        FXMLLoader loader = new FXMLLoader(fxml);
        Scene scene = new Scene(loader.load(), 500, 650);

        URL css = getClass().getResource("/login.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        primaryStage.setTitle("Academic Information System - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();

        try {
            URL iconUrl = getClass().getResource("/icon.png");
            if (iconUrl != null) {
                primaryStage.getIcons().add(new Image(iconUrl.toString()));
            }
        } catch (Exception e) {
        }

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}