package quoridor.model;

import quoridor.model.board.Position;
import quoridor.model.players.Player;
import quoridor.model.board.Wall;

public interface GameObserver
{
    /* Called when many things change at once, like a new wall layout */
    void onBoardUpdated();

    void onGameOver(String winnerName);

    void onPawnMoved(Player player, Position from, Position to);

    void onWallPlaced(Wall wall);

    void onTurnChanged(Player previous, Player current);
}