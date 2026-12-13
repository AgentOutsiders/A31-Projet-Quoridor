package quoridor.model;

import quoridor.model.board.Wall;
import quoridor.model.players.Player;

public interface GameObserver
{
    /* Called when many things change at once, like a new wall layout */
    void onBoardUpdated();

    void onGameOver(String winnerName);

    void onPawnMoved(Player player);

    void onWallPlaced(Wall wall);

    void onTurnChanged(Player previous, Player current);
}