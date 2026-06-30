package mn.battleship.dao;

import mn.battleship.database.DatabaseManager;
import mn.battleship.model.Player;
import java.sql.*;

public class PlayerDAO {
    public Player create(String name) throws SQLException {
        String sql = "INSERT INTO players(player_name) VALUES (?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return new Player(rs.getInt(1), name);
            }
        }
        throw new SQLException("Failed to create player");
    }
}
