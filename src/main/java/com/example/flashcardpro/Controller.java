package com.example.flashcardpro;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.geometry.Insets;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.scene.Node;
import java.io.File;
import java.util.List;
import java.util.Optional;

public class Controller {
    @FXML private Button addCardBtn;
    @FXML private Button reviewBtn;
    @FXML private Button saveBtn;
    @FXML private Button loadBtn;
    @FXML private Button statsBtn;
    @FXML private Text dueCardsLabel;
    @FXML private Text masteredLabel;
    @FXML private Text totalCardsLabel;

    private Deck deck = new Deck();

    @FXML
    public void initialize() {
        updateStats();

        addCardBtn.setOnAction(e -> showAddCardDialog());
        reviewBtn.setOnAction(e -> startReviewSession());
        saveBtn.setOnAction(e -> saveDeck());
        loadBtn.setOnAction(e -> loadDeck());
        statsBtn.setOnAction(e -> showDetailedStats());
    }

    private void showAddCardDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("📝 Add New Flashcard");
        dialog.setHeaderText("Create a new flashcard");

        // Set the button types
        ButtonType addButtonType = new ButtonType("Add Card", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        // Create the form
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField questionField = new TextField();
        questionField.setPromptText("Enter your question...");
        questionField.setStyle("-fx-font-size: 14px; -fx-padding: 10;");

        TextArea answerArea = new TextArea();
        answerArea.setPromptText("Enter the answer...");
        answerArea.setPrefRowCount(3);
        answerArea.setStyle("-fx-font-size: 14px; -fx-padding: 10;");

        grid.add(new Label("Question:"), 0, 0);
        grid.add(questionField, 1, 0);
        grid.add(new Label("Answer:"), 0, 1);
        grid.add(answerArea, 1, 1);

        // Enable/Disable add button depending on whether fields are filled
        Node addButton = dialog.getDialogPane().lookupButton(addButtonType);
        addButton.setDisable(true);

        questionField.textProperty().addListener((observable, oldValue, newValue) -> {
            addButton.setDisable(newValue.trim().isEmpty() || answerArea.getText().trim().isEmpty());
        });

        answerArea.textProperty().addListener((observable, oldValue, newValue) -> {
            addButton.setDisable(newValue.trim().isEmpty() || questionField.getText().trim().isEmpty());
        });

        dialog.getDialogPane().setContent(grid);

        // Request focus on the question field by default
        Platform.runLater(() -> questionField.requestFocus());

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == addButtonType) {
            String question = questionField.getText().trim();
            String answer = answerArea.getText().trim();

            if (!question.isEmpty() && !answer.isEmpty()) {
                Flashcard newCard = new Flashcard(question, answer);
                deck.addCard(newCard);
                showSuccessAlert("✅ Card Added", "Flashcard has been added successfully!");
                updateStats();
            }
        }
    }

    private void startReviewSession() {
        List<Flashcard> dueCards = deck.getDueCards();

        if (dueCards.isEmpty()) {
            showInfoAlert("🎉 All Caught Up!", "No cards are due for review today.\nGreat job staying on top of your studies!");
            return;
        }

        showInfoAlert("📚 Review Session", "Starting review session with " + dueCards.size() + " card(s).");

        for (Flashcard card : dueCards) {
            if (!reviewSingleCard(card)) {
                break; // User cancelled the review session
            }
        }

        showSuccessAlert("🎓 Review Complete!",
                "Review session finished!\n" +
                        "Cards reviewed: " + dueCards.size() + "\n" +
                        "Mastered cards: " + deck.countMasteredCards());

        updateStats();
    }

    private boolean reviewSingleCard(Flashcard card) {
        // Show question first
        Alert questionAlert = new Alert(AlertType.INFORMATION);
        questionAlert.setTitle("📝 Question");
        questionAlert.setHeaderText("Review Time!");
        questionAlert.setContentText("Q: " + card.getQuestion() + "\n\nThink about your answer, then click OK to see the correct answer.");

        Optional<ButtonType> questionResult = questionAlert.showAndWait();
        if (questionResult.isEmpty() || questionResult.get() != ButtonType.OK) {
            return false; // User cancelled
        }

        // Show answer and get user response
        Dialog<ButtonType> answerDialog = new Dialog<>();
        answerDialog.setTitle("💡 Answer");
        answerDialog.setHeaderText("Here's the correct answer:");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Text answerText = new Text("A: " + card.getAnswer());
        answerText.setFont(Font.font(14));
        answerText.setWrappingWidth(400);

        Text questionText = new Text("Did you get it right?");
        questionText.setFont(Font.font("System Bold", 16));

        content.getChildren().addAll(answerText, questionText);
        answerDialog.getDialogPane().setContent(content);

        ButtonType correctBtn = new ButtonType("✅ Correct", ButtonBar.ButtonData.YES);
        ButtonType incorrectBtn = new ButtonType("❌ Incorrect", ButtonBar.ButtonData.NO);
        ButtonType cancelBtn = new ButtonType("Cancel Review", ButtonBar.ButtonData.CANCEL_CLOSE);

        answerDialog.getDialogPane().getButtonTypes().addAll(correctBtn, incorrectBtn, cancelBtn);

        Optional<ButtonType> result = answerDialog.showAndWait();

        if (result.isPresent()) {
            if (result.get() == correctBtn) {
                card.markCorrect();
                showQuickInfo("✅ Correct! Box: " + card.getBox());
            } else if (result.get() == incorrectBtn) {
                card.markIncorrect();
                showQuickInfo("❌ Review again tomorrow. Back to Box 1.");
            } else {
                return false; // Cancel review
            }
        } else {
            return false; // Dialog closed
        }

        return true;
    }

    private void saveDeck() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Flashcard Deck");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );
        fileChooser.setInitialFileName("my_flashcards.txt");

        Stage stage = (Stage) saveBtn.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            deck.saveToFile(file.getAbsolutePath());
            showSuccessAlert("💾 Saved Successfully", "Deck saved to: " + file.getName());
        }
    }

    private void loadDeck() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Flashcard Deck");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Text Files", "*.txt")
        );

        Stage stage = (Stage) loadBtn.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            deck.loadFromFile(file.getAbsolutePath());
            showSuccessAlert("📂 Loaded Successfully", "Deck loaded from: " + file.getName());
            updateStats();
        }
    }

    private void showDetailedStats() {
        long totalCards = deck.getTotalCards();
        long dueCards = deck.getDueCards().size();
        long masteredCards = deck.countMasteredCards();

        double masteryPercentage = totalCards > 0 ? (double) masteredCards / totalCards * 100 : 0;

        String statsMessage = String.format(
                "📊 Your Learning Statistics\n\n" +
                        "Total Cards: %d\n" +
                        "Cards Due Today: %d\n" +
                        "Mastered Cards: %d\n" +
                        "Mastery Rate: %.1f%%\n\n" +
                        "%s",
                totalCards, dueCards, masteredCards, masteryPercentage,
                getMotivationalMessage(masteryPercentage)
        );

        showInfoAlert("📈 Detailed Statistics", statsMessage);
    }

    private String getMotivationalMessage(double percentage) {
        if (percentage >= 80) {
            return "🎉 Excellent! You're mastering your material!";
        } else if (percentage >= 60) {
            return "💪 Great progress! Keep up the good work!";
        } else if (percentage >= 40) {
            return "📚 You're making steady progress!";
        } else if (percentage >= 20) {
            return "🌱 Every expert was once a beginner. Keep studying!";
        } else {
            return "🚀 Just getting started? You've got this!";
        }
    }

    private void updateStats() {
        if (dueCardsLabel != null && masteredLabel != null && totalCardsLabel != null) {
            totalCardsLabel.setText(String.valueOf(deck.getTotalCards()));
            dueCardsLabel.setText(String.valueOf(deck.getDueCards().size()));
            masteredLabel.setText(String.valueOf(deck.countMasteredCards()));
        }
    }

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-font-size: 14px;");
        alert.showAndWait();
    }

    private void showInfoAlert(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-font-size: 14px;");
        alert.showAndWait();
    }

    private void showQuickInfo(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Review Feedback");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-font-size: 14px;");

        // Simple alert without animation for compatibility
        alert.showAndWait();
    }
}