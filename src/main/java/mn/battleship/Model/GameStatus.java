package mn.battleship.model;

public enum GameStatus {
    SETUP("setup"), PLAYING("playing"), FINISHED("finished");
    private final String dbValue;
    GameStatus(String dbValue) { this.dbValue = dbValue; }
    public String dbValue() { return dbValue; }
}
