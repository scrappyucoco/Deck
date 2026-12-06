package com.game.deck.views;

import com.game.deck.engine.BasePokerEngine;
import com.game.deck.engine.ScoringEngine;
import com.game.deck.equipment.Item;
import com.game.deck.equipment.Joker;
import com.game.deck.equipment.Shop;
import com.game.deck.equipment.TarotCards;
import com.game.deck.exception.InvalidGameActionException;
import com.game.deck.model.Card;
import com.game.deck.model.GameState;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GameView extends BorderPane {
    private static final int MAX_SHOP_OFFERS = 3;

    private final GameState gameState;
    private final GamePopup gamePopup;
    private final Pane notificationLayer = new Pane();
    private final List<CardNode> activeCardNodes = new ArrayList<>();
    private final List<Joker> shopOffers = new ArrayList<>();
    private final List<TarotCards> tarotShopOffers = new ArrayList<>();
    private final List<Item> itemShopOffers = new ArrayList<>();
    private final Map<Joker, Button> shopBuyButtons = new LinkedHashMap<>();
    private final Map<TarotCards, Button> tarotBuyButtons = new LinkedHashMap<>();
    private final Map<Item, Button> itemBuyButtons = new LinkedHashMap<>();
    private final StackPane itemSellButtonsContainer = new StackPane();
    private boolean firstRoundStarted;
    private boolean shopOpen;
    private StackPane centerLayer;
    private VBox playArea;
    private RoundSummaryView activeRoundSummary;
    private GameOverPopup activeGameOverPopup;

    // Labels
    private final Label scoreLabel = createHeaderLabel("");
    private final Label targetLabel = createHeaderLabel("");
    private final Label cashLabel = createHeaderLabel("");
    private final Label handsLabel = createStatLabel("");
    private final Label discardsLabel = createStatLabel("");
    private final Label anteLabel = createHeaderLabel("");
    private final Label handTypeLabel = new Label();
    private final Label handScorePreviewLabel = new Label();
    private final Label shopMessageLabel = new Label();
    private final Label tarotShopMessageLabel = new Label();
    private final Label itemShopMessageLabel = new Label();
    // Containers
    private final HBox handContainer = new HBox(10);
    private final HBox ownedJokersContainer = new HBox(15);
    private final HBox ownedTarotCardsContainer = new HBox(12);
    private final FlowPane ownedItemsContainer = new FlowPane(Orientation.HORIZONTAL, 10, 15);
    private final HBox shopOfferContainer = new HBox(12);
    private final HBox tarotShopOfferContainer = new HBox(12);
    private final VBox itemShopOfferContainer = new VBox(12);
    private final VBox occurrenceStatusEntries = new VBox(6);
    private final HBox shopPanel = new HBox(8);
    // Buttons
    private final Button shopButton = new Button("Shop");
    private final Button startRoundButton = new Button("Start Round");
    private final Button playButton = new Button("Play Hand");
    private final Button discardButton = new Button("Discard");
    private final Button sortRankButton = new Button("Sort Rank");
    private final Button sortSuitButton = new Button("Sort Suit");

    public GameView(GameState gameState) {
        // Setup
        this.gameState = Objects.requireNonNull(gameState, "gameState");
        this.gamePopup = new GamePopup(notificationLayer);
        getStyleClass().add("poker-table");
        setPadding(new Insets(15));

        buildTopBar();
        buildCenterArea();
        buildBottomArea();
        notificationLayer.setManaged(false);
        getChildren().add(notificationLayer);
        this.gameState.addStateChangeListener(this::handleModelStateChanged);
        refreshUI();
        showRoundSummary(
                "READY FOR ANTE 1",
                shopPreparationMessage(),
                "Starting cash: $" + gameState.getCash());
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        // BorderPane ignores unmanaged children during layout; size the scaled UI overlay explicitly.
        notificationLayer.resizeRelocate(0, 0, getWidth(), getHeight());
        notificationLayer.requestLayout();
    }

    private void handleModelStateChanged() {
        if (Platform.isFxApplicationThread()) {
            refreshUI();
        } else {
            Platform.runLater(this::refreshUI);
        }
    }

    private void buildTopBar() {
        // Sidebar
        shopButton.getStyleClass().add("scoreboard-shop-button");
        shopButton.setOnAction(event -> toggleShop());

        // Score
        VBox anteBox = new VBox(4, anteLabel);
        anteBox.getStyleClass().add("scoreboard-card");

        VBox targetBox = createScoreCard("Target Score", targetLabel, "assets/chips/Blue_Side.png",
                "score-target");
        VBox currentBox = createScoreCard("Current Score", scoreLabel, "assets/chips/Green.png",
                "score-current");

        // Shop
        Label cashCaption = new Label("Economy");
        cashCaption.getStyleClass().add("scoreboard-caption");
        HBox cashRow = new HBox(44, cashLabel, shopButton);
        cashRow.setAlignment(Pos.CENTER_LEFT);
        VBox cashBox = new VBox(cashCaption, cashRow);
        cashBox.getStyleClass().addAll("scoreboard-card", "cash-card");

        Label statusCaption = new Label("STATUS EFFECTS");
        statusCaption.getStyleClass().add("scoreboard-caption");
        occurrenceStatusEntries.getStyleClass().add("status-effects-list");
        ScrollPane statusScroll = new ScrollPane(occurrenceStatusEntries);
        statusScroll.setFitToWidth(true);
        statusScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        statusScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        statusScroll.setPrefViewportHeight(150);
        statusScroll.setMinViewportHeight(80);
        statusScroll.getStyleClass().add("status-effects-scroll");
        VBox.setVgrow(statusScroll, Priority.ALWAYS);
        VBox statusBox = new VBox(8, statusCaption, statusScroll);
        statusBox.setMaxHeight(Double.MAX_VALUE);
        statusBox.getStyleClass().addAll("scoreboard-card", "status-effects-card");
        VBox.setVgrow(statusBox, Priority.ALWAYS);

        // Badges
        Label roundCaption = new Label("ROUND");
        roundCaption.getStyleClass().add("scoreboard-caption");
        HBox resources = new HBox(8, createResourceBadge(handsLabel, "Hands"),
                createResourceBadge(discardsLabel, "Discards"));
        VBox resourceBox = new VBox(6, roundCaption, resources);
        resourceBox.getStyleClass().add("scoreboard-card");

        // Preview
        VBox previewCard = new VBox(5, handTypeLabel, handScorePreviewLabel);
        previewCard.getStyleClass().add("score-preview-card");
        handTypeLabel.getStyleClass().add("hand-type-label");
        handScorePreviewLabel.getStyleClass().add("hand-score-label");

        // Container
        VBox scoreboard = new VBox(15, anteBox, targetBox, currentBox, previewCard,
                resourceBox, cashBox, statusBox);
        scoreboard.setAlignment(Pos.TOP_CENTER);
        scoreboard.getStyleClass().add("scoreboard-panel");
        setLeft(scoreboard);

        renderOccurrenceStatuses();
    }

    private void renderOccurrenceStatuses() {
        occurrenceStatusEntries.getChildren().clear();
        if (gameState.getOccurrenceStatuses().isEmpty()) {
            Label empty = new Label("No occurrence effects");
            empty.getStyleClass().add("status-effect-empty");
            occurrenceStatusEntries.getChildren().add(empty);
            return;
        }

        for (GameState.OccurrenceStatus status : gameState.getOccurrenceStatuses()) {
            Label entry = new Label(status.description());
            entry.setWrapText(true);
            entry.getStyleClass().add("status-effect-entry");
            entry.getStyleClass().add(status.description().startsWith("-")
                    ? "status-effect-negative"
                    : "status-effect-positive");
            occurrenceStatusEntries.getChildren().add(entry);
        }
    }

    private VBox createScoreCard(String caption, Label value, String iconPath, String valueClass) {
        // Label and icon
        Label title = new Label(caption);
        title.getStyleClass().add("scoreboard-caption");
        Image iconImage = loadScoreIcon(iconPath);
        ImageView icon = new ImageView(iconImage);
        icon.setFitWidth(26.4);
        icon.setFitHeight(26.4);
        value.getStyleClass().add(valueClass);
        // Icon and value
        HBox row = new HBox(8, icon, value);
        row.setAlignment(Pos.CENTER_LEFT);
        // Container
        VBox card = new VBox(4, title, row);
        card.getStyleClass().add("scoreboard-card");
        return card;
    }

    private Image loadScoreIcon(String path) {
        var url = getClass().getResource("/" + path);
        if (url == null) {
            throw new IllegalStateException("Missing scoreboard asset: " + path);
        }
        return new Image(url.toExternalForm());
    }

    private VBox createResourceBadge(Label value, String caption) {
        // Label and value
        Label title = new Label(caption);
        title.getStyleClass().add("resource-caption");
        value.getStyleClass().add("resource-value");
        // Container
        VBox badge = new VBox(3, title, value);
        badge.getStyleClass().add("resource-badge");
        return badge;
    }

    private void buildCenterArea() {
        // Equipment
        // Jokers
        Label jokerTitle = new Label("Jokers");
        jokerTitle.getStyleClass().add("section-title");
        ownedJokersContainer.setAlignment(Pos.CENTER);
        configureEquipmentSlot(ownedJokersContainer, 3,
                JokerNode.CARD_WIDTH, JokerNode.CARD_HEIGHT);

        // Tarots
        Label tarotTitle = new Label("Tarots");
        tarotTitle.getStyleClass().add("section-title");
        ownedTarotCardsContainer.setAlignment(Pos.CENTER);
        configureEquipmentSlot(ownedTarotCardsContainer, 2,
                TarotNode.CARD_WIDTH, TarotNode.CARD_HEIGHT);

        // Items
        Label itemTitle = new Label("Items");
        itemTitle.getStyleClass().add("section-title");
        itemTitle.setMaxWidth(Double.MAX_VALUE);
        itemTitle.setAlignment(Pos.CENTER);
        ownedItemsContainer.setAlignment(Pos.CENTER);
        configureEquipmentSlot(ownedItemsContainer, 3, 3);

        // Items
        VBox itemSection = new VBox(8, itemTitle, ownedItemsContainer, itemSellButtonsContainer);
        itemSection.setAlignment(Pos.TOP_CENTER);
        VBox.setMargin(itemSection, new Insets(350, 0, 0, 0));
        itemSection.setMaxWidth(Double.MAX_VALUE);
        // Inventory
        VBox inventoryPanel = new VBox(10, itemSection);
        inventoryPanel.setPadding(new Insets(12, 0, 12, 3));
        inventoryPanel.setMinWidth(0);
        inventoryPanel.setMaxWidth(Double.MAX_VALUE);
        inventoryPanel.setPrefWidth(204);
        ScrollPane inventoryScrollPane = new ScrollPane(inventoryPanel);
        inventoryScrollPane.setFitToWidth(true);
        inventoryScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        inventoryScrollPane.setMinWidth(192);
        inventoryScrollPane.setPrefWidth(204);
        inventoryScrollPane.setMaxWidth(204);
        inventoryScrollPane.getStyleClass().add("inventory-scroll-pane");
        setRight(inventoryScrollPane);

        // Play area
        // Equipment
        VBox jokerColumn = new VBox(8, jokerTitle, ownedJokersContainer);
        VBox tarotColumn = new VBox(8, tarotTitle, ownedTarotCardsContainer);
        HBox equipmentRow = new HBox(24, jokerColumn, tarotColumn);
        equipmentRow.getStyleClass().add("equipment-row");
        equipmentRow.setTranslateY(-35);

        // Hand
        handContainer.setAlignment(Pos.CENTER);
        handContainer.setSpacing(-15);
        handContainer.setMinHeight(CardNode.CARD_HEIGHT + 20);

        shopPanel.getStyleClass().add("shop-panel");
        buildShopPanel();

        playArea = new VBox(30, equipmentRow, handContainer);
        playArea.setAlignment(Pos.CENTER);
        playArea.setTranslateY(-(JokerNode.CARD_HEIGHT - CardNode.CARD_HEIGHT) / 2);
        // Play and shop
        centerLayer = new StackPane(playArea, shopPanel);
        centerLayer.setAlignment(Pos.CENTER);
        shopPanel.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        setCenter(centerLayer);
    }

    private void configureEquipmentSlot(FlowPane slot, int columns, int rows,
            double itemWidth, double itemHeight, double hgap, double vgap) {
        // Equipment slots
        double width = columns * itemWidth + (columns - 1) * hgap + 12;
        double height = rows * itemHeight + (rows - 1) * vgap + 12;
        slot.setMinSize(0, height);
        slot.setPrefSize(width, height);
        slot.setMaxSize(Double.MAX_VALUE, height);
        slot.setHgap(hgap);
        slot.setVgap(vgap);
        slot.setAlignment(Pos.CENTER);
        slot.getStyleClass().add("equipment-slot");
    }

    private void configureEquipmentSlot(HBox slot, int capacity,
            double cardWidth, double cardHeight) {
        // Card slots
        double width = capacity * cardWidth + (capacity - 1) * 12 + 12;
        double height = cardHeight + 12;
        slot.setMinSize(width, height);
        slot.setPrefSize(width, height);
        slot.setMaxSize(width, height);
        slot.setSpacing(12);
        slot.setAlignment(Pos.CENTER);
        slot.getStyleClass().add("equipment-slot");
    }

    private void configureEquipmentSlot(FlowPane slot, int hCapacity, int vCapacity) {
        // Item slots
        double width = hCapacity * ItemNode.ITEM_SIZE + (hCapacity - 1) * 10 + 24;
        double height = vCapacity * ItemNode.ITEM_SIZE + (vCapacity - 1) * 15 + 24;
        slot.setPadding(new Insets(12));
        slot.setMinSize(width, height);
        slot.setPrefSize(width, height);
        slot.setMaxSize(width, height);
        slot.setAlignment(Pos.CENTER);
        slot.getStyleClass().add("equipment-slot");
    }

    private void buildShopPanel() {
        // Offers
        // Offers
        Label title = new Label("SHOP");
        title.getStyleClass().add("shop-title");
        shopMessageLabel.getStyleClass().add("shop-message");
        Label tarotTitle = new Label("TAROT CONSUMABLES");
        tarotTitle.getStyleClass().add("shop-title");
        tarotShopMessageLabel.getStyleClass().add("shop-message");
        Label itemTitle = new Label("ITEMS");
        itemTitle.getStyleClass().add("shop-title");
        itemShopMessageLabel.getStyleClass().add("shop-message");

        VBox leftSide = new VBox(4);
        leftSide.getChildren().addAll(title, shopMessageLabel, shopOfferContainer,
                tarotTitle, tarotShopMessageLabel, tarotShopOfferContainer);

        // Items and button
        VBox rightSide = new VBox(4);
        rightSide.setMaxHeight(Double.MAX_VALUE);
        StackPane startRoundSlot = new StackPane(startRoundButton);
        startRoundSlot.setAlignment(Pos.BOTTOM_CENTER);
        StackPane.setMargin(startRoundButton, new Insets(0, 0, 12, 0));
        VBox.setVgrow(startRoundSlot, Priority.ALWAYS);
        startRoundButton.getStyleClass().add("shop-start-round-button");
        startRoundButton.setOnAction(event -> startRound());
        rightSide.getChildren().addAll(
                itemTitle, itemShopMessageLabel, itemShopOfferContainer, startRoundSlot);

        shopOfferContainer.setAlignment(Pos.CENTER);
        tarotShopOfferContainer.setAlignment(Pos.CENTER);
        itemShopOfferContainer.setAlignment(Pos.TOP_CENTER);
        rerollShopOffers();
        // Shop
        shopPanel.getChildren().addAll(leftSide, rightSide);
    }

    private void buildBottomArea() {
        // Actions
        // Button
        playButton.getStyleClass().add("btn-primary");
        playButton.getStyleClass().add("play-hand-button");
        discardButton.getStyleClass().add("btn-danger");
        sortRankButton.getStyleClass().add("btn-secondary");
        sortSuitButton.getStyleClass().add("btn-secondary");
        playButton.setOnAction(event -> handlePlayHand());
        discardButton.setOnAction(event -> handleDiscard());

        // Buttons
        sortRankButton.setOnAction(event -> {
            System.out.println("[UI] Sort Rank clicked.");
            gameState.sortHandByRank();
            renderHand();
        });
        sortSuitButton.setOnAction(event -> {
            System.out.println("[UI] Sort Suit clicked.");
            gameState.sortHandBySuit();
            renderHand();
        });

        // Container
        VBox actionBar = new VBox(10);
        actionBar.setAlignment(Pos.CENTER);
        HBox rightActions = new HBox(8, discardButton, sortRankButton, sortSuitButton);
        rightActions.setAlignment(Pos.CENTER);
        actionBar.setAlignment(Pos.CENTER);
        actionBar.getChildren().addAll(playButton, rightActions);
        actionBar.getStyleClass().add("hand-action-bar");
        setBottom(actionBar);
    }

    private void handleCardSelection(CardNode node) {
        // Enforce the poker hand maximum before toggling a new selection on.
        if (!node.isSelected() && getSelectedCards().size() >= 5) {
            System.out.println("[UI] Selection rejected: maximum of 5 cards is already selected.");
            return;
        }

        node.toggleSelection();
        List<Card> selected = getSelectedCards();
        System.out.println("[UI] Card selection changed: selected=" + selected.size() + "/5");
        updateHandPreview();
    }

    private void handlePlayHand() {
        // Play
        List<Card> selected = getSelectedCards();
        try {
            List<Card> held = new ArrayList<>(gameState.getHand());
            held.removeAll(selected);
            System.out.println("[UI] Play clicked: selected=" + selected.size() + ", held=" + held.size());

            // Validate and commit the play before scoring so rejected actions
            // cannot add score or consume cards.
            gameState.playSelectedCards(selected);
            long score = ScoringEngine.calculateScore(
                    selected,
                    held,
                    gameState.getOwnedJokers(),
                    gameState);
            gameState.addScore(score);
            System.out.println("[UI] Score applied: +" + score + " | total=" + gameState.getCurrentScore());

            if (gameState.isRoundWon()) {
                int ante = gameState.getAnte();
                long scoreTotal = gameState.getCurrentScore();
                long targetScore = gameState.getTargetScore();
                int cashBeforeEnd = gameState.getCash();
                gameState.endRound();
                int cashEarned = gameState.getCash() - cashBeforeEnd;
                showRoundSummary(
                        "ANTE " + ante + " CLEARED",
                        shopPreparationMessage(),
                        "Score: " + scoreTotal + " / " + targetScore,
                        "Cash earned: +$" + cashEarned,
                        "Cash balance: $" + gameState.getCash(),
                        "Best hand this run: " + gameState.getHighestHandScore(),
                        "Highest round score: " + gameState.getHighestRoundScore());
                // Occurrences
                // Invoke new Occurrence implementations here after endRound().
            } else if (gameState.isGameOver()) {
                showGameOverScreen();
            } else {
                gameState.refillHand();
            }
            refreshUI();
        } catch (InvalidGameActionException exception) {
            System.out.println("[UI] Play rejected: " + exception.getMessage());
            gamePopup.createPopup("Play rejected", exception.getMessage());
        }
    }

    private void handleDiscard() {
        List<Card> selected = getSelectedCards();
        try {
            System.out.println("[UI] Discard clicked: selected=" + selected.size());
            gameState.discardSelectedCards(selected);
            refreshUI();
        } catch (InvalidGameActionException exception) {
            System.out.println("[UI] Discard rejected: " + exception.getMessage());
            gamePopup.createPopup("Discard rejected", exception.getMessage());
        }
    }

    private void updateHandPreview() {
        // Preview uses BasePokerEngine so UI inspection never consumes sockets.
        List<Card> selected = getSelectedCards();
        if (selected.isEmpty()) {
            handTypeLabel.setText(gameState.isRoundActive() ? "Select 1 to 5 cards" : "Start a round to play");
            double baseMultModifier = gameState.getBaseMultModifier();
            handScorePreviewLabel.setText(baseMultModifier == 0
                    ? "0 Chips  x  0 Mult = 0 "
                    : String.format("Base Mult Bonus: +%.1f", baseMultModifier));
            System.out.println("[PREVIEW] selected=0 | chips=0 | mult=0.0 | score=0");
            return;
        }
        if (selected.size() > 5) {
            handTypeLabel.setText("Too many cards selected! (Max 5)");
            handScorePreviewLabel.setText("[ - ]");
            return;
        }

        BasePokerEngine.ScoreResult result =
                BasePokerEngine.evaluateAndScore(selected, gameState);
        handTypeLabel.setText(result.handType.getDisplayName());
        handScorePreviewLabel.setText(String.format(
                "[ %d Chips  x  %.1f Mult = %d ]",
                result.totalChips, result.mult, result.finalScore));
        System.out.printf("[PREVIEW] selected=%d | hand=%s | baseChips=%d | cardChips=%d"
                        + " | totalChips=%d | mult=%.2f | score=%d%n",
                selected.size(), result.handType.getDisplayName(), result.baseChips,
                result.cardChips, result.totalChips, result.mult, result.finalScore);
    }

    public void refreshUI() {
        // Updates
        anteLabel.setText("Ante: " + gameState.getAnte());
        targetLabel.setText("Target: " + gameState.getTargetScore());
        scoreLabel.setText("Score: " + gameState.getCurrentScore());
        cashLabel.setText("Cash: $" + gameState.getCash());
        handsLabel.setText("Hands: " + gameState.getHandsRemaining());
        discardsLabel.setText("Discards: " + gameState.getDiscardsRemaining());
        renderOccurrenceStatuses();
        renderHand();
        renderJokers();
        renderTarotCards();
        renderItems();
        updateHandPreview();
        updateShop();
        updateRoundState();
        checkNotification();
    }

    private void renderHand() {
        // Recreate nodes so the rendered order mirrors the model hand order.
        // Cards
        handContainer.getChildren().clear();
        activeCardNodes.clear();
        for (Card card : gameState.getHand()) {
            CardNode node = new CardNode(card);
            node.setOnMouseClicked(event -> handleCardSelection(node));
            activeCardNodes.add(node);
            handContainer.getChildren().add(node);
        }
    }

    private void renderJokers() {
        // Jokers
        ownedJokersContainer.getChildren().clear();
        if (gameState.getOwnedJokers().isEmpty()) {
            // Empty state
            Label empty = new Label("No active jokers. Buy one in the shop.");
            empty.getStyleClass().add("empty-jokers");
            ownedJokersContainer.getChildren().add(empty);
            return;
        }

        for (Joker joker : gameState.getOwnedJokers()) {
            // Joker
            JokerNode node = new JokerNode(joker,
                    () -> sellJoker(joker));
            node.setOnDragOver(event -> {
                if (
                    event.getGestureSource() instanceof JokerNode source && source != node ||
                    event.getGestureSource() instanceof ItemNode
                ) {
                    event.acceptTransferModes(TransferMode.MOVE);
                }
                event.consume();
            });
            node.setOnDragDropped(event -> {
                if (event.getGestureSource() instanceof JokerNode source && source != node) {
                    int targetIndex = ownedJokersContainer.getChildren().indexOf(node);
                    gameState.moveJoker(source.getJoker(), targetIndex);
                    System.out.println("[UI] Joker dragged to slot " + (targetIndex + 1));
                    renderJokers();
                    event.setDropCompleted(true);
                }
                else if (event.getGestureSource() instanceof ItemNode source) {
                    try{
                        gameState.socketItemToJoker(source.getItem(), node.getJoker());
                    }
                    catch(InvalidGameActionException exception){
                        gamePopup.createPopup("Socket rejected", exception.getMessage());
                    }
                    finally{
                        renderJokers();
                        renderItems();
                        event.setDropCompleted(true);
                    }
                } else {
                    event.setDropCompleted(false);
                }
                event.consume();
            });
            // Buttons
            node.attachUnequip(
                (item) -> {
                    gameState.unSocketItemFromJoker(item, joker);
                    renderJokers();
                    renderItems();
            });
            ownedJokersContainer.getChildren().add(node);
        }
    }

    private void renderTarotCards() {
        // Tarots
        ownedTarotCardsContainer.getChildren().clear();
        if (gameState.getOwnedTarotCards().isEmpty()) {
            // Empty state
            Label empty = new Label("No Tarot cards | "
                    + gameState.getOwnedTarotCards().size() + "/" + gameState.getMaxTarotCards() + " slots");
            empty.getStyleClass().add("empty-jokers");
            ownedTarotCardsContainer.getChildren().add(empty);
            return;
        }

        for (TarotCards tarotCard : gameState.getOwnedTarotCards()) {
            ownedTarotCardsContainer.getChildren().add(
                    new TarotNode(tarotCard, () -> useTarotCard(tarotCard), () -> sellTarotCard(tarotCard)));
        }
    }

    private void renderItems() {
        // Items
        ownedItemsContainer.getChildren().clear();
        itemSellButtonsContainer.getChildren().clear();
        if (gameState.getOwnedItems().isEmpty()) {
            // Empty state
            Label empty = new Label("No Items \n"
                    + gameState.getOwnedItems().size() + "/" + gameState.getMaxItems() + " slots");
            empty.getStyleClass().add("empty-jokers");
            ownedItemsContainer.getChildren().add(empty);
            return;
        }

        Map<Button, ItemNode> sellButtonsAndNode = new LinkedHashMap<>();
        for (Item item : gameState.getOwnedItems()) {
            ItemNode node = new ItemNode(item, ()->sellItem(item), sellButtonsAndNode);
            Button sellButton = node.getSellButton();
            sellButtonsAndNode.put(sellButton, node);
            ownedItemsContainer.getChildren().add(node);
            itemSellButtonsContainer.getChildren().add(sellButton);
        }
    }

    private List<Card> getSelectedCards() {
        List<Card> selected = new ArrayList<>();
        for (CardNode node : activeCardNodes) {
            if (node.isSelected()) {
                selected.add(node.getCard());
            }
        }
        return selected;
    }

    private void startRound() {
        // Round
        if (gameState.isRoundActive()) {
            return;
        }
        if (centerLayer.getChildren().stream().anyMatch(node -> node instanceof OccurrenceSelectionView)) {
            return;
        }

        closeAllOverlays();
        // Initialize the round model before resolving the occurrence. Pre-round
        // rewards such as extra discards or cash then apply to the live round
        // instead of being overwritten by startRound()'s resource reset.
        try {
            if (!firstRoundStarted) {
                gameState.startRound(GameState.getTargetScoreForAnte(1), 4, 3);
                firstRoundStarted = true;
            } else {
                gameState.startNextRound();
            }
        } catch (InvalidGameActionException exception) {
            System.out.println("[UI] Round start rejected: " + exception.getMessage());
            gamePopup.createPopup("Round Start rejected", exception.getMessage());
            startRoundButton.setDisable(false);
            return;
        }
        shopOpen = false;
        shopPanel.setVisible(false);
        shopPanel.setManaged(false);
        startRoundButton.setDisable(true);
        refreshUI();

        // Occurrence
        OccurrenceSelectionView occurrenceView =
                new OccurrenceSelectionView(gameState, this::beginRoundAfterOccurrence);
        centerLayer.getChildren().add(occurrenceView);
        occurrenceView.toFront();
        System.out.println("[UI] Round initialized; pre-round occurrence selection opened.");
    }

    private void beginRoundAfterOccurrence() {
        centerLayer.getChildren().removeIf(node -> node instanceof OccurrenceSelectionView);
        shopOpen = false;
        startRoundButton.setDisable(gameState.isRoundActive());
        System.out.println("[UI] Pre-round occurrence resolved. Round is in progress.");
        refreshUI();
    }

    private void toggleShop() {
        if (!gameState.isShopAccessible()) {
            System.out.println("[UI] Shop rejected: shop is only available before or after a round.");
            return;
        }
        if (activeRoundSummary != null) {
            closeRoundSummaryAndOpenShop();
            return;
        }
        shopOpen = !shopOpen;
        System.out.println("[UI] Shop toggled: open=" + shopOpen);
        updateShop();
        updateRoundState();
    }

    private void showRoundSummary(String title, String message, String... details) {
        // Summary
        shopOpen = false;
        updateShop();
        RoundSummaryView summary = new RoundSummaryView(
                title, message, this::closeRoundSummaryAndOpenShop, details);
        activeRoundSummary = summary;
        centerLayer.getChildren().add(summary);
        summary.toFront();
        updateRoundState();
    }

    private String shopPreparationMessage() {
        return "Visit the Shop to prepare for "
                + (firstRoundStarted ? "the next round." : "your first round.");
    }

    private void closeRoundSummaryAndOpenShop() {
        if (activeRoundSummary != null) {
            centerLayer.getChildren().remove(activeRoundSummary);
            activeRoundSummary = null;
        }
        shopOpen = gameState.isShopAccessible();
        updateShop();
        updateRoundState();
    }

    private void closeAllOverlays() {
        centerLayer.getChildren().removeIf(node -> node != playArea && node != shopPanel);
        activeRoundSummary = null;
        activeGameOverPopup = null;
        gamePopup.closeAll();
    }

    private void showGameOverScreen() {
        shopOpen = false;
        shopPanel.setVisible(false);
        shopPanel.setManaged(false);
        updateRoundState();
        GameOverPopup popup = new GameOverPopup(
                gameState, this::restartRun, this::quitToMenu);
        activeGameOverPopup = popup;
        centerLayer.getChildren().add(popup);
        popup.toFront();
    }

    private void restartRun() {
        closeAllOverlays();
        gameState.resetRun();
        firstRoundStarted = false;
        shopOpen = false;
        rerollShopOffers();
        refreshUI();
        showRoundSummary(
                "READY FOR ANTE 1",
                shopPreparationMessage(),
                "Starting cash: $" + gameState.getCash());
    }

    private void quitToMenu() {
        if (getScene() != null && getScene().getWindow() instanceof Stage stage) {
            stage.close();
        }
    }

    private void updateShop() {
        // Shop visibility is gated by model round state, not just a UI toggle.
        // Shop
        boolean accessible = gameState.isShopAccessible();
        boolean visible = accessible && shopOpen;
        shopPanel.setVisible(visible);
        shopPanel.setManaged(visible);
        shopButton.setDisable(!accessible);
        for (Map.Entry<Joker, Button> entry : shopBuyButtons.entrySet()) {
            Joker offer = entry.getKey();
            int offerCost = offer.getShopCost();
            Button buyButton = entry.getValue();
            buyButton.setText("Buy " + offer.getName() + " ($" + offerCost + ")");
            buyButton.setDisable(
                    !accessible
                            || gameState.getCash() < offerCost
                            || gameState.getOwnedJokers().size() >= gameState.getMaxJokers());
        }
        for (Map.Entry<TarotCards, Button> entry : tarotBuyButtons.entrySet()) {
            TarotCards offer = entry.getKey();
            int offerCost = offer.getShopCost();
            Button buyButton = entry.getValue();
            buyButton.setText("Buy " + offer.getName() + " ($" + offerCost + ")");
            buyButton.setDisable(
                    !accessible
                            || gameState.getCash() < offerCost
                            || gameState.getOwnedTarotCards().size() >= gameState.getMaxTarotCards());
        }
        for (Map.Entry<Item, Button> entry : itemBuyButtons.entrySet()) {
            Item offer = entry.getKey();
            int offerCost = offer.getShopCost();
            Button buyButton = entry.getValue();
            buyButton.setText("Buy " + offer.getName() + " ($" + offerCost + ")");
            buyButton.setDisable(
                    !accessible
                            || gameState.getCash() < offerCost
                            || gameState.getOwnedItems().size() >= gameState.getMaxItems());
        }
        shopMessageLabel.setText("Choose an offer | "
                + gameState.getOwnedJokers().size() + "/" + gameState.getMaxJokers() + " slots used");
        tarotShopMessageLabel.setText(tarotShopOffers.isEmpty()
                ? "No Tarot cards are registered yet."
                : "Choose an offer | " + gameState.getOwnedTarotCards().size()
                        + "/" + gameState.getMaxTarotCards() + " slots used");
        itemShopMessageLabel.setText("Choose an offer | "
                + gameState.getOwnedItems().size() + "/" + gameState.getMaxItems() + " slots used");
    }

    private void rerollShopOffers() {
        shopOffers.clear();
        shopOffers.addAll(Joker.createShopOffers(MAX_SHOP_OFFERS));
        tarotShopOffers.clear();
        tarotShopOffers.addAll(TarotCards.createShopOffers(MAX_SHOP_OFFERS));
        itemShopOffers.clear();
        itemShopOffers.addAll(Item.createShopOffers(MAX_SHOP_OFFERS));
        renderShopOffers();
    }

    private void renderShopOffers() {
        // Rebuild the offer cards from the registered equipment data.
        // Offers
        shopOfferContainer.getChildren().clear();
        shopBuyButtons.clear();
        for (Joker offer : shopOffers) {
            // Label
            Label description = new Label(offer.getDescription());
            description.getStyleClass().add("shop-message");
            description.setWrapText(true);
            description.setMaxWidth(150);

            // Button
            Button buyButton = new Button();
            buyButton.getStyleClass().add("btn-primary");
            buyButton.setOnAction(event -> buyShopOffer(offer));
            shopBuyButtons.put(offer, buyButton);

            // Container
            VBox offerCard = new VBox(6, new JokerNode(offer), description, buyButton);
            offerCard.getStyleClass().add("shop-offer");
            offerCard.setAlignment(Pos.CENTER);
            shopOfferContainer.getChildren().add(offerCard);
        }

        // Offers
        tarotShopOfferContainer.getChildren().clear();
        tarotBuyButtons.clear();
        for (TarotCards offer : tarotShopOffers) {
            // Label
            Label description = new Label(offer.getDescription());
            description.getStyleClass().add("shop-message");
            description.setWrapText(true);
            description.setMaxWidth(150);

            // Button
            Button buyButton = new Button();
            buyButton.getStyleClass().add("btn-primary");
            buyButton.setOnAction(event -> buyTarotOffer(offer));
            tarotBuyButtons.put(offer, buyButton);

            // Container
            VBox offerCard = new VBox(6, new TarotNode(offer), description, buyButton);
            offerCard.getStyleClass().add("shop-offer");
            offerCard.setAlignment(Pos.CENTER);
            tarotShopOfferContainer.getChildren().add(offerCard);
        }

        // Offers
        itemShopOfferContainer.getChildren().clear();
        itemBuyButtons.clear();
        for (Item offer : itemShopOffers) {
            // Label
            Label description = new Label(offer.getDescription());
            description.getStyleClass().add("shop-message");
            description.setWrapText(true);
            description.setMaxWidth(150);

            // Button
            Button buyButton = new Button();
            buyButton.getStyleClass().add("btn-primary");
            buyButton.setOnAction(event -> buyItemOffer(offer));
            itemBuyButtons.put(offer, buyButton);

            // Container
            VBox offerCard = new VBox(6, new ItemNode(offer), description, buyButton);
            offerCard.getStyleClass().add("shop-offer");
            offerCard.setAlignment(Pos.CENTER);
            itemShopOfferContainer.getChildren().add(offerCard);
        }
    }

    private void buyShopOffer(Joker offer) {
        System.out.println("[UI] Buy " + offer.getName() + " clicked.");
        try {
            if (Shop.purchaseJoker(gameState, offer)) {
                rerollShopOffers();
                refreshUI();
            }
        } catch (InvalidGameActionException exception) {
            System.out.println("[UI] Joker purchase rejected: " + exception.getMessage());
            gamePopup.createPopup("Purchase rejected", exception.getMessage());
        }
    }

    private void buyTarotOffer(TarotCards offer) {
        System.out.println("[UI] Buy Tarot " + offer.getName() + " clicked.");
        try {
            if (Shop.purchaseTarotCard(gameState, offer)) {
                rerollShopOffers();
                refreshUI();
            }
        } catch (InvalidGameActionException exception) {
            System.out.println("[UI] Tarot purchase rejected: " + exception.getMessage());
            gamePopup.createPopup("Purchase rejected", exception.getMessage());
        }
    }

    private void buyItemOffer(Item offer) {
        System.out.println("[UI] Buy Item " + offer.getName() + " clicked.");
        try {
            if (Shop.purchaseItem(gameState, offer)) {
                rerollShopOffers();
                refreshUI();
            }
        } catch (InvalidGameActionException exception) {
            System.out.println("[UI] Item purchase rejected: " + exception.getMessage());
            gamePopup.createPopup("Purchase rejected", exception.getMessage());
        }
    }

    private void useTarotCard(TarotCards tarotCard) {
        System.out.println("[UI] Use Tarot " + tarotCard.getName() + " clicked.");
        try {
            if (gameState.useTarotCard(tarotCard, getSelectedCards())) {
                refreshUI();
            }
        } catch (InvalidGameActionException exception) {
            System.out.println("[UI] Tarot rejected: " + exception.getMessage());
            gamePopup.createPopup("Tarot rejected", exception.getMessage());
        }
    }

    private void sellJoker(Joker joker) {
        if (gameState.sellJoker(joker)) {
            refreshUI();
        }
    }

    private void sellTarotCard(TarotCards tarotCards) {
        if (gameState.sellTarotCard(tarotCards)) {
            refreshUI();
        }
    }

    private void sellItem(Item item) {
        if (gameState.sellItem(item)) {
            refreshUI();
        }
    }

    private void updateRoundState() {
        boolean active = gameState.isRoundActive();
        playButton.setDisable(!active || gameState.getHandsRemaining() <= 0 || gameState.isGameOver());
        discardButton.setDisable(!active || gameState.getDiscardsRemaining() <= 0 || gameState.isGameOver());
        startRoundButton.setDisable(active || gameState.isGameOver());

        if (!active) {
            if (gameState.isRoundWon()) {
                handTypeLabel.setText(shopOpen
                        ? "ROUND CLEARED - SHOP OPEN"
                        : "ROUND CLEARED");
            } else if (firstRoundStarted) {
                handTypeLabel.setText(shopOpen ? "ROUND OVER - SHOP OPEN" : "ROUND OVER");
            } else {
                handTypeLabel.setText(shopOpen ? "SHOP OPEN BEFORE ROUND" : "READY FOR ANTE 1");
            }
        }
    }

    private void checkNotification(){
        List<Map<String, String>> notifications = gameState.getNotifications();
        while(!notifications.isEmpty()){
            Map<String, String> notify = notifications.getFirst();
            switch(notify.size()){
                case 3 -> gamePopup.createPopup(notify.get("header"), notify.get("message"), notify.get("asset"));
                case 2 -> gamePopup.createPopup(notify.get("header"), notify.get("message"));
                case 1 -> gamePopup.createPopup(null, notify.get("message"));
                default -> gamePopup.createPopup("Popup", "Something Happened!");
            }
            notifications.removeFirst();
        }
    }

    private static Label createHeaderLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("header-stat");
        return label;
    }

    private static Label createStatLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("stat-label");
        return label;
    }
}
