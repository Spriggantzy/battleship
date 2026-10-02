package mn.battleship.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Онгоц. Шулуун шугам биш, PlaneShape-ээр тодорхойлогдсон олон нүдтэй дүрс.
 * startRow/startCol нь онгоцны хүрээ (bounding box)-ний зүүн дээд буланг заана.
 */
public class Ship {
    private int id;
    private int gameId;
    private int playerId;
    private PlaneShape shape = PlaneShape.FIGHTER;
    private int startRow;
    private int startCol;
    private Direction direction = Direction.UP;
    private ShipStatus status = ShipStatus.ACTIVE;

    public Ship() {}

    public Ship(PlaneShape shape) { this.shape = shape; }

    public Ship(int gameId, int playerId, PlaneShape shape, int startRow, int startCol, Direction direction) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.shape = shape;
        this.startRow = startRow;
        this.startCol = startCol;
        this.direction = direction;
    }

    /** Онгоцны эзэлж буй бүх нүд. */
    public List<int[]> cells() {
        List<int[]> list = new ArrayList<>();
        for (PlaneShape.Part p : shape.parts(direction)) {
            list.add(new int[]{startRow + p.dr(), startCol + p.dc()});
        }
        return list;
    }

    /** Нүд бүрийн үүрэг (N/W/B/T) — UI дээр онгоцыг зурахад хэрэглэнэ. */
    public char roleAt(int row, int col) {
        for (PlaneShape.Part p : shape.parts(direction)) {
            if (startRow + p.dr() == row && startCol + p.dc() == col) return p.role();
        }
        return 0;
    }

    public boolean contains(int row, int col) {
        return roleAt(row, col) != 0;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
    public PlaneShape getShape() { return shape; }
    public void setShape(PlaneShape shape) { this.shape = shape; }
    public String getShipName() { return shape.code(); }
    public String getDisplayName() { return shape.mnName(); }
    public int getStartRow() { return startRow; }
    public void setStartRow(int startRow) { this.startRow = startRow; }
    public int getStartCol() { return startCol; }
    public void setStartCol(int startCol) { this.startCol = startCol; }
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    /** size = онгоцны эзлэх нүдний тоо. */
    public int getSize() { return shape.cellCount(); }
    public ShipStatus getStatus() { return status; }
    public void setStatus(ShipStatus status) { this.status = status; }
}
