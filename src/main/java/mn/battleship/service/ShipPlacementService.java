package mn.battleship.service;

import mn.battleship.dao.ShipDAO;
import mn.battleship.model.Direction;
import mn.battleship.model.Ship;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ShipPlacementService {
    private final ShipDAO shipDAO = new ShipDAO();

    public List<Ship> defaultShips() {
        List<Ship> ships = new ArrayList<>();
        ships.add(new Ship("Carrier", 5));
        ships.add(new Ship("Battleship", 4));
        ships.add(new Ship("Cruiser", 3));
        ships.add(new Ship("Submarine", 3));
        ships.add(new Ship("Destroyer", 2));
        return ships;
    }

    public boolean canPlace(List<Ship> existing, int row, int col, Direction direction, int size) {
        if (row < 0 || col < 0 || row > 9 || col > 9) return false;
        int endRow = row + (direction == Direction.VERTICAL ? size - 1 : 0);
        int endCol = col + (direction == Direction.HORIZONTAL ? size - 1 : 0);
        if (endRow > 9 || endCol > 9) return false;

        for (int i = 0; i < size; i++) {
            int r = row + (direction == Direction.VERTICAL ? i : 0);
            int c = col + (direction == Direction.HORIZONTAL ? i : 0);
            for (Ship ship : existing) {
                if (ship.contains(r, c)) return false;
            }
        }
        return true;
    }

    public Ship placeShip(int gameId, int playerId, String name, int size, int row, int col, Direction direction, List<Ship> existing) throws SQLException {
        if (!canPlace(existing, row, col, direction, size)) throw new IllegalArgumentException("Онгоц байрлуулах боломжгүй координат байна.");
        Ship ship = new Ship(gameId, playerId, name, row, col, direction, size);
        shipDAO.create(ship);
        existing.add(ship);
        return ship;
    }
}
