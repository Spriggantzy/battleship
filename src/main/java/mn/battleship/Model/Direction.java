package mn.battleship.model;

/** Онгоцны хамар харсан 4 зүг. */
public enum Direction {
    UP("up", "Хойш (↑)"),
    RIGHT("right", "Баруун (→)"),
    DOWN("down", "Урагш (↓)"),
    LEFT("left", "Зүүн (←)");

    private final String dbValue;
    private final String label;

    Direction(String dbValue, String label) {
        this.dbValue = dbValue;
        this.label = label;
    }

    public String dbValue() { return dbValue; }
    public String label() { return label; }

    /** 90 градус эргүүлэх (UP → RIGHT → DOWN → LEFT → UP). */
    public Direction next() {
        return values()[(ordinal() + 1) % values().length];
    }

    /** RIGHT/LEFT үед хэлбэрийн өндөр, өргөн солигдоно. */
    public boolean swapsAxes() { return this == RIGHT || this == LEFT; }

    public static Direction fromDb(String value) {
        if (value == null) return UP;
        for (Direction d : values()) {
            if (d.dbValue.equalsIgnoreCase(value)) return d;
        }
        // Хуучин өгөгдөлтэй тохирох (horizontal/vertical)
        if ("horizontal".equalsIgnoreCase(value)) return RIGHT;
        if ("vertical".equalsIgnoreCase(value)) return DOWN;
        return UP;
    }
}
