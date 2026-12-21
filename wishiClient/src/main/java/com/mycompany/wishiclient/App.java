package com.mycompany.wishiclient;

import com.mycompany.wishiclient.network.ClientConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("login"), 1050, 680);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        ClientConnection.close();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        String path = "/com/mycompany/wishiclient/view/" + fxml + ".fxml";
        var url = App.class.getResource(path);
        if (url == null) {
            throw new IllegalArgumentException("FXML resource not found on classpath: " + path);
        }
        FXMLLoader fxmlLoader = new FXMLLoader(url);
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

}