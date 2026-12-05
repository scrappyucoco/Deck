package com.game.deck.views;

import java.util.ArrayList;
import java.util.Objects;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.PopupWindow;
import javafx.util.Duration;


public class GamePopup {
    private final ArrayList<Popup> popups = new ArrayList<>();
    private final ArrayList<Popup> extraPopups = new ArrayList<>();
    private final Node rootNode;
    private static final double SPACING = 10.0;
    private static final int MAX_POPUPS = 3;

    public GamePopup(Node rootNode){
        this.rootNode = Objects.requireNonNull(rootNode, "rootNode");
    }

    public void createPopup(String header, String message){
        createPopup(header, message, null);
    }
    //create popups
    public void createPopup(String header, String message, String icon){
        Popup popup = new Popup();
        popup.setAnchorLocation(PopupWindow.AnchorLocation.WINDOW_BOTTOM_LEFT);

        StackPane content = new StackPane();
        content.getStyleClass().add("gamePopup");

        VBox mainContent = new VBox();
        mainContent.getStyleClass().add("mainContent");
        StackPane.setAlignment(mainContent, Pos.CENTER_LEFT);

        Label headerLabel = new Label(header);
        headerLabel.getStyleClass().add("headerPanel");

        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("messagePanel");

        PauseTransition delay = new PauseTransition(Duration.seconds(6));
        delay.setOnFinished(event -> closePopup(popup, delay));
        popup.setOnHidden(event -> delay.pause());
        popup.setOnShown(event -> {
            FadeTransition fade = new FadeTransition(Duration.seconds(0.25), content);
            fade.setFromValue(0.1);
            fade.setToValue(1);
            
            ScaleTransition scale = new ScaleTransition(Duration.seconds(0.25), content);
            scale.setFromX(0);
            scale.setToX(1);

            TranslateTransition translation = new TranslateTransition(Duration.seconds(0.25), content);
            translation.setFromX(content.getWidth()/-2);
            translation.setToX(0);

            ParallelTransition parallel = new ParallelTransition(fade, scale, translation);
            parallel.play();
            parallel.setOnFinished(ev->delay.playFromStart());
        });

        Button closeButton = new Button("X");
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        closeButton.setOnAction(event -> closePopup(popup, delay));

        HBox graphic = new HBox();
        if(icon != null){
            ImageView imageView = new ImageView();
            imageView.setImage(GameAlert.loadImage(icon));
            imageView.setFitWidth(35);
            imageView.setFitHeight(35);
            imageView.setPreserveRatio(true);
            graphic.setStyle("-fx-padding:0px 20px;");
            graphic.setAlignment(Pos.CENTER_RIGHT);
            graphic.getChildren().add(imageView);
        }

        mainContent.getChildren().addAll(headerLabel, messageLabel);
        content.getChildren().addAll(mainContent, graphic, closeButton);
        popup.getContent().add(content);
        
        Point2D origin = getOrigin();
        double x = origin.getX()+20;
        double y = origin.getY()+rootNode.getLayoutBounds().getHeight()-25;
        for(int i = 0; i < popups.size(); i++){
            y -= SPACING + popups.get(i).getHeight();
        }

        if(popups.size() < MAX_POPUPS){
            popup.show(rootNode, x, y);
            popups.add(popup);
        }
        else{
            extraPopups.add(popup);
        }
    }
    
    private void closePopup(Popup popup, PauseTransition delay){
        delay.stop();
        closePopup(popup);
    }

    private void closePopup(Popup popup){
        Node content = popup.getContent().get(0);
        TranslateTransition translation = new TranslateTransition(Duration.seconds(0.25), content);
        translation.setByX(50);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.25), content);
        fade.setFromValue(1);
        fade.setToValue(0);

        ParallelTransition parallel = new ParallelTransition(fade, translation);
        parallel.play();
        parallel.setOnFinished(ev->{
            popups.remove(popup);
            popup.hide();
            updatePopups();
        });
    }

    private void updatePopups(){
        Point2D origin = getOrigin();

        while(popups.size() < MAX_POPUPS && !extraPopups.isEmpty()){
            popups.add(extraPopups.getFirst());
            extraPopups.removeFirst();
        }

        double x = origin.getX()+20;
        double yOffset = 0;
        double originalY = origin.getY()+rootNode.getLayoutBounds().getHeight()-25;
        for(int i = 0; i < popups.size(); i++){
            double y = originalY - yOffset;
            if(!popups.get(i).isShowing()){
                popups.get(i).show(rootNode, x, y);
            }
            else{
                popups.get(i).setAnchorX(x);
                popups.get(i).setAnchorY(y);
            }
            yOffset += SPACING + popups.get(i).getHeight();
        }
    }

    private Point2D getOrigin(){
        Point2D origin = rootNode.localToScreen(0, 0);
        if (origin == null) {
            throw new IllegalStateException("GamePopup root must be attached to a showing window");
        }
        return origin;
    }
}