package quoridor.model.board;

import java.util.*;
import java.util.function.Predicate;

import quoridor.model.players.GoalAxis;
import quoridor.model.players.Player;

public class Board
{
    private final int m_size;
    private final Set<Wall> m_walls;
    private final List<Position> m_pacGums;

    public Board(int size)
    {
        this.m_size = size;
        this.m_walls = new HashSet<>();
        this.m_pacGums = new ArrayList<>();
    }

    public int getSize()
    {
        return this.m_size;
    }

    public void clear()
    {
        this.m_walls.clear();
        this.m_pacGums.clear();
    }

    public boolean isInside(Position pos)
    {
        if (pos == null)
        {
            return false;
        }
        return pos.getX() >= 0
                && pos.getX() < this.m_size
                && pos.getY() >= 0
                && pos.getY() < this.m_size;
    }

    public Set<Wall> getWalls()
    {
        return this.m_walls;
    }

    public void addWall(Wall wall)
    {
        if (wall != null)
        {
            this.m_walls.add(wall);
        }
    }

    public void removeWall(Wall wall)
    {
        this.m_walls.remove(wall);
    }

    // Checks that the wall is inside the board and does not overlap another wall
    public boolean canPlaceWall(Wall newWall)
    {
        if (newWall == null)
        {
            return false;
        }

        int wx = newWall.getPosition().getX();
        int wy = newWall.getPosition().getY();
        if (wx < 0 || wx >= this.m_size - 1 || wy < 0 || wy >= this.m_size - 1)
        {
            return false;
        }

        for (Wall existingWall : this.m_walls)
        {
            if (existingWall.overlapsWith(newWall))
            {
                return false;
            }
        }
        return true;
    }

    // True when no wall blocks the move between two cells side by side
    public boolean canPass(Position from, Position to)
    {
        if (!isInside(from) || !isInside(to) || !from.isAdjacentTo(to))
        {
            return false;
        }

        for (Wall wall : this.m_walls)
        {
            if (wall.blocksPassage(from, to))
            {
                return false;
            }
        }
        return true;
    }

    // Gives the cells next to the current one that a pawn can reach
    public List<Position> getAccessibleNeighbors(Position current)
    {
        List<Position> neighbors = new ArrayList<>();
        if (!isInside(current))
        {
            return neighbors;
        }

        Position[] directions = {
                new Position(current.getX(), current.getY() - 1),
                new Position(current.getX(), current.getY() + 1),
                new Position(current.getX() - 1, current.getY()),
                new Position(current.getX() + 1, current.getY())
        };

        for (Position target : directions)
        {
            if (isInside(target) && canPass(current, target))
            {
                neighbors.add(target);
            }
        }

        return neighbors;
    }

    // Gives all the cells where a pawn can go, jumps included
    public List<Position> getValidMoves(Position current, Set<Position> occupiedPositions)
    {
        List<Position> validMoves = new ArrayList<>();
        if (!isInside(current))
        {
            return validMoves;
        }

        int[][] directions = {
                {0, -1},
                {0, 1},
                {-1, 0},
                {1, 0}
        };

        for (int[] dir : directions)
        {
            int dx = dir[0];
            int dy = dir[1];
            Position neighbor = new Position(current.getX() + dx, current.getY() + dy);

            if (!canPass(current, neighbor))
            {
                continue;
            }

            if (!occupiedPositions.contains(neighbor))
            {
                validMoves.add(neighbor);
            }
            else
            {
                Position jumpStraight = new Position(neighbor.getX() + dx, neighbor.getY() + dy);

                // Straight jump if there is no wall or edge behind the opponent and the cell is free
                if (canPass(neighbor, jumpStraight) && !occupiedPositions.contains(jumpStraight))
                {
                    validMoves.add(jumpStraight);
                }
                else
                {
                    // Blocked behind the opponent: check perpendicular left and right cells
                    int[][] perpendiculars = {
                            {dy, dx},
                            {-dy, -dx}
                    };

                    for (int[] perp : perpendiculars)
                    {
                        Position sidePos = new Position(neighbor.getX() + perp[0], neighbor.getY() + perp[1]);
                        if (canPass(neighbor, sidePos) && !occupiedPositions.contains(sidePos))
                        {
                            validMoves.add(sidePos);
                        }
                    }
                }
            }
        }

        return validMoves;
    }

    // The next methods look for the shortest path on the board
    // Shortest path to a whole row or column of the board
    public List<Position> getShortestPath(Position start, int goalCoordinate, GoalAxis goalAxis)
    {
        return findShortestPath(start, pos ->
        {
            if (goalAxis == GoalAxis.GOAL_X)
            {
                return pos.getX() == goalCoordinate;
            }
            return pos.getY() == goalCoordinate;
        });
    }

    // Shortest path to one cell, used to check the Pacman walls
    public List<Position> getShortestPath(Position start, Position exactTarget)
    {
        if (exactTarget == null)
        {
            return Collections.emptyList();
        }
        return findShortestPath(start, pos -> pos.equals(exactTarget));
    }

    // Breadth-first search shared by the two methods above
    private List<Position> findShortestPath(Position start, Predicate<Position> goalCondition)
    {
        if (!isInside(start))
        {
            return Collections.emptyList();
        }

        Queue<Position> queue = new LinkedList<>();
        Map<Position, Position> cameFrom = new HashMap<>();
        Set<Position> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);
        Position goalPosition = null;

        while (!queue.isEmpty())
        {
            Position current = queue.poll();

            if (goalCondition.test(current))
            {
                goalPosition = current;
                break;
            }

            for (Position neighbor : getAccessibleNeighbors(current))
            {
                if (!visited.contains(neighbor))
                {
                    visited.add(neighbor);
                    cameFrom.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        if (goalPosition == null)
        {
            return Collections.emptyList();
        }

        List<Position> path = new ArrayList<>();
        Position current = goalPosition;
        while (current != null)
        {
            path.add(0, current);
            current = cameFrom.get(current);
        }

        return path;
    }

    // Checks if a player can still reach its goal row or column
    public boolean hasPathToGoal(Player player)
    {
        List<Position> path = getShortestPath(player.getPosition(), player.getGoalCoordinate(), player.getGoalAxis());
        return !path.isEmpty();
    }


    // The next methods are only used in Pacman mode

    public List<Position> getPacGums()
    {
        return this.m_pacGums;
    }

    public void addPacGum(Position pos)
    {
        if (isInside(pos) && !this.m_pacGums.contains(pos))
        {
            this.m_pacGums.add(pos);
        }
    }

    public boolean removePacGum(Position pos)
    {
        return this.m_pacGums.remove(pos);
    }

    public boolean hasPacGum(Position pos)
    {
        return this.m_pacGums.contains(pos);
    }

    // Checks if two cells are on the same row or column with no wall between them
    public boolean hasLineOfSight(Position from, Position to)
    {
        if (!isInside(from) || !isInside(to) || from.equals(to))
        {
            return false;
        }

        if (from.getX() == to.getX())
        {
            int x = from.getX();
            int stepY = (to.getY() > from.getY()) ? 1 : -1;
            for (int y = from.getY(); y != to.getY(); y += stepY)
            {
                if (!canPass(new Position(x, y), new Position(x, y + stepY)))
                {
                    return false;
                }
            }
            return true;
        }

        if (from.getY() == to.getY())
        {
            int y = from.getY();
            int stepX = (to.getX() > from.getX()) ? 1 : -1;
            for (int x = from.getX(); x != to.getX(); x += stepX)
            {
                if (!canPass(new Position(x, y), new Position(x + stepX, y)))
                {
                    return false;
                }
            }
            return true;
        }

        return false;
    }

    // Gives the moves in Pacman mode, without jumps and without the blocked cells
    public List<Position> getPacmanValidSteps(Position current, Set<Position> blockedPositions)
    {
        List<Position> validSteps = new ArrayList<>();
        for (Position neighbor : getAccessibleNeighbors(current))
        {
            if (!blockedPositions.contains(neighbor))
            {
                validSteps.add(neighbor);
            }
        }
        return validSteps;
    }
}