package mn.battleship.service;

import mn.battleship.config.GameConfig;
import mn.battleship.dao.ShipDAO;
import mn.battleship.model.Direction;
import mn.battleship.model.PlaneShape;
import mn.battleship.model.Ship;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ShipPlacementService {
    private final ShipDAO shipDAO = new ShipDAO();

    /** Тоглогч бүрийн байрлуулах онгоцууд. */
    public List<PlaneShape> defaultShips() {
        return new ArrayList<>(PlaneShape.defaultFleet());
    }

    /** Онгоцны хэлбэрийг өгөгдсөн цэгт тавибал ямар нүднүүд эзлэгдэхийг буцаана. */
    public List<int[]> previewCells(PlaneShape shape, int row, int col, Direction direction) {
        List<int[]> cells = new ArrayList<>();
        for (PlaneShape.Part p : shape.parts(direction)) {
            cells.add(new int[]{row + p.dr(), col + p.dc()});
        }
        return cells;
    }

    /** Талбайн дотор багтаж, өөр онгоцтой давхцахгүй эсэх. */
    public boolean canPlace(List<Ship> existing, PlaneShape shape, int row, int col, Direction direction) {
        for (int[] cell : previewCells(shape, row, col, direction)) {
            int r = cell[0], c = cell[1];
            if (r < 0 || c < 0 || r > GameConfig.MAX_INDEX || c > GameConfig.MAX_INDEX) return false;
            for (Ship ship : existing) {
                if (ship.contains(r, c)) return false;
            }
        }
        return true;
    }

    public Ship placeShip(int gameId, int playerId, PlaneShape shape, int row, int col,
                          Direction direction, List<Ship> existing) throws SQLException {
        if (!canPlace(existing, shape, row, col, direction)) {
            throw new IllegalArgumentException("Онгоц багтахгүй эсвэл өөр онгоцтой давхцаж байна.");
        }
        Ship ship = new Ship(gameId, playerId, shape, row, col, direction);
        shipDAO.create(ship);
        existing.add(ship);
        return ship;
    }
}
