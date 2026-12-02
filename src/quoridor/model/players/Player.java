package quoridor.model.players;

import quoridor.model.board.Position;

/* A player of the game, human or computer: its pawn, its walls and its goal */
public abstract class Player
{
    /* Name shown in the interface */
    private final String m_name;

    /* Cell where the pawn is */
    private Position m_position;

    /* Number of walls the player can still place */
    private int m_remainingWalls;

    /* Number of moves of the pawn since the start of the game */
    private int m_moveCount;

    /* Row or column that the pawn must reach to win */
    private final int m_goalCoordinate;

    /* Tells if the goal is a row or a column */
    private final GoalAxis m_goalAxis;

    /* Number of walls at the start of the game */
    private final int m_initialWalls;

    public Player(String name, Position startPos, int remainingWalls, int goalCoordinate, GoalAxis goalAxis)
    {
        this.m_name = name;
        this.m_position = startPos;
        this.m_remainingWalls = remainingWalls;
        this.m_goalCoordinate = goalCoordinate;
        this.m_goalAxis = goalAxis;
        this.m_moveCount = 0;
        this.m_initialWalls = remainingWalls;
    }

    /* Name of the player */
    public String getName()
    {
        return this.m_name;
    }

    /* Cell where the pawn is */
    public Position getPosition()
    {
        return this.m_position;
    }

    /* Moves the pawn to another cell */
    public void setPosition(Position position)
    {
        this.m_position = position;
    }

    /* Number of walls the player can still place */
    public int getRemainingWalls()
    {
        return this.m_remainingWalls;
    }

    /* Number of walls the player has already placed */
    public int getPlacedWalls()
    {
        return this.m_initialWalls - this.m_remainingWalls;
    }

    /* One wall less, after a wall is placed */
    public void decrementWalls()
    {
        if (this.m_remainingWalls > 0)
        {
            this.m_remainingWalls--;
        }
    }

    /* Number of moves of the pawn since the start of the game */
    public int getMoveCount()
    {
        return this.m_moveCount;
    }

    /* One move more, after the pawn is moved */
    public void incrementMoveCount()
    {
        this.m_moveCount++;
    }

    /* Row or column that the pawn must reach to win */
    public int getGoalCoordinate()
    {
        return this.m_goalCoordinate;
    }

    /* Tells if the goal is a row or a column */
    public GoalAxis getGoalAxis()
    {
        return this.m_goalAxis;
    }

    /* True when the pawn is on its goal row or column */
    public boolean hasReachedGoal()
    {
        if (this.m_goalAxis == GoalAxis.GOAL_X)
        {
            return this.m_position.getX() == this.m_goalCoordinate;
        }
        return this.m_position.getY() == this.m_goalCoordinate;
    }

    /* True for the computer, false for a human: each subclass gives its answer */
    public abstract boolean isBot();
}