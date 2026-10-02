package mn.battleship.model;

public enum ShotResult {
    MISS("miss"), HIT("hit"), SUNK("sunk");
    private final String dbValue;
    ShotResult(String dbValue) { this.dbValue = dbValue; }
    public String dbValue() { return dbValue; }
}
