/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiclient.controller;

import java.io.IOException;
import java.net.URL;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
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

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration RETRY_DELAY = Duration.millis(500);

    private static MediaPlayer workingPlayer;

    @FXML
    private MediaView mediaView;
    @FXML
    private Label errorLabel;
    @FXML
    private Button replayButton;

    private MediaPlayer player;

    private PauseTransition retry;

    private int attempts;

    private int failedAttempts;

    private boolean closed;

    @FXML
    private void handleReplay(ActionEvent event) {

        if (player != null) {
            player.seek(Duration.ZERO);
            player.play();
        }
        attempts = 0;
        failedAttempts = 0;
        replayButton.setText("Replay");
        play();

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
            showMessage("The gift video is missing from the application.");
            return;
        }

        errorLabel.setVisible(false);
        if (workingPlayer != null) {
            reuse(video.toExternalForm());
        } else {
            replayButton.setDisable(true);
            open(video.toExternalForm());
        }
    }

    private void reuse(String source) {
        player = workingPlayer;
        player.setOnError(() -> Platform.runLater(() -> {
            // The kept player broke, so start again with a new one
            dispose();
            open(source);
        }));
        mediaView.setMediaPlayer(player);
        replayButton.setDisable(false);
        player.seek(Duration.ZERO);
        player.play();
    }

    private void open(String source) {
        if (closed) {
            return;
        }
        int attempt = ++attempts;
        try {
            Media media = new Media(source);
            MediaPlayer newPlayer = new MediaPlayer(media);
            player = newPlayer;

            media.setOnError(() -> Platform.runLater(() -> retryOrFallBack(source, attempt)));
            newPlayer.setOnError(() -> Platform.runLater(() -> retryOrFallBack(source, attempt)));
            newPlayer.setOnReady(() -> {
                if (!closed && player == newPlayer) {
                    workingPlayer = newPlayer;
                    replayButton.setDisable(false);
                    newPlayer.play();
                }
            });
            mediaView.setMediaPlayer(newPlayer);
        } catch (MediaException ex) {
            retryOrFallBack(source, attempt);
        }
    }

    private void retryOrFallBack(String source, int attempt) {
        // One failure can be reported twice, by the media and by the player
        if (closed || attempt <= failedAttempts) {
            return;
        }
        failedAttempts = attempt;
        dispose();

        if (attempt >= MAX_ATTEMPTS) {
            offerRetry();
            return;
        }
        retry = new PauseTransition(RETRY_DELAY);
        retry.setOnFinished(event -> open(source));
        retry.play();
    }

    private void offerRetry() {
        showMessage("The video did not start. Press Try Again.");
        replayButton.setText("Try Again");
        replayButton.setDisable(false);
    }

    private void showMessage(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        replayButton.setDisable(true);
    }

    private void close() {
        closed = true;
        if (retry != null) {
            retry.stop();
        }
        mediaView.setMediaPlayer(null);
        if (player != null) {
            // The working player is only stopped, so it can be used next time
            if (player == workingPlayer) {
                player.stop();
            } else {
                dispose();
            }
        }
    }

    private void dispose() {
        mediaView.setMediaPlayer(null);
        if (player != null) {
            if (player == workingPlayer) {
                workingPlayer = null;
            }
            player.dispose();
            player = null;
        }
    }

}
