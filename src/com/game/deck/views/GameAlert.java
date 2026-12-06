package com.game.deck.views;

import java.io.File;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.DialogPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.StageStyle;

public final class GameAlert {
    private static final Alert alert = new Alert(AlertType.INFORMATION);
    private static final DialogPane dialogPane = alert.getDialogPane();
    private static final ImageView imageView = new ImageView();

    static {
        // Alert
        dialogPane.getScene().setFill(Color.TRANSPARENT);
        alert.initStyle(StageStyle.TRANSPARENT);
        imageView.setFitWidth(35);
        imageView.setFitHeight(35);
        imageView.setPreserveRatio(true);
        attachStylesheet("assets/theme.css");
    }

    public static void showAlert(String message){
        showAlert(null, message, null);
    }

    public static void showAlert(String header, String message){
        showAlert(header, message, null);
    }

    public static void showAlert(String header, String message, String icon){
        // Icon
        if(icon != null){
            imageView.setImage(loadImage(icon));
            alert.setGraphic(imageView);
        }

        else{
            alert.setGraphic(null);
        }
        // Labels
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void attachStylesheet(String relativePath) {
        // Resolve classpath resources first, then support Eclipse/loose-folder runs.
        // Style
        String withSlash = relativePath.startsWith("/") ? relativePath : "/" + relativePath;
        String withoutSlash = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;

        URL url = GameAlert.class.getResource(withSlash);
        if (url == null) {
            url = GameAlert.class.getClassLoader().getResource(withoutSlash);
        }
        if (url != null) {
            dialogPane.getStylesheets().add(url.toExternalForm());
            dialogPane.getStyleClass().add("custom-alert");
            return;
        }

        File rootFile = new File(withoutSlash);
        if (rootFile.isFile()) {
            dialogPane.getStylesheets().add(rootFile.toURI().toString());
            dialogPane.getStyleClass().add("custom-alert");
            return;
        }

        File sourceFile = new File("src", withoutSlash);
        if (sourceFile.isFile()) {
            dialogPane.getStylesheets().add(sourceFile.toURI().toString());
            dialogPane.getStyleClass().add("custom-alert");
            return;
        }

        System.err.println("[WARNING] Could not locate CSS stylesheet: " + relativePath);
    }

    public static Image loadImage(String relativePath) {
        String withSlash = relativePath.startsWith("/") ? relativePath : "/" + relativePath;
        String withoutSlash = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
        try {
            // Resources
            URL url = GameAlert.class.getResource(withSlash);
            if (url != null) {
                Image image = new Image(url.toExternalForm());
                if (!image.isError()) {
                    return image;
                }
            }
            try (InputStream stream = GameAlert.class.getClassLoader().getResourceAsStream(withoutSlash)) {
                if (stream != null) {
                    Image image = new Image(stream);
                    if (!image.isError()) {
                        return image;
                    }
                }
            }

            // Resources
            // Eclipse may leave resources under resources/ instead of copying
            // them into bin/, so check project and application layouts.
            File applicationDirectory = getApplicationDirectory();
            File[] projectCandidates = {
                    new File(withoutSlash),
                    new File("resources", withoutSlash),
                    new File("src", withoutSlash),
                    new File("src", "resources/" + withoutSlash)
            };
            for (File candidate : projectCandidates) {
                if (candidate.isFile()) {
                    Image image = new Image(candidate.toURI().toString());
                    if (!image.isError()) {
                        System.out.println("[ASSET] Loaded Joker image: " + candidate.getPath());
                        return image;
                    }
                }
            }

            if (applicationDirectory != null) {
                File[] applicationCandidates = {
                        new File(applicationDirectory, withoutSlash),
                        new File(applicationDirectory, "resources/" + withoutSlash)
                };
                for (File candidate : applicationCandidates) {
                    if (candidate.isFile()) {
                        Image image = new Image(candidate.toURI().toString());
                        if (!image.isError()) {
                            System.out.println("[ASSET] Loaded Joker image: " + candidate.getPath());
                            return image;
                        }
                    }
                }
            }
        } catch (Exception exception) {
            System.err.println("[WARNING] Could not load joker image " + relativePath
                    + ": " + exception.getMessage());
        }
        return null;
    }

    private static File getApplicationDirectory() {
        try {
            URL codeSource = GameAlert.class.getProtectionDomain().getCodeSource().getLocation();
            File location = new File(codeSource.toURI());
            return location.isFile() ? location.getParentFile() : location;
        } catch (URISyntaxException | SecurityException | NullPointerException exception) {
            System.err.println("[WARNING] Could not resolve application asset directory: "
                    + exception.getMessage());
            return null;
        }
    }
}
