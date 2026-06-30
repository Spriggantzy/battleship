package mn.battleship.dao;

import mn.battleship.database.DatabaseManager;
import mn.battleship.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ShipDAO {
    public void create(Ship ship) throws SQLException {
        String sql = "INSERT INTO ships(game_id, player_id, ship_name, start_row, start_col, direction, size, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ship.getGameId()); ps.setInt(2, ship.getPlayerId()); ps.setString(3, ship.getShipName());
            ps.setInt(4, ship.getStartRow()); ps.setInt(5, ship.getStartCol()); ps.setString(6, ship.getDirection().dbValue());
            ps.setInt(7, ship.getSize()); ps.setString(8, ship.getStatus().dbValue()); ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) ship.setId(rs.getInt(1)); }
        }
    }

    public List<Ship> findByGameAndPlayer(int gameId, int playerId) throws SQLException {
        List<Ship> list = new ArrayList<>();
        String sql = "SELECT * FROM ships WHERE game_id=? AND player_id=?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId); ps.setInt(2, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ship ship = new Ship(rs.getInt("game_id"), rs.getInt("player_id"), rs.getString("ship_name"),
                            rs.getInt("start_row"), rs.getInt("start_col"),
                            "horizontal".equals(rs.getString("direction")) ? Direction.HORIZONTAL : Direction.VERTICAL,
                            rs.getInt("size"));
                    ship.setId(rs.getInt("id"));
                    String status = rs.getString("status");
                    ship.setStatus("sunk".equals(status) ? ShipStatus.SUNK : "damaged".equals(status) ? ShipStatus.DAMAGED : ShipStatus.ACTIVE);
                    list.add(ship);
                }
            }
        }
        return list;
    }

    public void updateStatus(int shipId, ShipStatus status) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement("UPDATE ships SET status=? WHERE id=?")) {
            ps.setString(1, status.dbValue()); ps.setInt(2, shipId); ps.executeUpdate();
        }
    }
}
