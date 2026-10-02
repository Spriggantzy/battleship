package mn.battleship.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Онгоцны хэлбэрүүд. Нүд бүрийг тэмдэгтээр тодорхойлно:
 *   N = хамар (nose), W = далавч (wing), B = их бие (body), T = сүүл (tail), '.' = хоосон.
 * Бүх хэлбэр UP (хамар нь дээшээ) чиглэлээр бичигдсэн бөгөөд 4 зүг рүү эргэнэ.
 */
public enum PlaneShape {

    SCOUT("Scout", "Тагнуулын онгоц", new String[]{
            "..N..",
            "WWBWW"
    }),

    FIGHTER("Fighter", "Сөнөөгч онгоц", new String[]{
            "..N..",
            "WWBWW",
            "..T.."
    }),

    BOMBER("Bomber", "Бөмбөгдөгч онгоц", new String[]{
            ".N.",
            "WBW",
            ".B.",
            "TTT"
    }),

    CARGO("Cargo", "Тээврийн онгоц", new String[]{
            "..N..",
            "WWBWW",
            "..B..",
            ".TTT."
    });

    /** Онгоцны нэг нүд: эхлэл цэгээс хойших шилжилт ба тухайн нүдний үүрэг. */
    public record Part(int dr, int dc, char role) {}

    private final String code;
    private final String mnName;
    private final String[] pattern;

    PlaneShape(String code, String mnName, String[] pattern) {
        this.code = code;
        this.mnName = mnName;
        this.pattern = pattern;
    }

    public String code() { return code; }
    public String mnName() { return mnName; }
    public int baseHeight() { return pattern.length; }
    public int baseWidth() { return pattern[0].length(); }

    /** Тухайн чиглэлд эргүүлсэн хэлбэрийн өндөр. */
    public int height(Direction d) { return d.swapsAxes() ? baseWidth() : baseHeight(); }

    /** Тухайн чиглэлд эргүүлсэн хэлбэрийн өргөн. */
    public int width(Direction d) { return d.swapsAxes() ? baseHeight() : baseWidth(); }

    /** Онгоцны нийт эзлэх нүдний тоо (size). */
    public int cellCount() {
        int n = 0;
        for (String row : pattern) {
            for (int i = 0; i < row.length(); i++) {
                if (row.charAt(i) != '.') n++;
            }
        }
        return n;
    }

    /** Тухайн чиглэлд эргүүлсэн үеийн бүх нүд (эхлэл цэгээс хойших шилжилтээр). */
    public List<Part> parts(Direction direction) {
        Direction d = direction == null ? Direction.UP : direction;
        int h = baseHeight(), w = baseWidth();
        List<Part> parts = new ArrayList<>();
        for (int r = 0; r < h; r++) {
            String line = pattern[r];
            for (int c = 0; c < w && c < line.length(); c++) {
                char role = line.charAt(c);
                if (role == '.') continue;
                int nr, nc;
                switch (d) {
                    case RIGHT -> { nr = c;             nc = h - 1 - r; }
                    case DOWN  -> { nr = h - 1 - r;     nc = w - 1 - c; }
                    case LEFT  -> { nr = w - 1 - c;     nc = r;         }
                    default    -> { nr = r;             nc = c;         }
                }
                parts.add(new Part(nr, nc, role));
            }
        }
        return parts;
    }

    public static PlaneShape fromCode(String code) {
        for (PlaneShape s : values()) {
            if (s.code.equalsIgnoreCase(code) || s.name().equalsIgnoreCase(code)) return s;
        }
        return FIGHTER;
    }

    /** Тоглоомын анхдагч флот — зурган дээрх 4 онгоц. */
    public static List<PlaneShape> defaultFleet() {
        return List.of(SCOUT, FIGHTER, BOMBER, CARGO);
    }
}
