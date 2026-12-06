package com.game.deck.views;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public final class GamePopup {
    private static final double SPACING = 10.0;
    private static final int MAX_POPUPS = 3;
    private static final Duration DISPLAY_DURATION = Duration.seconds(6);

    private final Pane overlay;
    private final VBox popupStack = new VBox(SPACING);
    private final List<Notification> visibleNotifications = new ArrayList<>();
    private final Deque<Notification> queuedNotifications = new ArrayDeque<>();

    public GamePopup(Pane overlay) {
        this.overlay = Objects.requireNonNull(overlay, "overlay");
        overlay.setPickOnBounds(false);
        popupStack.setAlignment(Pos.BOTTOM_LEFT);
        popupStack.setPickOnBounds(false);
        popupStack.setManaged(false);
        overlay.getChildren().add(popupStack);
        overlay.widthProperty().addListener(observable -> layoutPopupStack());
        overlay.heightProperty().addListener(observable -> layoutPopupStack());
    }

    public void closeAll() {
        for (Notification notification : visibleNotifications) {
            notification.timer.stop();
        }
        for (Notification notification : queuedNotifications) {
            notification.timer.stop();
        }
        visibleNotifications.clear();
        queuedNotifications.clear();
        popupStack.getChildren().clear();
        layoutPopupStack();
    }

    public void createPopup(String header, String message) {
        createPopup(header, message, null);
    }

    public void createPopup(String header, String message, String icon) {
        StackPane content = new StackPane();
        content.getStyleClass().add("gamePopup");
        content.setMinWidth(400);
        content.setPrefWidth(400);
        content.setMaxWidth(400);

        VBox mainContent = new VBox();
        mainContent.getStyleClass().add("mainContent");
        mainContent.setPrefWidth(400);
        mainContent.setMaxWidth(400);
        StackPane.setAlignment(mainContent, Pos.CENTER_LEFT);

        Label headerLabel = new Label(header);
        headerLabel.getStyleClass().add("headerPanel");

        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(330);
        messageLabel.getStyleClass().add("messagePanel");
        mainContent.getChildren().addAll(headerLabel, messageLabel);

        Button closeButton = new Button("X");
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);

        HBox graphic = new HBox();
        if (icon != null) {
            ImageView imageView = new ImageView(GameAlert.loadImage(icon));
            imageView.setFitWidth(35);
            imageView.setFitHeight(35);
            imageView.setPreserveRatio(true);
            graphic.setStyle("-fx-padding: 0px 20px;");
            graphic.setAlignment(Pos.CENTER_RIGHT);
            graphic.getChildren().add(imageView);
        }
        graphic.setMouseTransparent(true);

        content.getChildren().addAll(mainContent, graphic, closeButton);

        Notification notification = new Notification(content);
        notification.timer.setOnFinished(event -> dismiss(notification));
        closeButton.setOnAction(event -> dismiss(notification));
        if (visibleNotifications.size() < MAX_POPUPS) {
            show(notification);
        } else {
            queuedNotifications.addLast(notification);
        }
    }

    private void show(Notification notification) {
        visibleNotifications.add(notification);
        popupStack.getChildren().add(notification.view);
        layoutPopupStack();

        ScaleTransition scale = new ScaleTransition(Duration.seconds(0.25), notification.view);
        scale.setFromX(0);
        scale.setToX(1);

        TranslateTransition translate = new TranslateTransition(Duration.seconds(0.25), notification.view);
        translate.setFromX(notification.view.getLayoutBounds().getWidth()/-2);
        translate.setToX(0);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.25), notification.view);
        fade.setFromValue(0);
        fade.setToValue(1);

        ParallelTransition parallel = new ParallelTransition(scale, fade, translate);
        parallel.setOnFinished(
            event -> {
                notification.timer.playFromStart();
            }
        );
        parallel.play();
    }

    private void dismiss(Notification notification) {
        notification.timer.stop();
        TranslateTransition translate = new TranslateTransition(Duration.seconds(0.25), notification.view);
        translate.setByX(50);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.25), notification.view);
        fade.setFromValue(1);
        fade.setToValue(0);

        ParallelTransition parallel = new ParallelTransition(translate, fade);
        parallel.setOnFinished(
            event -> {
                if (!visibleNotifications.remove(notification)) {
                    queuedNotifications.remove(notification);
                    return;
                }
                popupStack.getChildren().remove(notification.view);
                layoutPopupStack();
                if (!queuedNotifications.isEmpty()) {
                    show(queuedNotifications.removeFirst());
                }
            }
        );
        parallel.play();
    }

    private void layoutPopupStack() {
        if (overlay.getScene() != null) {
            popupStack.applyCss();
        }
        double width = popupStack.prefWidth(-1);
        double height = popupStack.prefHeight(width);
        double left = Math.min(20, Math.max(0, overlay.getWidth() - width));
        double bottom = Math.min(20, Math.max(0, overlay.getHeight() - height));
        popupStack.resizeRelocate(
                left,
                Math.max(0, overlay.getHeight() - height - bottom),
                width,
                height);
        popupStack.layout();
    }

    private static final class Notification {
        private final Node view;
        private final PauseTransition timer = new PauseTransition(DISPLAY_DURATION);

        private Notification(Node view) {
            this.view = view;
        }
    }
}
