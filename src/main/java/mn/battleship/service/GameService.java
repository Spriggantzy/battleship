package mn.battleship.service;

import mn.battleship.dao.GameDAO;
import mn.battleship.dao.PlayerDAO;
import mn.battleship.model.Game;
import mn.battleship.model.GameStatus;
import mn.battleship.model.Player;
import java.sql.SQLException;

public class GameService {
    private final PlayerDAO playerDAO = new PlayerDAO();
    private final GameDAO gameDAO = new GameDAO();

    public Game createNewGame(String player1Name, String player2Name) throws SQLException {
        Player p1 = playerDAO.create(player1Name);
        Player p2 = playerDAO.create(player2Name);
        Game game = gameDAO.create(p1.getId(), p2.getId());
        GameSession.start(game, p1, p2);
        return game;
    }

    public void startPlaying() throws SQLException {
        gameDAO.updateStatus(GameSession.getGame().getId(), GameStatus.PLAYING);
        GameSession.getGame().setStatus(GameStatus.PLAYING);
    }

    public void finishGame(Player winner) throws SQLException {
        gameDAO.finish(GameSession.getGame().getId(), winner.getId());
        GameSession.setWinner(winner);
    }
}
