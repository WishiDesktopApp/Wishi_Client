/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import java.io.IOException;
import java.net.URL;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 *
 * @author mohme
 */
public class GiftVideoController {

    private static final String VIEW = "/com/mycompany/wishiclient/view/gift_video.fxml";
    private static final String VIDEO = "/com/mycompany/wishiclient/video/gift_reveal.mp4";

    private static final int MAX_ATTEMPTS = 3;
    private static final Duration RETRY_DELAY = Duration.millis(300);

    @FXML
    private MediaView mediaView;
    @FXML
    private Label errorLabel;
    @FXML
    private Button replayButton;

    private MediaPlayer player;

    private PauseTransition retry;
    
    private int attempts;

    @FXML
    private void handleReplay(ActionEvent event) {

        player.seek(Duration.ZERO);
        player.play();
    }

    public static void show(Window owner) throws IOException {
        FXMLLoader loader = new FXMLLoader(GiftVideoController.class.getResource(VIEW));

        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("Your gift reveal");
        stage.setScene(new Scene(loader.load()));

        GiftVideoController controller = loader.getController();
        stage.setOnHidden(event -> controller.close());
        stage.show();
        controller.play();
    }

    private void play() {
        URL video = getClass().getResource(VIDEO);
        if (video == null) {
            showError("The gift video is missing from the application.");
            return;
        }

        open(video.toExternalForm());
    }

    private void open(String source) {
        attempts++;
        try {
            player = new MediaPlayer(new Media(source));
            player.setOnError(() -> retryOrFail(source, player.getError().getMessage()));
            mediaView.setMediaPlayer(player);
            player.play();
        } catch (MediaException ex) {
            retryOrFail(source, ex.getMessage());
        }
    }

    private void retryOrFail(String source, String reason) {
        dispose();
        if (attempts >= MAX_ATTEMPTS) {
            showError("Could not play the video: " + reason);
            return;
        }
        retry = new PauseTransition(RETRY_DELAY);
        retry.setOnFinished(event -> open(source));
        retry.play();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        replayButton.setDisable(true);
    }

    private void close() {
        if (retry != null) {
            retry.stop();
        }
        dispose();
    }

    // Stops the sound and frees the video
    private void dispose() {
        if (player != null) {
            player.dispose();
            player = null;
        }
    }

}
