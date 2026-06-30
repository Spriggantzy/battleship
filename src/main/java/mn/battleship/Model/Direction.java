package mn.battleship.model;

public enum Direction {
    HORIZONTAL("horizontal"), VERTICAL("vertical");
    private final String dbValue;
    Direction(String dbValue) { this.dbValue = dbValue; }
    public String dbValue() { return dbValue; }
}
