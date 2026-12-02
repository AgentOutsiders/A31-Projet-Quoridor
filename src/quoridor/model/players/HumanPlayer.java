package quoridor.model.players;

import quoridor.model.board.Position;

public class HumanPlayer extends Player
{
    public HumanPlayer(String name, Position startPos, int remainingWalls, int goalCoordinate, GoalAxis goalAxis)
    {
        super(name, startPos, remainingWalls, goalCoordinate, goalAxis);
    }

    public HumanPlayer(String name, Position startPos, PlayerRole role)
    {
        super(name, startPos, role);
    }

    @Override
    public boolean isBot()
    {
        return false;
    }
}
