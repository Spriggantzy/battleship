package mn.battleship.service;

import mn.battleship.dao.GameDAO;
import mn.battleship.dao.ShipDAO;
import mn.battleship.dao.ShotDAO;
import mn.battleship.config.GameConfig;
import mn.battleship.model.*;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

public class ShotService {
    private final ShotDAO shotDAO = new ShotDAO();
    private final ShipDAO shipDAO = new ShipDAO();
    private final GameDAO gameDAO = new GameDAO();
    private final GameService gameService = new GameService();

    public ShotResult shoot(Player shooter, Player target, int row, int col) throws SQLException {
        if (row < 0 || row > GameConfig.MAX_INDEX || col < 0 || col > GameConfig.MAX_INDEX)
            throw new IllegalArgumentException("Координат 0-" + GameConfig.MAX_INDEX + " хооронд байх ёстой.");
        int gameId = GameSession.getGame().getId();
        if (shotDAO.alreadyShot(gameId, shooter.getId(), target.getId(), row, col)) {
            throw new IllegalArgumentException("Энэ координат руу өмнө нь буудсан байна.");
        }

        List<Ship> ships = shipDAO.findByGameAndPlayer(gameId, target.getId());
        Ship hitShip = ships.stream().filter(s -> s.contains(row, col)).findFirst().orElse(null);
        ShotResult result = ShotResult.MISS;

        if (hitShip != null) {
            Set<String> hitCells = shotDAO.hitCellsAgainstPlayer(gameId, target.getId());
            hitCells.add(row + "," + col);
            boolean allHit = hitShip.cells().stream().allMatch(cell -> hitCells.contains(cell[0] + "," + cell[1]));
            if (allHit) {
                result = ShotResult.SUNK;
                shipDAO.updateStatus(hitShip.getId(), ShipStatus.SUNK);
                GameSession.incSunk();
            } else {
                result = ShotResult.HIT;
                shipDAO.updateStatus(hitShip.getId(), ShipStatus.DAMAGED);
                GameSession.incHit();
            }
        }

        shotDAO.create(new Shot(gameId, shooter.getId(), target.getId(), row, col, result));
        gameDAO.incrementTurns(gameId);
        GameSession.incTotalShots();

        if (allShipsSunk(target.getId())) {
            gameService.finishGame(shooter);
        } else if (result == ShotResult.MISS) {
            GameSession.switchTurn();
        }
        return result;
    }

    public boolean allShipsSunk(int playerId) throws SQLException {
        List<Ship> ships = shipDAO.findByGameAndPlayer(GameSession.getGame().getId(), playerId);
        return !ships.isEmpty() && ships.stream().allMatch(s -> s.getStatus() == ShipStatus.SUNK);
    }
}
