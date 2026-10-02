package mn.battleship.model;

public class Game {
    private int id;
    private int player1Id;
    private int player2Id;
    private Integer winnerId;
    private int totalTurns;
    private GameStatus status;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPlayer1Id() { return player1Id; }
    public void setPlayer1Id(int player1Id) { this.player1Id = player1Id; }
    public int getPlayer2Id() { return player2Id; }
    public void setPlayer2Id(int player2Id) { this.player2Id = player2Id; }
    public Integer getWinnerId() { return winnerId; }
    public void setWinnerId(Integer winnerId) { this.winnerId = winnerId; }
    public int getTotalTurns() { return totalTurns; }
    public void setTotalTurns(int totalTurns) { this.totalTurns = totalTurns; }
    public GameStatus getStatus() { return status; }
    public void setStatus(GameStatus status) { this.status = status; }
}
