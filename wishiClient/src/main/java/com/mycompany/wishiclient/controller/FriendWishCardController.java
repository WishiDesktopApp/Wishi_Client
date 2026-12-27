package com.mycompany.wishiclient.controller;

import com.mycompany.wishiclient.model.ChatRequestData;
import com.mycompany.wishiclient.model.ChatRoomSummary;
import com.mycompany.wishiclient.model.Contribution;
import com.mycompany.wishiclient.model.WishCardData;
import com.mycompany.wishiclient.network.Actions;
import com.mycompany.wishiclient.network.ClientConnection;
import com.mycompany.wishiclient.network.Response;
import com.mycompany.wishiclient.service.ContributionService;
import com.mycompany.wishiclient.utils.DialogUtils;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

public class FriendWishCardController {

    @FXML
    private ImageView wishImageView;

    @FXML
    private Label imagePlaceholderLabel;

    @FXML
    private Label itemNameLabel;

    @FXML
    private Label itemPriceLabel;

    @FXML
    private Label wishStatusLabel;

    @FXML
    private Label fundedSummaryLabel;

    @FXML
    private Label remainingLabel;

    @FXML
    private ProgressBar fundingProgressBar;

    @FXML
    private FlowPane contributorsFlowPane;

    @FXML
    private Label noContributorsLabel;

    @FXML
    private Button primaryActionButton;

    @FXML
    private StackPane secretChatWrapper;

    @FXML
    private Button secretChatButton;

    private static final int MIN_SECRET_CHAT_CONTRIBUTORS = 3;
    private final Tooltip secretChatLockedTooltip = new Tooltip(
            "Unlocks after more than 2 different contributors chip in (and you contribute).");
    private boolean secretChatTooltipInstalled = false;

    private final ContributionService contributionService = new ContributionService();

    private WishCardData wishCardData;

    private boolean fullyFunded;

    private int currentUserId = -1;

    private Runnable onContributionSuccess;

    /**
     * Called by the parent controller.
     */
    public void setCurrentUserId(int currentUserId) {
        this.currentUserId = currentUserId;
    }

    /**
     * Callback to refresh the parent's wish list after a successful contribution.
     */
    public void setOnContributionSuccess(Runnable callback) {
        this.onContributionSuccess = callback;
    }

    /**
     * Set wish details, then load the current funding total asynchronously.
     */
    public void setData(WishCardData wish) {
        if (wish == null) {
            return;
        }

        setData(wish, BigDecimal.ZERO, List.of(), false);
        loadContributions(wish);
    }

    /**
     * Set the data displayed by this card along with funding progress and
     * contributor chips.
     */
    public void setData(WishCardData wish, BigDecimal totalFunded, List<String> contributorLabels) {
        setData(wish, totalFunded, contributorLabels, false);
    }

    private void setData(
            WishCardData wish,
            BigDecimal totalFunded,
            List<String> contributorLabels,
            boolean secretChatUnlocked) {

        if (wish == null) {
            return;
        }

        this.wishCardData = wish;

        itemNameLabel.setText(
                wish.getItemName() == null ? "" : wish.getItemName());

        BigDecimal targetPrice = wish.getPrice() == null ? BigDecimal.ZERO : wish.getPrice();
        BigDecimal funded = totalFunded == null ? BigDecimal.ZERO : totalFunded;

        itemPriceLabel.setText(formatPrice(targetPrice) + " EGP");

        fullyFunded = isFullyFunded(wish.getStatus())
                || (targetPrice.compareTo(BigDecimal.ZERO) > 0 && funded.compareTo(targetPrice) >= 0);

        if (fullyFunded && funded.compareTo(targetPrice) < 0) {
            funded = targetPrice;
        }

        BigDecimal remaining = targetPrice.subtract(funded).max(BigDecimal.ZERO);
        double progress = targetPrice.compareTo(BigDecimal.ZERO) > 0
                ? Math.min(1.0, funded.divide(targetPrice, 4, RoundingMode.HALF_UP).doubleValue())
                : 0.0;
        int percent = (int) Math.round(progress * 100);

        if (fundedSummaryLabel != null) {
            fundedSummaryLabel.setText(
                    String.format(Locale.US, "Funded: %s EGP (%d%%)", formatPrice(funded), percent));
        }

        if (remainingLabel != null) {
            remainingLabel.setText("Remaining: " + formatPrice(remaining) + " EGP");
        }

        if (fundingProgressBar != null) {
            fundingProgressBar.setProgress(progress);
            fundingProgressBar.getStyleClass().removeAll("funding-progress-teal", "funding-progress-yellow");
            fundingProgressBar.getStyleClass().add(fullyFunded ? "funding-progress-yellow" : "funding-progress-teal");
        }

        updateContributors(contributorLabels);

        String status = wish.getStatus();
        wishStatusLabel.setText(
                fullyFunded
                        ? "Fully Funded"
                        : status == null || status.isBlank()
                                ? "Available"
                                : status.replace('_', ' '));

        wishStatusLabel.getStyleClass().removeAll("badge-teal", "badge-yellow");
        primaryActionButton.getStyleClass().removeAll("btn-teal-solid", "btn-yellow");

        if (fullyFunded) {
            wishStatusLabel.getStyleClass().add("badge-yellow");
            primaryActionButton.setText("Gift Purchased");
            primaryActionButton.getStyleClass().add("btn-yellow");
             primaryActionButton.setDisable(true);
        } else {
            wishStatusLabel.getStyleClass().add("badge-teal");
            primaryActionButton.setText("Contribute Money");
            primaryActionButton.getStyleClass().add("btn-teal-solid");
            primaryActionButton.setDisable(false);

        }

        primaryActionButton.setGraphic(
                createIcon(
                        fullyFunded
                                ? "M12 2L15 8L22 9L17 14L18 21L12 18L6 21L7 14L2 9L9 8Z"
                                : "M12 5V19M5 12H19",
                        fullyFunded ? "#1E293B" : "#FFFFFF"));

        secretChatButton.setGraphic(
                createIcon(
                        "M21 11.5A8.5 8.5 0 0 1 12.5 20H12L5 22L7 16.5A8.5 8.5 0 1 1 21 11.5Z",
                        "#B83272"));

        updateSecretChatState(secretChatUnlocked);
        showImage(wish.getImageData());
    }

    private void updateSecretChatState(boolean unlocked) {
        if (secretChatButton == null) {
            return;
        }
        secretChatButton.setVisible(true);
        secretChatButton.setManaged(true);
        secretChatButton.setDisable(!unlocked);

        Node tooltipTarget = secretChatWrapper != null ? secretChatWrapper : secretChatButton;
        if (unlocked) {
            if (secretChatTooltipInstalled) {
                Tooltip.uninstall(tooltipTarget, secretChatLockedTooltip);
                secretChatTooltipInstalled = false;
            }
        } else if (!secretChatTooltipInstalled) {
            secretChatLockedTooltip.setShowDelay(Duration.millis(200));
            Tooltip.install(tooltipTarget, secretChatLockedTooltip);
            secretChatTooltipInstalled = true;
        }
    }

    private void loadContributions(WishCardData wish) {
        Task<List<Contribution>> task = new Task<>() {
            @Override
            protected List<Contribution> call() throws Exception {
                return contributionService.getWishContributions(wish.getWishId());
            }
        };

        task.setOnSucceeded(event -> {
            List<Contribution> contributions = task.getValue();
            BigDecimal totalFunded = BigDecimal.ZERO;
            Set<Integer> contributorIds = new LinkedHashSet<>();

            for (Contribution contribution : contributions) {
                if (contribution.getAmount() != null) {
                    totalFunded = totalFunded.add(contribution.getAmount());
                }
                contributorIds.add(contribution.getContributorId());
            }

            List<String> contributorSummary = contributorIds.isEmpty()
                    ? List.of()
                    : List.of(String.format(
                            Locale.US,
                            "%d contributor%s",
                            contributorIds.size(),
                            contributorIds.size() == 1 ? "" : "s"));

            boolean secretChatUnlocked = contributorIds.size() >= MIN_SECRET_CHAT_CONTRIBUTORS
                    && currentUserId > 0
                    && contributorIds.contains(currentUserId);

            setData(wish, totalFunded, contributorSummary, secretChatUnlocked);
        });

        task.setOnFailed(event -> {
            Throwable error = task.getException();
            DialogUtils.showError(
                    "Could not load contributions",
                    error == null || error.getMessage() == null
                            ? "Could not load this wish's funding progress."
                            : error.getMessage());
        });

        Thread thread = new Thread(task, "wish-contributions-" + wish.getWishId());
        thread.setDaemon(true);
        thread.start();
    }

    private void updateContributors(List<String> contributorLabels) {
        if (contributorsFlowPane == null) {
            return;
        }

        // Keep only the static "Contributors:" label at index 0
        if (contributorsFlowPane.getChildren().size() > 1) {
            contributorsFlowPane.getChildren().remove(1, contributorsFlowPane.getChildren().size());
        }

        if (contributorLabels == null || contributorLabels.isEmpty()) {
            if (noContributorsLabel != null) {
                contributorsFlowPane.getChildren().add(noContributorsLabel);
            }
            return;
        }

        for (String contributor : contributorLabels) {
            Label chip = new Label(contributor);
            chip.getStyleClass().add("contributor-chip");
            contributorsFlowPane.getChildren().add(chip);
        }
    }

    @FXML
    private void handlePrimaryAction() {

        if (wishCardData == null) {
            return;
        }

      

        if (currentUserId <= 0) {
            DialogUtils.showError(
                    "Contribution Error",
                    "The current user ID has not been initialized.");
            return;
        }

        showContributionDialog();
    }

    private void showContributionDialog() {

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Contribute Money");
        dialog.setHeaderText(
                "Contribute to " + wishCardData.getItemName());
        dialog.setContentText("Enter contribution amount (EGP):");
        Label icon = new Label("♥");

        icon.setStyle(
                "-fx-background-color: #E5F6F6;" +
                        "-fx-text-fill: #00A1A9;" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 50%;" +
                        "-fx-min-width: 42px;" +
                        "-fx-min-height: 42px;" +
                        "-fx-alignment: center;");

        dialog.getDialogPane().setGraphic(icon);
        // Apply custom CSS
        DialogUtils.applyDialogStyle(dialog);

        dialog.showAndWait().ifPresent(input -> {

            BigDecimal amount;

            // Validate number
            try {
                amount = new BigDecimal(input.trim());

            } catch (NumberFormatException ex) {

                DialogUtils.showError(
                        "Invalid Amount",
                        "Please enter a valid number.");
                return;
            }

            // Validate positive amount
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {

                DialogUtils.showError(
                        "Invalid Amount",
                        "Contribution amount must be greater than zero.");
                return;
            }

            sendContribution(amount);
        });
    }

    private void sendContribution(BigDecimal amount) {

        Contribution contribution = new Contribution(
                0,
                amount,
                LocalDateTime.now(),
                currentUserId,
                wishCardData.getWishId());

        primaryActionButton.setDisable(true);

        Task<Response> task = new Task<>() {

            @Override
            protected Response call() throws Exception {
                return contributionService.contribute(contribution);
            }
        };

        task.setOnSucceeded(event -> {

            primaryActionButton.setDisable(false);

            Response response = task.getValue();

            if (response != null && response.isSuccess()) {

                DialogUtils.showInfo(
                        "Contribution Successful",
                        response.getMessage() == null
                                || response.getMessage().isBlank()
                                        ? "Your contribution was submitted successfully."
                                        : response.getMessage());

                if (onContributionSuccess != null) {
                    onContributionSuccess.run();
                }

            } else {

                DialogUtils.showError(
                        "Contribution Failed",
                        response == null || response.getMessage() == null
                                ? "The contribution could not be completed."
                                : response.getMessage());
            }
        });

        task.setOnFailed(event -> {

            primaryActionButton.setDisable(false);

            Throwable error = task.getException();

            DialogUtils.showError(
                    "Connection Error",
                    error == null || error.getMessage() == null
                            ? "Could not send the contribution. Please try again."
                            : error.getMessage());
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void handleConfirmPurchase() {

        boolean confirmed = DialogUtils.showConfirmation(
                "Gift Purchase Confirmation",
                "Are you sure you want to confirm that this gift has been purchased?");

      /*if (confirmed) {
            DialogUtils.showInfo(
                    "Purchase",
                    "Purchase confirmation and video upload will be implemented here.");
        } */  
    }

    @FXML
    private void handleOpenSecretChat() {
        if (wishCardData == null || wishCardData.getWishId() <= 0) {
            return;
        }

        secretChatButton.setDisable(true);
        int wishId = wishCardData.getWishId();

        Task<Response> task = new Task<>() {
            @Override
            protected Response call() throws Exception {
                return ClientConnection.sendRequest(
                        Actions.OPEN_WISH_CHAT,
                        new ChatRequestData(0, wishId, 0, null));
            }
        };

        task.setOnSucceeded(event -> {
            secretChatButton.setDisable(false);
            Response response = task.getValue();
            if (response != null && response.isSuccess()) {
                ChatRoomSummary room = ClientConnection.fromJson(
                        response.getData(),
                        ChatRoomSummary.class);
                if (room != null) {
                    MainController.openChatRoom(room);
                } else {
                    DialogUtils.showError("Secret Chat", "Server returned an empty chat room.");
                }
            } else {
                String msg = response != null && response.getMessage() != null && !response.getMessage().isBlank()
                        ? response.getMessage()
                        : "Could not open secret chat.";
                DialogUtils.showError("Secret Chat", msg);
            }
        });

        task.setOnFailed(event -> {
            secretChatButton.setDisable(false);
            Throwable error = task.getException();
            DialogUtils.showError(
                    "Connection Error",
                    error == null || error.getMessage() == null
                            ? "Could not open secret chat. Please try again."
                            : error.getMessage());
        });

        Thread thread = new Thread(task, "open-secret-chat-" + wishId);
        thread.setDaemon(true);
        thread.start();
    }

    private boolean isFullyFunded(String status) {

        if (status == null) {
            return false;
        }

        String normalized = status.trim()
                .toUpperCase(Locale.ROOT)
                .replace(' ', '_');

        return normalized.equals("FULLY_FUNDED")
                || normalized.equals("FULLYFUNDED");
    }

    private String formatPrice(BigDecimal price) {

        if (price == null) {
            return "0.00";
        }

        return String.format(Locale.US, "%.2f", price);
    }

    private SVGPath createIcon(String path, String fillColor) {

        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.setStyle("-fx-fill: " + fillColor + ";");
        icon.setScaleX(0.75);
        icon.setScaleY(0.75);

        return icon;
    }

    private void showImage(byte[] imageData) {

        if (imageData == null || imageData.length == 0) {
            setShown(wishImageView, false);
            setShown(imagePlaceholderLabel, true);
            return;
        }

        try {
            Image image = new Image(
                    new ByteArrayInputStream(imageData));

            if (image.isError()) {
                setShown(wishImageView, false);
                setShown(imagePlaceholderLabel, true);
                return;
            }

            wishImageView.setImage(image);

            setShown(wishImageView, true);
            setShown(imagePlaceholderLabel, false);

        } catch (IllegalArgumentException ex) {
            setShown(wishImageView, false);
            setShown(imagePlaceholderLabel, true);
        }
    }

    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }
}