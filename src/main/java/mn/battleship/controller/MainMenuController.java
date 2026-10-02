package mn.battleship.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextInputDialog;
import mn.battleship.Main;
import mn.battleship.service.GameService;
import mn.battleship.util.AlertUtil;
import java.util.Optional;

public class MainMenuController {
    private final GameService gameService = new GameService();

    @FXML
    private void startGame() {
        try {
            String p1 = askName("Player 1 нэр");
            if (p1 == null) return;
            String p2 = askName("Player 2 нэр");
            if (p2 == null) return;
            gameService.createNewGame(p1, p2);
            Main.setScene("game.fxml", "Battleship - Game");
        } catch (Exception e) {
            AlertUtil.error("Database алдаа", "MySQL холболт болон schema.sql ажилласан эсэхээ шалгана уу.\n" + e.getMessage());
        }
    }

    private String askName(String title) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText("Нэр оруулна уу:");
        Optional<String> result = dialog.showAndWait();
        return result.map(String::trim).filter(s -> !s.isBlank()).orElse(null);
    }

    @FXML private void showRules() { Main.setScene("rules.fxml", "Battleship - Rules"); }
    @FXML private void showHighScore() { Main.setScene("high-score.fxml", "Battleship - High Score"); }
    @FXML private void exit() { System.exit(0); }
}
