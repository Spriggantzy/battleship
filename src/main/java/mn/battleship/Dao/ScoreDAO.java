package mn.battleship.dao;

import mn.battleship.database.DatabaseManager;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScoreDAO {
    public List<String> highScores() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = """
                SELECT p.player_name, COUNT(g.id) AS wins, MIN(g.total_turns) AS best_turns
                FROM players p
                JOIN games g ON p.id = g.winner_id
                GROUP BY p.id, p.player_name
                ORDER BY wins DESC, best_turns ASC
                LIMIT 20
                """;
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) rows.add(rs.getString("player_name") + " | wins: " + rs.getInt("wins") + " | best turns: " + rs.getInt("best_turns"));
        }
        return rows;
    }
}
