package quoridor.model.board;

import java.util.Objects;

public class Position
{
    private final int m_x;
    private final int m_y;

    public Position(int x, int y)
    {
        this.m_x = x;
        this.m_y = y;
    }

    public int getX()
    {
        return this.m_x;
    }

    public int getY()
    {
        return this.m_y;
    }

    // Checks if the two positions are next to each other on a row or a column
    public boolean isAdjacentTo(Position other)
    {
        if (other == null)
        {
            return false;
        }
        int dx = Math.abs(this.m_x - other.m_x);
        int dy = Math.abs(this.m_y - other.m_y);
        return (dx + dy) == 1;
    }

    // Two positions with the same x and y are equal
    @Override
    public boolean equals(Object obj)
    {
        if (this == obj)
        {
            return true;
        }
        if (!(obj instanceof Position))
        {
            return false;
        }
        Position other = (Position) obj;
        return this.m_x == other.m_x && this.m_y == other.m_y;
    }

    // Same rule as equals, because HashSet uses hashCode
    @Override
    public int hashCode()
    {
        return Objects.hash(this.m_x, this.m_y);
    }

    @Override
    public String toString()
    {
        return "(" + this.m_x + ", " + this.m_y + ")";
    }
}