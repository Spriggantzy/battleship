package mn.battleship.service;

import mn.battleship.model.Game;
import mn.battleship.model.Player;

public class GameSession {
    private static Game game;
    private static Player player1;
    private static Player player2;
    private static Player currentPlayer;
    private static Player winner;
    private static int totalShots;
    private static int hitCount;
    private static int sunkCount;

    public static void start(Game g, Player p1, Player p2) {
        game = g; player1 = p1; player2 = p2; currentPlayer = p1; winner = null;
        totalShots = 0; hitCount = 0; sunkCount = 0;
    }

    public static Game getGame() { return game; }
    public static Player getPlayer1() { return player1; }
    public static Player getPlayer2() { return player2; }
    public static Player getCurrentPlayer() { return currentPlayer; }
    public static Player getOpponent() { return currentPlayer.getId() == player1.getId() ? player2 : player1; }
    public static void switchTurn() { currentPlayer = getOpponent(); }
    public static Player getWinner() { return winner; }
    public static void setWinner(Player w) { winner = w; }
    public static void incTotalShots() { totalShots++; }
    public static int getTotalShots() { return totalShots; }
    public static void incHit() { hitCount++; }
    public static int getHitCount() { return hitCount; }
    public static void incSunk() { sunkCount++; }
    public static int getSunkCount() { return sunkCount; }
}
