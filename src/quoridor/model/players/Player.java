package quoridor.model.players;

import quoridor.model.board.Position;

public abstract class Player
{
    private final String m_name;
    private final Position m_startPosition;
    private Position m_position;
    private int m_remainingWalls;
    private int m_moveCount;
    private final int m_goalCoordinate;
    private final GoalAxis m_goalAxis;
    private final PlayerRole m_role;
    private boolean m_isEliminated;
    private final int m_initialWalls;

    // Constructor for Classic mode
    public Player(String name, Position startPos, int remainingWalls, int goalCoordinate, GoalAxis goalAxis)
    {
        this.m_name = name;
        this.m_startPosition = startPos;
        this.m_position = startPos;
        this.m_remainingWalls = remainingWalls;
        this.m_goalCoordinate = goalCoordinate;
        this.m_goalAxis = goalAxis;
        this.m_role = PlayerRole.CLASSIC;
        this.m_moveCount = 0;
        this.m_initialWalls = remainingWalls;
        this.m_isEliminated = false;
    }

    // Overloaded constructor for Pacman mode (Pacman or Ghost)
    public Player(String name, Position startPos, PlayerRole role)
    {
        this.m_name = name;
        this.m_startPosition = startPos;
        this.m_position = startPos;
        this.m_remainingWalls = 0;
        this.m_goalCoordinate = -1;
        this.m_goalAxis = GoalAxis.GOAL_Y;
        this.m_role = role;
        this.m_moveCount = 0;
        this.m_isEliminated = false;
        m_initialWalls = 0;
    }

    public void resetPosition()
    {
        this.m_position = this.m_startPosition;
        this.m_isEliminated = false;
    }

    public Position getStartPosition()
    {
        return this.m_startPosition;
    }

    public PlayerRole getRole()
    {
        return this.m_role;
    }

    public boolean isEliminated()
    {
        return this.m_isEliminated;
    }

    public void setEliminated(boolean eliminated)
    {
        this.m_isEliminated = eliminated;
    }

    public String getName()
    {
        return this.m_name;
    }

    public Position getPosition()
    {
        return this.m_position;
    }

    public void setPosition(Position position)
    {
        this.m_position = position;
    }

    public int getRemainingWalls()
    {
        return this.m_remainingWalls;
    }

    public void decrementWalls()
    {
        if (this.m_remainingWalls > 0)
        {
            this.m_remainingWalls--;
        }
    }

    public int getMoveCount()
    {
        return this.m_moveCount;
    }

    public void incrementMoveCount()
    {
        this.m_moveCount++;
    }

    public int getGoalCoordinate()
    {
        return this.m_goalCoordinate;
    }

    public GoalAxis getGoalAxis()
    {
        return this.m_goalAxis;
    }

    public boolean hasReachedGoal()
    {
        if (this.m_goalAxis == GoalAxis.GOAL_X)
        {
            return this.m_position.getX() == this.m_goalCoordinate;
        }
        return this.m_position.getY() == this.m_goalCoordinate;
    }

    // Abstract method to know if the player is a computer or a human
    public abstract boolean isBot();

    public int getPlacedWalls()
    {
        return this.m_initialWalls - this.m_remainingWalls;
    }
}