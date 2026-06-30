package mn.battleship.service;

import mn.battleship.dao.ScoreDAO;
import java.sql.SQLException;
import java.util.List;

public class ScoreService {
    private final ScoreDAO scoreDAO = new ScoreDAO();
    public List<String> highScores() throws SQLException { return scoreDAO.highScores(); }
}
