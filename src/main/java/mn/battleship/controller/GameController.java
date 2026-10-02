package mn.battleship.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import mn.battleship.Main;
import mn.battleship.config.GameConfig;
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

    private static final int N = GameConfig.BOARD_SIZE;

    // Өнгөний тохиргоо (gradient-тэй, илүү тод ялгаатай)
    private static final String EMPTY_BG  = "#eef4ff";
    private static final String NOSE_BG   = "linear-gradient(to bottom right, #172554, #1d4ed8)";
    private static final String BODY_BG   = "linear-gradient(to bottom right, #1d4ed8, #3b82f6)";
    private static final String WING_BG   = "linear-gradient(to bottom right, #3b82f6, #7dd3fc)";
    private static final String TAIL_BG   = "linear-gradient(to bottom right, #7dd3fc, #bae6fd)";
    private static final String OK_BG     = "linear-gradient(to bottom right, #4ade80, #86efac)";
    private static final String BAD_BG    = "linear-gradient(to bottom right, #f87171, #fca5a5)";
    private static final String MISS_BG   = "linear-gradient(to bottom right, #94a3b8, #cbd5e1)";
    private static final String HIT_BG    = "linear-gradient(to bottom right, #f59e0b, #fbbf24)";
    private static final String SUNK_BG   = "linear-gradient(to bottom right, #b91c1c, #ef4444)";

    private final ShipPlacementService placementService = new ShipPlacementService();
    private final ShotService shotService = new ShotService();
    private final GameService gameService = new GameService();
    private final ShipDAO shipDAO = new ShipDAO();
    private final ShotDAO shotDAO = new ShotDAO();

    private final Button[][] ownCells = new Button[N][N];
    private final Button[][] targetCells = new Button[N][N];

    private Direction selectedDirection = Direction.UP;
    private int setupPlayerIndex = 1;
    private int shipIndex = 0;
    private final List<Ship> p1Placed = new ArrayList<>();
    private final List<Ship> p2Placed = new ArrayList<>();
    private final List<PlaneShape> shipTypes = placementService.defaultShips();
    private boolean playing = false;
    private int hoverRow = -1;
    private int hoverCol = -1;

    @FXML public void initialize() {
        buildBoards();
        rotateButton.setText("Чиглэл: " + selectedDirection.label());
        updateLabels("Setup эхэллээ. " + GameSession.getPlayer1().getPlayerName() + " онгоцоо байрлуулна.");
        renderBoards();
    }

    // ---------- Талбар байгуулах ----------

    private void buildBoards() {
        ownBoard.getChildren().clear();
        targetBoard.getChildren().clear();
        addHeaders(ownBoard);
        addHeaders(targetBoard);

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                final int row = r, col = c;

                Button own = cellButton();
                own.setOnAction(e -> handleOwnBoardClick(row, col));
                own.setOnMouseEntered(e -> { hoverRow = row; hoverCol = col; renderBoards(); });
                own.setOnMouseExited(e -> { hoverRow = -1; hoverCol = -1; renderBoards(); });
                ownBoard.add(own, c + 1, r + 1);
                ownCells[r][c] = own;

                Button target = cellButton();
                target.setOnAction(e -> handleTargetClick(row, col));
                targetBoard.add(target, c + 1, r + 1);
                targetCells[r][c] = target;
            }
        }
    }

    /** Зурган дээрх шиг 0..10 дугаартай мөр, баганы гарчиг. */
    private void addHeaders(GridPane grid) {
        grid.add(headerLabel(""), 0, 0);
        for (int i = 0; i < N; i++) {
            grid.add(headerLabel(String.valueOf(i)), i + 1, 0);
            grid.add(headerLabel(String.valueOf(i)), 0, i + 1);
        }
    }

    private Label headerLabel(String text) {
        Label label = new Label(text);
        label.setPrefSize(34, 26);
        label.setAlignment(Pos.CENTER);
        label.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #475467;");
        return label;
    }

    private Button cellButton() {
        Button b = new Button();
        b.setPrefSize(34, 28);
        b.setAlignment(Pos.CENTER);
        b.setStyle(cellStyle(EMPTY_BG, "#667085", "#101828"));
        return b;
    }

    private String cellStyle(String bg, String border, String textColor) {
        return "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 6; -fx-border-radius: 6;"
                + " -fx-background-color: " + bg + "; -fx-border-color: " + border + "; -fx-border-width: 1.4;"
                + " -fx-text-fill: " + textColor + "; -fx-cursor: hand;";
    }

    // ---------- Setup ----------

    @FXML private void rotate() {
        if (playing) return;
        selectedDirection = selectedDirection.next();
        rotateButton.setText("Чиглэл: " + selectedDirection.label());
        updateLabels("Онгоцны чиглэл: " + selectedDirection.label());
        renderBoards();
    }

    @FXML private void finishSetup() {
        if (playing) return;
        PlaneShape shape = currentShape();
        if (shape == null) return;
        AlertUtil.info("Онгоцны хэлбэр", shape.mnName() + " (" + shape.code() + ")\n"
                + "Эзлэх нүд: " + shape.cellCount() + "\n\n"
                + shapePreviewText(shape, selectedDirection)
                + "\n\nТалбар дээр дарахад онгоцны зүүн дээд булан тэр нүдэн дээр тавигдана.");
    }

    /** Онгоцны хэлбэрийг текстээр харуулах (alert дотор). */
    private String shapePreviewText(PlaneShape shape, Direction direction) {
        int h = shape.height(direction), w = shape.width(direction);
        char[][] grid = new char[h][w];
        for (char[] line : grid) java.util.Arrays.fill(line, '.');
        for (PlaneShape.Part p : shape.parts(direction)) grid[p.dr()][p.dc()] = p.role();
        StringBuilder sb = new StringBuilder();
        for (char[] line : grid) sb.append(new String(line).replace('.', '·')).append('\n');
        return sb.toString().trim();
    }

    private PlaneShape currentShape() {
        return shipIndex < shipTypes.size() ? shipTypes.get(shipIndex) : null;
    }

    private void handleOwnBoardClick(int row, int col) {
        if (playing) return;
        try {
            Player setupPlayer = setupPlayerIndex == 1 ? GameSession.getPlayer1() : GameSession.getPlayer2();
            List<Ship> placed = setupPlayerIndex == 1 ? p1Placed : p2Placed;
            PlaneShape shape = currentShape();
            if (shape == null) return;

            placementService.placeShip(GameSession.getGame().getId(), setupPlayer.getId(), shape,
                    row, col, selectedDirection, placed);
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
                updateLabels(setupPlayer.getPlayerName() + " дараагийн онгоц: " + currentShape().mnName());
            }
            renderBoards();
        } catch (Exception e) {
            AlertUtil.error("Байрлуулах алдаа", e.getMessage());
        }
    }

    // ---------- Буудалт ----------

    private void handleTargetClick(int row, int col) {
        if (!playing) {
            AlertUtil.info("Setup", "Эхлээд хоёр тоглогч бүх онгоцоо байршуулна.");
            return;
        }
        try {
            Player shooter = GameSession.getCurrentPlayer();
            Player target = GameSession.getOpponent();
            ShotResult result = shotService.shoot(shooter, target, row, col);
            String mn = result == ShotResult.MISS ? "Хоосон" : result == ShotResult.HIT ? "Онолоо" : "Сөнөсөн";

            if (GameSession.getWinner() != null) {
                Main.setScene("game-over.fxml", "Battleship - Game Over");
                return;
            }

            updateLabels(shooter.getPlayerName() + " буудлаа: " + coord(row, col) + " — " + mn
                    + (result == ShotResult.MISS ? ". Ээлж шилжлээ." : ". Дахин буудна."));
            renderBoards();
        } catch (Exception e) {
            AlertUtil.error("Буудалтын алдаа", e.getMessage());
        }
    }

    // ---------- Зурах ----------

    private void renderBoards() {
        try {
            if (GameSession.getGame() == null) return;
            Player current = playing ? GameSession.getCurrentPlayer()
                    : (setupPlayerIndex == 1 ? GameSession.getPlayer1() : GameSession.getPlayer2());
            Player opponent = playing ? GameSession.getOpponent()
                    : (setupPlayerIndex == 1 ? GameSession.getPlayer2() : GameSession.getPlayer1());

            // Setup үед хулгана хөдлөх бүрд DB рүү хандахгүйн тулд санах ойн жагсаалтыг ашиглана.
            List<Ship> ownShips = playing
                    ? shipDAO.findByGameAndPlayer(GameSession.getGame().getId(), current.getId())
                    : new ArrayList<>(setupPlayerIndex == 1 ? p1Placed : p2Placed);

            // 1. Өөрийн талбар: онгоцоо зурна
            for (int r = 0; r < N; r++) {
                for (int c = 0; c < N; c++) {
                    Button b = ownCells[r][c];
                    b.setText("");
                    b.setStyle(cellStyle(EMPTY_BG, "#667085", "#101828"));
                    for (Ship ship : ownShips) {
                        char role = ship.roleAt(r, c);
                        if (role != 0) {
                            paintPlaneCell(b, role, ship.getStatus() == ShipStatus.SUNK);
                            break;
                        }
                    }
                }
            }

            // 2. Өөрийн талбар дээрх эсрэг талын буудлага
            if (playing) {
                for (ShotView shot : shotDAO.findShots(GameSession.getGame().getId(), opponent.getId(), current.getId())) {
                    if (!inBoard(shot.row(), shot.col())) continue;
                    Button b = ownCells[shot.row()][shot.col()];
                    b.setText(shot.result() == ShotResult.MISS ? "O" : "X");
                    String bg = shot.result() == ShotResult.MISS ? MISS_BG : shot.result() == ShotResult.HIT ? HIT_BG : SUNK_BG;
                    b.setStyle(cellStyle(bg, "#344054", "#101828"));
                }
            }

            // 3. Эсрэг талын талбар
            for (int r = 0; r < N; r++) {
                for (int c = 0; c < N; c++) {
                    Button b = targetCells[r][c];
                    b.setText("");
                    b.setDisable(!playing);
                    b.setStyle(cellStyle(EMPTY_BG, "#667085", "#101828"));
                }
            }
            if (playing) {
                for (ShotView shot : shotDAO.findShots(GameSession.getGame().getId(), current.getId(), opponent.getId())) {
                    if (!inBoard(shot.row(), shot.col())) continue;
                    Button b = targetCells[shot.row()][shot.col()];
                    b.setText(shot.result() == ShotResult.MISS ? "O" : shot.result() == ShotResult.HIT ? "X" : "S");
                    b.setDisable(true);
                    String bg = shot.result() == ShotResult.MISS ? MISS_BG : shot.result() == ShotResult.HIT ? HIT_BG : SUNK_BG;
                    b.setStyle(cellStyle(bg, "#344054", "#101828"));
                }
            }

            // 4. Setup үед хулгана байгаа газарт онгоцны сүүдэр
            if (!playing) drawPreview(ownShips);

            long remaining = ownShips.stream().filter(s -> s.getStatus() != ShipStatus.SUNK).count();
            remainingShipsLabel.setText("Үлдсэн онгоц: " + remaining);
        } catch (Exception ignored) {}
    }

    private void drawPreview(List<Ship> ownShips) {
        PlaneShape shape = currentShape();
        if (shape == null || hoverRow < 0 || hoverCol < 0) return;
        List<Ship> placed = setupPlayerIndex == 1 ? p1Placed : p2Placed;
        boolean ok = placementService.canPlace(placed, shape, hoverRow, hoverCol, selectedDirection);
        for (int[] cell : placementService.previewCells(shape, hoverRow, hoverCol, selectedDirection)) {
            if (!inBoard(cell[0], cell[1])) continue;
            boolean occupied = ownShips.stream().anyMatch(s -> s.contains(cell[0], cell[1]));
            if (occupied) continue;
            ownCells[cell[0]][cell[1]].setStyle(cellStyle(ok ? OK_BG : BAD_BG, "#344054", "#101828"));
        }
    }

    private void paintPlaneCell(Button b, char role, boolean sunk) {
        String bg;
        String text = "";
        switch (role) {
            case 'N' -> { bg = NOSE_BG; text = "✈"; }
            case 'W' -> { bg = WING_BG; text = "◆"; }
            case 'T' -> { bg = TAIL_BG; text = "▲"; }
            default  -> { bg = BODY_BG; text = "●"; }
        }
        if (sunk) { bg = SUNK_BG; text = "✖"; }
        b.setText(text);
        b.setStyle(cellStyle(bg, "#0f172a", "#ffffff"));
    }

    private boolean inBoard(int r, int c) {
        return r >= 0 && c >= 0 && r < N && c < N;
    }

    private void updateLabels(String message) {
        phaseLabel.setText(playing ? "Төлөв: playing" : "Төлөв: setup");
        Player display = playing ? GameSession.getCurrentPlayer()
                : (setupPlayerIndex == 1 ? GameSession.getPlayer1() : GameSession.getPlayer2());
        currentPlayerLabel.setText("Одоогийн тоглогч: " + display.getPlayerName());
        PlaneShape shape = currentShape();
        if (!playing && shape != null) {
            messageLabel.setText(message + "  |  Одоо: " + shape.mnName()
                    + " (" + shape.cellCount() + " нүд, " + selectedDirection.label() + ")");
        } else {
            messageLabel.setText(message);
        }
    }

    private String coord(int row, int col) { return "(" + row + ", " + col + ")"; }

    @FXML private void mainMenu() { Main.showMainMenu(); }
}
