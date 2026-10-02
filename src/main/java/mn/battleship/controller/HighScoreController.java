package mn.battleship.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import mn.battleship.Main;
import mn.battleship.service.ScoreService;

public class HighScoreController {
    @FXML private ListView<String> scoreList;
    private final ScoreService scoreService = new ScoreService();

    @FXML public void initialize() {
        try {
            scoreList.getItems().setAll(scoreService.highScores());
            if (scoreList.getItems().isEmpty()) scoreList.getItems().add("Одоогоор high score байхгүй байна.");
        } catch (Exception e) {
            scoreList.getItems().add("Database уншихад алдаа гарлаа: " + e.getMessage());
        }
    }

    @FXML private void back() { Main.showMainMenu(); }
}
