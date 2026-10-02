package mn.battleship.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import mn.battleship.Main;
import mn.battleship.service.GameSession;

public class GameOverController {
    @FXML private Label winnerLabel;
    @FXML private Label totalShotsLabel;
    @FXML private Label hitsLabel;
    @FXML private Label sunkLabel;

    @FXML public void initialize() {
        String winner = GameSession.getWinner() == null ? "Тодорхойгүй" : GameSession.getWinner().getPlayerName();
        winnerLabel.setText("Ялагч: " + winner);
        totalShotsLabel.setText("Нийт буудалт: " + GameSession.getTotalShots());
        hitsLabel.setText("Шархдуулсан: " + GameSession.getHitCount());
        sunkLabel.setText("Сөнөөсөн онгоц: " + GameSession.getSunkCount());
    }

    @FXML private void playAgain() { Main.showMainMenu(); }
    @FXML private void mainMenu() { Main.showMainMenu(); }
}
