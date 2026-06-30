package mn.battleship.dao;

import mn.battleship.database.DatabaseManager;
import mn.battleship.model.Shot;
import mn.battleship.model.ShotResult;
import java.sql.*;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;
import mn.battleship.model.ShotView;

public class ShotDAO {
    public void create(Shot shot) throws SQLException {
        String sql = "INSERT INTO shots(game_id, shooter_id, target_player_id, row_index, col_index, result) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shot.getGameId()); ps.setInt(2, shot.getShooterId()); ps.setInt(3, shot.getTargetPlayerId());
            ps.setInt(4, shot.getRowIndex()); ps.setInt(5, shot.getColIndex()); ps.setString(6, shot.getResult().dbValue());
            ps.executeUpdate();
        }
    }

    public boolean alreadyShot(int gameId, int shooterId, int targetPlayerId, int row, int col) throws SQLException {
        String sql = "SELECT COUNT(*) FROM shots WHERE game_id=? AND shooter_id=? AND target_player_id=? AND row_index=? AND col_index=?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId); ps.setInt(2, shooterId); ps.setInt(3, targetPlayerId); ps.setInt(4, row); ps.setInt(5, col);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && rs.getInt(1) > 0; }
        }
    }

    public Set<String> hitCellsAgainstPlayer(int gameId, int targetPlayerId) throws SQLException {
        Set<String> set = new HashSet<>();
        String sql = "SELECT row_index, col_index FROM shots WHERE game_id=? AND target_player_id=? AND result IN ('hit','sunk')";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId); ps.setInt(2, targetPlayerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) set.add(rs.getInt(1) + "," + rs.getInt(2));
            }
        }
        return set;
    }

    public int countByResult(int gameId, ShotResult result) throws SQLException {
        String sql = "SELECT COUNT(*) FROM shots WHERE game_id=? AND result=?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId); ps.setString(2, result.dbValue());
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    public int totalShots(int gameId) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM shots WHERE game_id=?")) {
            ps.setInt(1, gameId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }

    public List<ShotView> findShots(int gameId, int shooterId, int targetPlayerId) throws SQLException {
        List<ShotView> list = new ArrayList<>();
        String sql = "SELECT row_index, col_index, result FROM shots WHERE game_id=? AND shooter_id=? AND target_player_id=?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId); ps.setInt(2, shooterId); ps.setInt(3, targetPlayerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String r = rs.getString("result");
                    ShotResult result = "sunk".equals(r) ? ShotResult.SUNK : "hit".equals(r) ? ShotResult.HIT : ShotResult.MISS;
                    list.add(new ShotView(rs.getInt("row_index"), rs.getInt("col_index"), result));
                }
            }
        }
        return list;
    }
}
