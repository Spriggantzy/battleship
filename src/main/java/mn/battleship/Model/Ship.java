package mn.battleship.model;

import java.util.ArrayList;
import java.util.List;

public class Ship {
    private int id;
    private int gameId;
    private int playerId;
    private String shipName;
    private int startRow;
    private int startCol;
    private Direction direction;
    private int size;
    private ShipStatus status = ShipStatus.ACTIVE;

    public Ship() {}
    public Ship(String shipName, int size) { this.shipName = shipName; this.size = size; }
    public Ship(int gameId, int playerId, String shipName, int startRow, int startCol, Direction direction, int size) {
        this.gameId = gameId; this.playerId = playerId; this.shipName = shipName;
        this.startRow = startRow; this.startCol = startCol; this.direction = direction; this.size = size;
    }

    public List<int[]> cells() {
        List<int[]> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            int r = startRow + (direction == Direction.VERTICAL ? i : 0);
            int c = startCol + (direction == Direction.HORIZONTAL ? i : 0);
            list.add(new int[]{r, c});
        }
        return list;
    }

    public boolean contains(int row, int col) {
        return cells().stream().anyMatch(cell -> cell[0] == row && cell[1] == col);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
    public String getShipName() { return shipName; }
    public void setShipName(String shipName) { this.shipName = shipName; }
    public int getStartRow() { return startRow; }
    public void setStartRow(int startRow) { this.startRow = startRow; }
    public int getStartCol() { return startCol; }
    public void setStartCol(int startCol) { this.startCol = startCol; }
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public ShipStatus getStatus() { return status; }
    public void setStatus(ShipStatus status) { this.status = status; }
}
