package com.game.deck;

import com.game.deck.model.GameState;
import com.game.deck.views.GameView;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.transform.Scale;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;

public class AppLauncher extends Application {
    private static final double DESIGN_WIDTH = 1920;
    private static final double DESIGN_HEIGHT = 1080;

    @Override
    public void start(Stage primaryStage) {
        // [APPLICATION COMPOSITION]
        primaryStage.setTitle("Decked Out");
        URL iconUrl = AppLauncher.class.getResource("/assets/chips/Red_Side.png");
        if (iconUrl == null) {
            throw new IllegalStateException("Could not locate application icon: assets/chips/Red_Side.png");
        }
        Image icon = new Image(iconUrl.toExternalForm());
        if (icon.isError()) {
            throw new IllegalStateException("Could not load application icon: assets/chips/Red_Side.png",
                    icon.getException());
        }
        primaryStage.getIcons().add(icon);

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double initialWidth = Math.min(1280,
                Math.min(bounds.getWidth() * 0.8, bounds.getHeight() * 0.8 * 16 / 9));
        double initialHeight = initialWidth * DESIGN_HEIGHT / DESIGN_WIDTH;
        Scene scene = new Scene(
                new ScaledGameView(new GameView(new GameState())),
                initialWidth, initialHeight);
        scene.setFill(Color.BLACK);
        attachStylesheet(scene, "assets/theme.css");
        attachStylesheet(scene, "assets/cards.css");

        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.centerOnScreen();
        primaryStage.setFullScreenExitHint("Press F11 or ESC to exit fullscreen");
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.F11) {
                primaryStage.setFullScreen(!primaryStage.isFullScreen());
                event.consume();
            } else if (event.getCode() == KeyCode.ESCAPE && primaryStage.isFullScreen()) {
                primaryStage.setFullScreen(false);
                event.consume();
            }
        });
        primaryStage.show();
        initializeScenicView(scene);
    }

    private static final class ScaledGameView extends Region {
        private final GameView gameView;
        private final Scale scale = new Scale(1, 1, 0, 0);

        private ScaledGameView(GameView gameView) {
            this.gameView = gameView;
            gameView.getTransforms().add(scale);
            getChildren().add(gameView);
            setMinSize(0, 0);
            setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
            getStyleClass().add("game-viewport");
        }

        @Override
        protected void layoutChildren() {
            double width = getWidth();
            double height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }

            double factor = Math.min(width / DESIGN_WIDTH, height / DESIGN_HEIGHT);
            scale.setX(factor);
            scale.setY(factor);
            gameView.resize(DESIGN_WIDTH, DESIGN_HEIGHT);
            gameView.relocate((width - DESIGN_WIDTH * factor) / 2,
                    (height - DESIGN_HEIGHT * factor) / 2);
            gameView.layout();
        }

        @Override
        protected double computePrefWidth(double height) {
            return DESIGN_WIDTH;
        }

        @Override
        protected double computePrefHeight(double width) {
            return DESIGN_HEIGHT;
        }
    }

    // Load ScenicView reflectively so it remains an optional runtime dependency.
    private void initializeScenicView(Scene scene) {
        try {
            Class<?> scenicView = Class.forName("org.scenicview.ScenicView");
            scenicView.getMethod("show", Scene.class).invoke(null, scene);
        } catch (ClassNotFoundException exception) {
            System.out.println("[DEBUG] ScenicView runtime not found; inspector disabled.");
        } catch (ReflectiveOperationException exception) {
            System.err.println("[WARNING] ScenicView could not be initialized: "
                    + exception.getMessage());
        }
    }

    private void attachStylesheet(Scene scene, String relativePath) {
        // Resolve classpath resources first, then support Eclipse/loose-folder runs.
        String withSlash = relativePath.startsWith("/") ? relativePath : "/" + relativePath;
        String withoutSlash = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;

        URL url = getClass().getResource(withSlash);
        if (url == null) {
            url = getClass().getClassLoader().getResource(withoutSlash);
        }
        if (url != null) {
            scene.getStylesheets().add(url.toExternalForm());
            return;
        }

        File rootFile = new File(withoutSlash);
        if (rootFile.isFile()) {
            scene.getStylesheets().add(rootFile.toURI().toString());
            return;
        }

        File sourceFile = new File("src", withoutSlash);
        if (sourceFile.isFile()) {
            scene.getStylesheets().add(sourceFile.toURI().toString());
            return;
        }

        System.err.println("[WARNING] Could not locate CSS stylesheet: " + relativePath);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
