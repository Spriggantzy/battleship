package mn.battleship.model;

public enum ShipStatus {
    ACTIVE("active"), DAMAGED("damaged"), SUNK("sunk");
    private final String dbValue;
    ShipStatus(String dbValue) { this.dbValue = dbValue; }
    public String dbValue() { return dbValue; }
}
