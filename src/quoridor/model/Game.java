package quoridor.model;

import quoridor.model.board.*;
import quoridor.model.players.*;

import java.util.*;

public class Game
{
    private static final int PACMAN_START_LIVES = 3;
    private static final int PACMAN_TOTAL_GUMS = 4;

    /* Number of walls on the board in Pacman mode */
    public static final int PACMAN_WALL_COUNT = 6;

    private final Board m_board;
    private final List<Player> m_players;
    private final List<GameObserver> m_observers;
    private int m_currentPlayerIndex;
    private boolean m_isFinished;
    private final int m_wallsPerPlayer;
    private final GameMode m_mode;
    private final int m_playerCount;
    private final boolean m_computerOpponent;
    private final BotDifficulty m_botDifficulty;
    private int m_pacmanLives;
    private int m_eatenPacGums;
    private int m_remainingSteps;
    private boolean m_canEatGhosts;

    public Game(int boardSize, int wallsPerPlayer, GameMode mode, int playerCount, boolean computerOpponent, BotDifficulty botDifficulty)
    {
        this.m_board = new Board(boardSize);
        this.m_players = new ArrayList<>();
        this.m_observers = new ArrayList<>();
        this.m_currentPlayerIndex = 0;
        this.m_isFinished = false;
        this.m_wallsPerPlayer = wallsPerPlayer;
        this.m_mode = mode;
        this.m_playerCount = playerCount;
        this.m_computerOpponent = computerOpponent;
        this.m_botDifficulty = botDifficulty;

        if (this.m_mode == GameMode.PACMAN)
        {
            initPacmanMode();
        }
        else
        {
            initPlayers(boardSize, wallsPerPlayer);
        }
    }

    private void initPlayers(int boardSize, int wallsPerPlayer)
    {
        int middle = boardSize / 2;

        // Player 1 starts at the bottom and must reach the top row
        Position p1Pos = new Position(middle, boardSize - 1);
        this.m_players.add(new HumanPlayer("Joueur 1", p1Pos, wallsPerPlayer, 0, GoalAxis.GOAL_Y));

        Position p2Pos = new Position(middle, 0);
        if (this.m_computerOpponent)
        {
            /* Random moves when easy, shortest path when hard */
            BotStrategy strategy;
            if (this.m_botDifficulty == BotDifficulty.EASY)
            {
                strategy = new RandomBotStrategy();
            }
            else
            {
                strategy = new ShortestPathBotStrategy();
            }

            this.m_players.add(new BotPlayer("Ordinateur", p2Pos, wallsPerPlayer, boardSize - 1, GoalAxis.GOAL_Y, strategy));
        }
        else
        {
            this.m_players.add(new HumanPlayer("Joueur 2", p2Pos, wallsPerPlayer, boardSize - 1, GoalAxis.GOAL_Y));
        }

        if (this.m_playerCount == 4)
        {
            Position p3Pos = new Position(boardSize - 1, middle);
            this.m_players.add(new HumanPlayer("Joueur 3", p3Pos, this.m_wallsPerPlayer, 0, GoalAxis.GOAL_X));

            Position p4Pos = new Position(0, middle);
            this.m_players.add(new HumanPlayer("Joueur 4", p4Pos, this.m_wallsPerPlayer, boardSize - 1, GoalAxis.GOAL_X));
        }
    }

    public void addObserver(GameObserver observer)
    {
        if (observer != null)
        {
            this.m_observers.add(observer);
        }
    }

    public void removeObserver(GameObserver observer)
    {
        this.m_observers.remove(observer);
    }

    private void notifyBoardUpdated()
    {
        for (GameObserver observer : this.m_observers)
        {
            observer.onBoardUpdated();
        }
    }

    private void notifyGameOver(String winnerName)
    {
        for (GameObserver observer : this.m_observers)
        {
            observer.onGameOver(winnerName);
        }
    }

    private void notifyPawnMoved(Player player)
    {
        for (GameObserver observer : this.m_observers)
        {
            observer.onPawnMoved(player);
        }
    }

    private void notifyWallPlaced(Wall wall)
    {
        for (GameObserver observer : this.m_observers)
        {
            observer.onWallPlaced(wall);
        }
    }

    private void notifyTurnChanged(Player previous, Player current)
    {
        for (GameObserver observer : this.m_observers)
        {
            observer.onTurnChanged(previous, current);
        }
    }

    public Player getCurrentPlayer()
    {
        return this.m_players.get(this.m_currentPlayerIndex);
    }

    public Board getBoard()
    {
        return this.m_board;
    }

    /* Read-only: the players can only be added or removed by the game */
    public List<Player> getPlayers()
    {
        return Collections.unmodifiableList(this.m_players);
    }

    public List<Position> getValidMovesForCurrentPlayer()
    {
        if (this.m_isFinished)
        {
            return new ArrayList<>();
        }

        Player current = getCurrentPlayer();

        if (this.m_mode == GameMode.PACMAN)
        {
            Set<Position> blocked = new HashSet<>();
            if (current.getRole() == PlayerRole.PACMAN && !this.m_canEatGhosts)
            {
                // Pacman cannot pass through ghosts unless he just ate a pac-gum
                for (Player player : this.m_players)
                {
                    if (player.getRole() == PlayerRole.GHOST && !player.isEliminated())
                    {
                        blocked.add(player.getPosition());
                    }
                }
            }

            else if (current.getRole() == PlayerRole.GHOST)
            {
                // Ghosts cannot land on other active ghosts or on pac-gums
                for (Player player : this.m_players)
                {
                    if (player != current && player.getRole() == PlayerRole.GHOST && !player.isEliminated())
                    {
                        blocked.add(player.getPosition());
                    }
                }
                blocked.addAll(this.m_board.getPacGums());
            }
            return this.m_board.getPacmanValidSteps(current.getPosition(), blocked);
        }

        // Classic mode
        Set<Position> occupied = new HashSet<>();
        for (Player player : this.m_players)
        {
            if (player != current)
            {
                occupied.add(player.getPosition());
            }
        }
        return this.m_board.getValidMoves(current.getPosition(), occupied);
    }

    public boolean moveCurrentPlayer(Position target)
    {
        if (this.m_isFinished || target == null)
        {
            return false;
        }

        if (this.m_mode == GameMode.PACMAN)
        {
            return movePacmanMode(target);
        }

        Player current = getCurrentPlayer();

        if (getValidMovesForCurrentPlayer().contains(target))
        {
            current.setPosition(target);
            current.incrementMoveCount();
            notifyPawnMoved(current);

            if (checkVictory(current))
            {
                this.m_isFinished = true;
                notifyGameOver(current.getName());
                return true;
            }

            nextTurn();
            return true;
        }

        return false;
    }

    private boolean movePacmanMode(Position target)
    {
        if (!getValidMovesForCurrentPlayer().contains(target))
        {
            return false;
        }

        Player current = getCurrentPlayer();
        current.setPosition(target);
        current.incrementMoveCount();

        if (current.getRole() == PlayerRole.PACMAN)
        {
            if (this.m_canEatGhosts)
            {
                for (Player player : this.m_players)
                {
                    if (player.getRole() == PlayerRole.GHOST && !player.isEliminated() && player.getPosition().equals(target))
                    {
                        player.setEliminated(true);
                    }
                }
            }

            if (this.m_board.removePacGum(target))
            {
                this.m_eatenPacGums++;
                if (this.m_board.getPacGums().isEmpty())
                {
                    this.m_isFinished = true;
                    notifyBoardUpdated();
                    notifyGameOver(current.getName());
                    return true;
                }
                this.m_remainingSteps = 3;
                this.m_canEatGhosts = true;
            }
            else
            {
                this.m_remainingSteps--;
            }

            if (this.m_remainingSteps <= 0 || getValidMovesForCurrentPlayer().isEmpty())
            {
                nextTurn();
            }
        }
        else if (current.getRole() == PlayerRole.GHOST)
        {
            Player pacman = getPacman();
            if (pacman != null && target.equals(pacman.getPosition()))
            {
                this.m_pacmanLives--;
                if (this.m_pacmanLives <= 0)
                {
                    this.m_isFinished = true;
                    notifyBoardUpdated();
                    notifyGameOver("fantôme");
                    return true;
                }

                for (Player player : this.m_players)
                {
                    player.resetPosition();
                }
                this.m_currentPlayerIndex = 0;
                this.m_remainingSteps = 2;
                this.m_canEatGhosts = false;
                notifyBoardUpdated();
                return true;
            }

            this.m_remainingSteps--;
            if (this.m_remainingSteps <= 0 || getValidMovesForCurrentPlayer().isEmpty())
            {
                nextTurn();
            }
        }

        notifyBoardUpdated();
        return true;
    }

    private Player getPacman()
    {
        for (Player player : this.m_players)
        {
            if (player.getRole() == PlayerRole.PACMAN)
            {
                return player;
            }
        }
        return null;
    }

    // The wall must not overlap another wall or close in a player
    public boolean placeWallForCurrentPlayer(Wall wall)
    {
        if (this.m_isFinished || this.m_mode == GameMode.PACMAN)
        {
            return false;
        }

        Player current = getCurrentPlayer();
        if (current.getRemainingWalls() <= 0)
        {
            return false; // No walls left
        }

        // Check basic placement rules (bounds and overlaps)
        if (!this.m_board.canPlaceWall(wall))
        {
            return false;
        }

        /* The current player becomes the owner of the wall */
        Wall ownedWall = new Wall(wall.getPosition(), wall.isHorizontal(), current);
        this.m_board.addWall(ownedWall);

        boolean pathExistsForAll = true;
        for (Player player : this.m_players)
        {
            if (!this.m_board.hasPathToGoal(player))
            {
                pathExistsForAll = false;
                break;
            }
        }

        // If it traps a player, cancel the wall placement
        if (!pathExistsForAll)
        {
            this.m_board.removeWall(wall);
            return false;
        }

        current.decrementWalls();
        notifyWallPlaced(ownedWall);
        nextTurn();
        return true;
    }

    /* True when the game is running and the current player is the computer */
    public boolean isBotTurn()
    {
        return !this.m_isFinished && getCurrentPlayer().isBot();
    }

    /* Plays the turn of the computer, called by the controller after a short delay */
    public void playBotTurn()
    {
        if (isBotTurn())
        {
            ((BotPlayer) getCurrentPlayer()).computeNextTurn(this);
        }
    }

    private boolean checkVictory(Player player)
    {
        return player.hasReachedGoal();
    }

    private void nextTurn()
    {
        Player previous = this.getCurrentPlayer();
        advanceToNextPlayer();

        /* A player who cannot move or place a wall is skipped, at most once around the table */
        int tries = 1;
        while (!canCurrentPlayerPlay() && tries < this.m_players.size())
        {
            advanceToNextPlayer();
            tries++;
        }

        notifyTurnChanged(previous, getCurrentPlayer());
    }

    /* True when the current player can move its pawn or place a wall */
    private boolean canCurrentPlayerPlay()
    {
        if (!getValidMovesForCurrentPlayer().isEmpty())
        {
            return true;
        }
        return this.m_mode == GameMode.CLASSIC && getCurrentPlayer().getRemainingWalls() > 0;
    }

    /* Gives the turn to the next player, and prepares its steps in Pacman mode */
    private void advanceToNextPlayer()
    {
        this.m_currentPlayerIndex = (this.m_currentPlayerIndex + 1) % this.m_players.size();

        if (this.m_mode == GameMode.PACMAN)
        {
            this.m_canEatGhosts = false;

            // Skip eliminated ghosts
            while (getCurrentPlayer().isEliminated())
            {
                this.m_currentPlayerIndex = (this.m_currentPlayerIndex + 1) % this.m_players.size();
            }

            Player nextPlayer = getCurrentPlayer();
            if (nextPlayer.getRole() == PlayerRole.PACMAN)
            {
                this.m_remainingSteps = 2;
            }
            else
            {
                Player pacman = getPacman();
                if (pacman != null && this.m_board.hasLineOfSight(nextPlayer.getPosition(), pacman.getPosition()))
                {
                    this.m_remainingSteps = 2;
                }
                else
                {
                    this.m_remainingSteps = 1;
                }
            }
        }
    }

    public GameMode getMode()
    {
        return this.m_mode;
    }

    public int getPacmanLives()
    {
        return this.m_pacmanLives;
    }

    public int getEatenPacGums()
    {
        return this.m_eatenPacGums;
    }

    private void initPacmanMode()
    {
        this.m_pacmanLives = PACMAN_START_LIVES;
        this.m_eatenPacGums = 0;
        this.m_remainingSteps = 2;
        this.m_canEatGhosts = false;

        // One Pacman and four ghosts on a 9 by 9 board
        this.m_players.add(new HumanPlayer("Pacman", new Position(4, 4), PlayerRole.PACMAN));
        this.m_players.add(new HumanPlayer("Blinky", new Position(4, 0), PlayerRole.GHOST));
        this.m_players.add(new HumanPlayer("Inky", new Position(4, 8), PlayerRole.GHOST));
        this.m_players.add(new HumanPlayer("Pinky", new Position(0, 4), PlayerRole.GHOST));
        this.m_players.add(new HumanPlayer("Clyde", new Position(8, 4), PlayerRole.GHOST));

        // Four pac-gums near the corners
        this.m_board.addPacGum(new Position(1, 1));
        this.m_board.addPacGum(new Position(1, 7));
        this.m_board.addPacGum(new Position(7, 1));
        this.m_board.addPacGum(new Position(7, 7));

        setupFixedPacmanWalls();
    }

    public void setupFixedPacmanWalls()
    {
        this.m_board.clearWalls();
        this.m_board.addWall(new Wall(new Position(1, 1), true));
        this.m_board.addWall(new Wall(new Position(6, 1), true));
        this.m_board.addWall(new Wall(new Position(3, 3), false));
        this.m_board.addWall(new Wall(new Position(5, 3), false));
        this.m_board.addWall(new Wall(new Position(2, 6), true));
        this.m_board.addWall(new Wall(new Position(5, 6), true));
        notifyBoardUpdated();
    }

    public void setupRandomPacmanWalls()
    {
        this.m_board.clearWalls();
        Random random = new Random();
        int size = this.m_board.getSize();
        int placed = 0;

        while (placed < PACMAN_WALL_COUNT)
        {
            int x = random.nextInt(size - 1);
            int y = random.nextInt(size - 1);
            boolean isHorizontal = random.nextBoolean();
            Wall candidate = new Wall(new Position(x, y), isHorizontal);

            if (this.m_board.canPlaceWall(candidate))
            {
                this.m_board.addWall(candidate);
                if (isValidPacmanWallLayout())
                {
                    placed++;
                }
                else
                {
                    this.m_board.removeWall(candidate);
                }
            }
        }
        notifyBoardUpdated();
    }

    public boolean addPacmanPlacementWall(Wall wall)
    {
        if (this.m_mode != GameMode.PACMAN || wall == null)
        {
            return false;
        }

        if (this.m_board.getWalls().size() < PACMAN_WALL_COUNT && this.m_board.canPlaceWall(wall))
        {
            this.m_board.addWall(wall);
            if (!isValidPacmanWallLayout())
            {
                this.m_board.removeWall(wall);
                return false;
            }

            notifyBoardUpdated();
            return true;
        }

        return false;
    }

    private boolean isValidPacmanWallLayout()
    {
        Player pacman = getPacman();
        if (pacman == null)
        {
            return true;
        }

        Position pacmanStart = pacman.getStartPosition();

        // Pacman must be able to reach every pac-gum
        for (Position pacGum : this.m_board.getPacGums())
        {
            if (this.m_board.getShortestPath(pacmanStart, pacGum).isEmpty())
            {
                return false;
            }
        }

        // Each ghost must be able to reach the start cell of Pacman
        for (Player player : this.m_players)
        {
            if (player.getRole() == PlayerRole.GHOST
                    && this.m_board.getShortestPath(player.getStartPosition(), pacmanStart).isEmpty())
            {
                return false;
            }
        }

        return true;
    }

    /* Removes all the walls of the board, before a manual placement */
    public void clearPacmanWalls()
    {
        this.m_board.clearWalls();
        notifyBoardUpdated();
    }

    /* Score of the ghosts: Pacman loses one life each time a ghost eats him */
    public int getTimesPacmanEaten()
    {
        return PACMAN_START_LIVES - this.m_pacmanLives;
    }

    /* Number of pac-gums at the start of a Pacman game */
    public int getTotalPacGums()
    {
        return PACMAN_TOTAL_GUMS;
    }

    /* Pacman wins when he has eaten all the pac-gums */
    public boolean isPacmanWinner()
    {
        return this.m_board.getPacGums().isEmpty();
    }
}