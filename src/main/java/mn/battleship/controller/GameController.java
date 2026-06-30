package mn.battleship.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import mn.battleship.Main;
import mn.battleship.dao.ShipDAO;
import mn.battleship.dao.ShotDAO;
import mn.battleship.model.*;
import mn.battleship.service.*;
import mn.battleship.util.AlertUtil;
import java.util.ArrayList;
import java.util.List;

public class GameController {
    @FXML private GridPane ownBoard;
    @FXML private GridPane targetBoard;
    @FXML private Label phaseLabel;
    @FXML private Label currentPlayerLabel;
    @FXML private Label messageLabel;
    @FXML private Label remainingShipsLabel;
    @FXML private Button rotateButton;
    @FXML private Button finishSetupButton;

    private final ShipPlacementService placementService = new ShipPlacementService();
    private final ShotService shotService = new ShotService();
    private final GameService gameService = new GameService();
    private final ShipDAO shipDAO = new ShipDAO();
    private final ShotDAO shotDAO = new ShotDAO();

    private Direction selectedDirection = Direction.HORIZONTAL;
    private int setupPlayerIndex = 1;
    private int shipIndex = 0;
    private final List<Ship> p1Placed = new ArrayList<>();
    private final List<Ship> p2Placed = new ArrayList<>();
    private final List<Ship> shipTypes = placementService.defaultShips();
    private boolean playing = false;

    @FXML public void initialize() {
        drawBoards();
        updateLabels("Setup эхэллээ. " + GameSession.getPlayer1().getPlayerName() + " онгоцоо байрлуулна.");
    }

    @FXML private void rotate() {
        selectedDirection = selectedDirection == Direction.HORIZONTAL ? Direction.VERTICAL : Direction.HORIZONTAL;
        rotateButton.setText("Чиглэл: " + (selectedDirection == Direction.HORIZONTAL ? "Horizontal" : "Vertical"));
    }

    @FXML private void finishSetup() {
        if (!playing) {
            AlertUtil.info("Setup", "Бүх онгоцоо байршуулсны дараа тоглоом автоматаар эхэлнэ.");
        }
    }

    private void drawBoards() {
        ownBoard.getChildren().clear();
        targetBoard.getChildren().clear();
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                Button own = cellButton(r, c);
                int row = r, col = c;
                own.setOnAction(e -> handleOwnBoardClick(row, col));
                ownBoard.add(own, c, r);

                Button target = cellButton(r, c);
                target.setOnAction(e -> handleTargetClick(row, col));
                targetBoard.add(target, c, r);
            }
        }
        renderBoards();
    }

    private Button cellButton(int r, int c) {
        Button b = new Button(String.valueOf((char)('A' + r)) + (c + 1));
        b.setPrefSize(52, 42);
        b.setAlignment(Pos.CENTER);
        b.setStyle("-fx-font-size: 10px; -fx-background-color: #eef4ff; -fx-border-color: #667085;");
        return b;
    }

    private void handleOwnBoardClick(int row, int col) {
        if (playing) return;
        try {
            Player setupPlayer = setupPlayerIndex == 1 ? GameSession.getPlayer1() : GameSession.getPlayer2();
            List<Ship> placed = setupPlayerIndex == 1 ? p1Placed : p2Placed;
            Ship current = shipTypes.get(shipIndex);
            placementService.placeShip(GameSession.getGame().getId(), setupPlayer.getId(), current.getShipName(), current.getSize(), row, col, selectedDirection, placed);
            shipIndex++;

            if (shipIndex >= shipTypes.size()) {
                if (setupPlayerIndex == 1) {
                    setupPlayerIndex = 2;
                    shipIndex = 0;
                    updateLabels(GameSession.getPlayer2().getPlayerName() + " онгоцоо байрлуулна.");
                } else {
                    gameService.startPlaying();
                    playing = true;
                    rotateButton.setDisable(true);
                    finishSetupButton.setDisable(true);
                    updateLabels("Тоглоом эхэллээ. " + GameSession.getCurrentPlayer().getPlayerName() + " буудна.");
                }
            } else {
                updateLabels(setupPlayer.getPlayerName() + " дараагийн онгоц: " + shipTypes.get(shipIndex).getShipName() + " size " + shipTypes.get(shipIndex).getSize());
            }
            renderBoards();
        } catch (Exception e) {
            AlertUtil.error("Байрлуулах алдаа", e.getMessage());
        }
    }

    private void handleTargetClick(int row, int col) {
        if (!playing) {
            AlertUtil.info("Setup", "Эхлээд хоёр тоглогч бүх онгоцоо байршуулна.");
            return;
        }
        try {
            Player shooter = GameSession.getCurrentPlayer();
            Player target = GameSession.getOpponent();
            ShotResult result = shotService.shoot(shooter, target, row, col);
            String mn = result == ShotResult.MISS ? "Хоосон" : result == ShotResult.HIT ? "Шархдсан" : "Сөнөсөн";

            if (GameSession.getWinner() != null) {
                Main.setScene("game-over.fxml", "Battleship - Game Over");
                return;
            }

            if (result == ShotResult.MISS) {
                updateLabels(shooter.getPlayerName() + " буудлаа: " + coord(row, col) + " — " + mn + ". Ээлж шилжлээ.");
            } else {
                updateLabels(shooter.getPlayerName() + " буудлаа: " + coord(row, col) + " — " + mn + ". Дахин буудна.");
            }
            renderBoards();
        } catch (Exception e) {
            AlertUtil.error("Буудалтын алдаа", e.getMessage());
        }
    }

    private void renderBoards() {
        try {
            if (GameSession.getGame() == null) return;
            Player current = playing ? GameSession.getCurrentPlayer() : (setupPlayerIndex == 1 ? GameSession.getPlayer1() : GameSession.getPlayer2());
            Player opponent = playing ? GameSession.getOpponent() : (setupPlayerIndex == 1 ? GameSession.getPlayer2() : GameSession.getPlayer1());
            List<Ship> ownShips = shipDAO.findByGameAndPlayer(GameSession.getGame().getId(), current.getId());

            for (javafx.scene.Node n : ownBoard.getChildren()) {
                Button b = (Button)n;
                int col = GridPane.getColumnIndex(n);
                int row = GridPane.getRowIndex(n);
                boolean hasShip = ownShips.stream().anyMatch(s -> s.contains(row, col));
                b.setStyle(hasShip ? "-fx-background-color: #98d8aa; -fx-border-color: #344054;" : "-fx-background-color: #eef4ff; -fx-border-color: #667085;");
            }

            for (javafx.scene.Node n : targetBoard.getChildren()) {
                Button b = (Button)n;
                b.setDisable(!playing);
                b.setStyle("-fx-background-color: #eef4ff; -fx-border-color: #667085;");
            }

            if (playing) {
                for (ShotView shot : shotDAO.findShots(GameSession.getGame().getId(), current.getId(), opponent.getId())) {
                    Button btn = buttonAt(targetBoard, shot.row(), shot.col());
                    if (btn != null) {
                        btn.setText(shot.result() == ShotResult.MISS ? "O" : shot.result() == ShotResult.HIT ? "X" : "S");
                        btn.setDisable(true);
                        String bg = shot.result() == ShotResult.MISS ? "#d0d5dd" : shot.result() == ShotResult.HIT ? "#fdb022" : "#f04438";
                        btn.setStyle("-fx-background-color: " + bg + "; -fx-border-color: #344054; -fx-font-weight: bold;");
                    }
                }
            }

            long remaining = ownShips.stream().filter(s -> s.getStatus() != ShipStatus.SUNK).count();
            remainingShipsLabel.setText("Үлдсэн онгоц: " + remaining);
        } catch (Exception ignored) {}
    }

    private Button buttonAt(GridPane grid, int row, int col) {
        for (javafx.scene.Node n : grid.getChildren()) {
            Integer r = GridPane.getRowIndex(n); Integer c = GridPane.getColumnIndex(n);
            if ((r == null ? 0 : r) == row && (c == null ? 0 : c) == col) return (Button)n;
        }
        return null;
    }

    private void updateLabels(String message) {
        phaseLabel.setText(playing ? "Төлөв: playing" : "Төлөв: setup");
        Player display = playing ? GameSession.getCurrentPlayer() : (setupPlayerIndex == 1 ? GameSession.getPlayer1() : GameSession.getPlayer2());
        currentPlayerLabel.setText("Одоогийн тоглогч: " + display.getPlayerName());
        messageLabel.setText(message);
        if (!playing && shipIndex < shipTypes.size()) {
            messageLabel.setText(message + " | Одоо: " + shipTypes.get(shipIndex).getShipName() + " size " + shipTypes.get(shipIndex).getSize());
        }
    }

    private String coord(int row, int col) { return String.valueOf((char)('A' + row)) + (col + 1); }

    @FXML private void mainMenu() { Main.showMainMenu(); }
}
