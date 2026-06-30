package mn.battleship.dao;

import mn.battleship.database.DatabaseManager;
import mn.battleship.model.Game;
import mn.battleship.model.GameStatus;
import java.sql.*;

public class GameDAO {
    public Game create(int p1, int p2) throws SQLException {
        String sql = "INSERT INTO games(player1_id, player2_id, status) VALUES (?, ?, 'setup')";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p1); ps.setInt(2, p2);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    Game game = new Game();
                    game.setId(rs.getInt(1));
                    game.setPlayer1Id(p1); game.setPlayer2Id(p2);
                    game.setStatus(GameStatus.SETUP);
                    return game;
                }
            }
        }
        throw new SQLException("Failed to create game");
    }

    public void updateStatus(int gameId, GameStatus status) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE games SET status=? WHERE id=?")) {
            ps.setString(1, status.dbValue()); ps.setInt(2, gameId); ps.executeUpdate();
        }
    }

    public void incrementTurns(int gameId) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE games SET total_turns=total_turns+1 WHERE id=?")) {
            ps.setInt(1, gameId); ps.executeUpdate();
        }
    }

    public void finish(int gameId, int winnerId) throws SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE games SET winner_id=?, status='finished', ended_at=NOW() WHERE id=?")) {
            ps.setInt(1, winnerId); ps.setInt(2, gameId); ps.executeUpdate();
        }
    }
}
