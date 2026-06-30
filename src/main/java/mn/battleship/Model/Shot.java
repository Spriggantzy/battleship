package mn.battleship.model;

public class Shot {
    private int id;
    private int gameId;
    private int shooterId;
    private int targetPlayerId;
    private int rowIndex;
    private int colIndex;
    private ShotResult result;

    public Shot(int gameId, int shooterId, int targetPlayerId, int rowIndex, int colIndex, ShotResult result) {
        this.gameId = gameId; this.shooterId = shooterId; this.targetPlayerId = targetPlayerId;
        this.rowIndex = rowIndex; this.colIndex = colIndex; this.result = result;
    }

    public int getId() { return id; }
    public int getGameId() { return gameId; }
    public int getShooterId() { return shooterId; }
    public int getTargetPlayerId() { return targetPlayerId; }
    public int getRowIndex() { return rowIndex; }
    public int getColIndex() { return colIndex; }
    public ShotResult getResult() { return result; }
}
