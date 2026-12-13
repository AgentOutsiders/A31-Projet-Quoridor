package quoridor.view.components;

import quoridor.controller.GameController;
import quoridor.model.Game;
import quoridor.model.GameMode;
import quoridor.model.board.Board;
import quoridor.model.board.Position;
import quoridor.model.board.Wall;
import quoridor.model.players.GoalAxis;
import quoridor.model.players.Player;
import quoridor.view.Palette;
import quoridor.view.Theme;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Objects;
import javax.swing.*;
import java.awt.*;


/* The board: cells, walls, pawns, and the help for the current player */
public class BoardPanel extends JPanel {

    /* Size of a cell and space between cells, in pixels */
    private static final int CELL = 50;
    private static final int GAP = 8;

    /* Number of walls placed before a Pacman game */
    private static final int PACMAN_WALL_COUNT = 6;

    /* Diameter of a pawn, smaller than a cell */
    private static final int PAWN = 30;

    /* Size of a character picture in Pacman mode, a little smaller than a cell */
    private static final int PICTURE = 42;

    /* Diameter of a pac-gum, smaller than a pawn */
    private static final int PAC_GUM_SIZE = 15;

    /* Thickness of the outer frame and space between the board edge and the cells */
    private static final int FRAME_MARGIN = 20;
    private static final int BOARD_MARGIN = 10;

    /* Space around the frame, where the goal of the current player is drawn */
    private static final int GOAL_AREA = 28;

    /* Position of the first cell: the grid is shifted by the goal area and both margins */
    private static final int OFFSET = GOAL_AREA + FRAME_MARGIN + BOARD_MARGIN;

    /* Roundness of the corners */
    private static final int FRAME_ARC = 30;
    private static final int BOARD_ARC = 20;
    private static final int CELL_ARC = 10;
    private static final int WALL_ARC = 6;

    /* Transparency of the wall preview: 0 is invisible, 255 is opaque */
    private static final int PREVIEW_ALPHA = 110;

    /* Goal line of the current player: thickness, text and font */
    private static final int GOAL_LINE = 6;
    private static final String GOAL_TEXT = "Arrivée";
    private static final Font GOAL_FONT = new Font("SansSerif", Font.BOLD, 14);

    /* Shape of a move arrow pointing up, centered on (0, 0): tip, head, then shaft */
    private static final int[] ARROW_X = {0, 14, 6, 6, -6, -6, -14};
    private static final int[] ARROW_Y = {-18, -2, -2, 16, 16, -2, -2};

    /* Transparency of the move arrows: 0 is invisible, 255 is opaque */
    private static final int ARROW_ALPHA = 150;

    /* The current game to draw, given when the player starts a game */
    private Game m_game;

    /* False on the placement page: no arrows and no hand cursor, nobody plays yet */
    private boolean m_showArrows = true;

    /* The controller, to send the clicked cell or wall */
    private GameController m_controller;

    /* The cell under the mouse, or null if the mouse is not on a cell */
    private Position m_hoveredCell;

    /* The frame, the board, the cells and the walls, drawn once and copied at each repaint */
    private BufferedImage m_backgroundImage;

    /* True on the placement page in manual mode: the wall under the mouse is previewed */
    private boolean m_showPlacementPreview;

    /* The wall under the mouse, or null if the mouse is not on a corridor */
    private Wall m_hoveredWall;

    public BoardPanel(GameController controller) {
        /* We draw the whole background ourselves, with rounded corners */
        setOpaque(false);

        this.m_controller = controller;

        /* One listener for the clicks and for the moves of the mouse */
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                /* A click on a cell moves the pawn */
                Position cell = getCellAt(e.getX(), e.getY());
                if (cell != null) {
                    m_controller.onCellClicked(cell);
                } else {
                    /* A click in a corridor places a wall */
                    Wall wall = getWallAt(e.getX(), e.getY());
                    if (wall != null) {
                        m_controller.onWallClicked(wall);
                    }
                }

                /* The pawn may have moved: the cursor must be computed again */
                updateCursor();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                /* We redraw only when the wall under the mouse changes */
                Wall wall = getWallAt(e.getX(), e.getY());
                if (!Objects.equals(wall, m_hoveredWall)) {
                    m_hoveredWall = wall;
                    repaint();
                }

                /* We redraw only when the cell under the mouse changes */
                Position cell = getCellAt(e.getX(), e.getY());
                if (!Objects.equals(cell, m_hoveredCell)) {
                    m_hoveredCell = cell;
                    updateCursor();
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                /* The mouse left the board: no more preview */
                m_hoveredWall = null;
                m_hoveredCell = null;
                updateCursor();
                repaint();
            }
        };

        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /* To give the game to the board, then draw it */
    public void setGame(Game game) {
        this.m_game = game;
        this.m_hoveredCell = null;
        this.m_hoveredWall = null;

        /* The panel size depends on the grid size (9 or 11), plus the margins on both sides */
        int totalPixels = getTotalPixels();
        setPreferredSize(new Dimension(totalPixels, totalPixels));

        /* The board must never be squeezed: its minimum size is its real size */
        setMinimumSize(new Dimension(totalPixels, totalPixels));

        /* The background is drawn once for this game */
        updateBackground();

        /* The layout must take the new size into account, then we redraw */
        revalidate();
        repaint();
    }

    /* Width (and height) of the grid of cells, without the margins */
    private int getGridPixels() {
        int size = m_game.getBoard().getSize();
        return size * CELL + (size - 1) * GAP;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        /* Nothing to draw before a game is started */
        if (m_game == null) {
            return;
        }

        /* Smooth rounded corners */
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        /* From the outside to the inside, then from the bottom to the top */
        drawGoalLine(g2);

        /* The frame, the board, the cells and the walls, drawn once in updateBackground */
        g2.drawImage(m_backgroundImage, 0, 0, null);

        drawPacGums(g2);
        drawWallPreview(g2);
        drawPawns(g2);
        drawMoveArrows(g2);
    }

    /* Goal line of the current player, with the word "Arrivée" in the middle */
    private void drawGoalLine(Graphics2D g2) {
        /* No goal line in Pacman mode: the players do not have to reach an edge */
        if (m_game.getMode() == GameMode.PACMAN) {
            return;
        }

        Palette palette = Theme.getCurrent();

        Player currentPlayer = m_game.getCurrentPlayer();
        Color color = getPlayerColor(m_game.getPlayers().indexOf(currentPlayer));

        /* Its goal is a row or a column, on one side of the grid */
        boolean horizontal = currentPlayer.getGoalAxis() == GoalAxis.GOAL_Y;
        boolean atStart = currentPlayer.getGoalCoordinate() == 0;

        /* Position of the line: in the middle of the goal area, on the side of the goal */
        int gridPixels = getGridPixels();
        int center = getWidth() / 2;
        int shift = center - GOAL_AREA / 2;

        int side;
        if (atStart) {
            side = center - shift;
        } else {
            side = center + shift;
        }

        int centerX;
        int centerY;
        if (horizontal) {
            centerX = center;
            centerY = side;
        } else {
            centerX = side;
            centerY = center;
        }

        /* For the left and right edges, we turn the drawing a quarter turn */
        Graphics2D g = (Graphics2D) g2.create();
        if (!horizontal) {
            if (atStart) {
                g.rotate(-Math.PI / 2, centerX, centerY);
            } else {
                g.rotate(Math.PI / 2, centerX, centerY);
            }
        }

        /* Size of the word, and of the gap left for it in the middle of the line */
        g.setFont(GOAL_FONT);
        FontMetrics metrics = g.getFontMetrics();
        int textWidth = metrics.stringWidth(GOAL_TEXT);
        int padding = 8;
        int gap = textWidth + 2 * padding;

        /* The line, as long as the grid, in two parts on each side of the word */
        int start = centerX - gridPixels / 2;
        int end = centerX + gridPixels / 2;
        int partLength = (end - start - gap) / 2;

        g.setColor(color);
        g.fillRoundRect(start, centerY - GOAL_LINE / 2, partLength, GOAL_LINE, GOAL_LINE, GOAL_LINE);
        g.fillRoundRect(end - partLength, centerY - GOAL_LINE / 2, partLength, GOAL_LINE, GOAL_LINE, GOAL_LINE);

        /* The word in the gap, with nothing behind it */
        g.setColor(palette.getText());
        g.drawString(GOAL_TEXT, centerX - textWidth / 2, centerY + (metrics.getAscent() - metrics.getDescent()) / 2);

        g.dispose();
    }

    /* Outer frame, inside the goal area */
    private void drawFrame(Graphics2D g2) {
        int totalPixels = getTotalPixels();
        g2.setColor(Theme.getCurrent().getFrame());
        g2.fillRoundRect(GOAL_AREA, GOAL_AREA, totalPixels - 2 * GOAL_AREA, totalPixels - 2 * GOAL_AREA, FRAME_ARC, FRAME_ARC);
    }


    /* Inner board: inside the frame, around the cells */
    private void drawBoard(Graphics2D g2) {
        int boardSize = getGridPixels() + BOARD_MARGIN * 2;
        int start = GOAL_AREA + FRAME_MARGIN;
        g2.setColor(Theme.getCurrent().getBoard());
        g2.fillRoundRect(start, start, boardSize, boardSize, BOARD_ARC, BOARD_ARC);
    }

    /* Cells: one loop for the columns, one for the rows, shifted by the margins */
    private void drawCells(Graphics2D g2) {
        int size = m_game.getBoard().getSize();

        g2.setColor(Theme.getCurrent().getCell());
        for (int column = 0; column < size; column++) {
            for (int row = 0; row < size; row++) {
                int x = OFFSET + column * (CELL + GAP);
                int y = OFFSET + row * (CELL + GAP);
                g2.fillRoundRect(x, y, CELL, CELL, CELL_ARC, CELL_ARC);
            }
        }
    }

    /* Placed walls, each one in the color of the player who placed it */
    private void drawWalls(Graphics2D g2) {
        List<Player> players = m_game.getPlayers();

        for (Wall wall : m_game.getBoard().getWalls()) {
            /* Same color as the pawn of the player who placed the wall, accent color if no owner */
            int ownerIndex = players.indexOf(wall.getOwner());
            if (ownerIndex == -1) {
                g2.setColor(Theme.getCurrent().getAccent());
            } else {
                g2.setColor(getPlayerColor(ownerIndex));
            }

            fillWall(g2, wall);
        }

    }

    /* Draws the pac-gums left on the board, as small circles in the middle of their cell */
    private void drawPacGums(Graphics2D g2) {
        /* Pac-gums only exist in Pacman mode */
        if (m_game.getMode() != GameMode.PACMAN) {
            return;
        }

        List<Position> pacGums = m_game.getBoard().getPacGums();

        /* Shift to center the pac-gum in the cell */
        int shift = (CELL - PAC_GUM_SIZE) / 2;
        g2.setColor(Theme.getPacGumColor());

        for (Position pos : pacGums) {
            int cellX = OFFSET + pos.getX() * (CELL + GAP);
            int cellY = OFFSET + pos.getY() * (CELL + GAP);
            g2.fillOval(cellX + shift, cellY + shift, PAC_GUM_SIZE, PAC_GUM_SIZE);
        }
    }

    /* Preview of the wall under the mouse, in the transparent color of the current player */
    private void drawWallPreview(Graphics2D g2) {
        if (m_hoveredWall == null) {
            return;
        }

        /* Placement page in manual mode: preview the wall if it can still be placed */
        if (m_showPlacementPreview) {
            Board board = m_game.getBoard();
            if (board.getWalls().size() < PACMAN_WALL_COUNT && board.canPlaceWall(m_hoveredWall)) {
                Color color = Theme.getCurrent().getAccent();
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), PREVIEW_ALPHA));
                fillWall(g2, m_hoveredWall);
            }
            return;
        }

        /* No wall can be placed during a Pacman game */
        if (m_game.getMode() == GameMode.PACMAN) {
            return;
        }

        /* No preview if the current player has no wall left or if the place is taken */
        Player currentPlayer = m_game.getCurrentPlayer();
        if (currentPlayer.getRemainingWalls() <= 0 || !m_game.getBoard().canPlaceWall(m_hoveredWall)) {
            return;
        }

        /* Color of the current player, with transparency */
        int playerIndex = m_game.getPlayers().indexOf(currentPlayer);
        Color color = getPlayerColor(playerIndex);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), PREVIEW_ALPHA));

        fillWall(g2, m_hoveredWall);
    }

    /* Fills the rectangle of a wall, with the color already set on g2 */
    private void fillWall(Graphics2D g2, Wall wall) {
        /* Top-left corner of the anchor cell, in pixels */
        Position pos = wall.getPosition();
        int cellX = OFFSET + pos.getX() * (CELL + GAP);
        int cellY = OFFSET + pos.getY() * (CELL + GAP);

        int x, y, width, height;

        if (wall.isHorizontal()) {
            /* In the corridor under the anchor cell */
            x = cellX;
            y = cellY + CELL;
            width = CELL * 2 + GAP;
            height = GAP;
        } else {
            /* In the corridor on the right of the anchor cell */
            x = cellX + CELL;
            y = cellY;
            width = GAP;
            height = CELL * 2 + GAP;
        }

        g2.fillRoundRect(x, y, width, height, WALL_ARC, WALL_ARC);
    }

    /* One arrow in each cell where the current player can go, pointing away from its pawn */
    private void drawMoveArrows(Graphics2D g2) {
        /* No arrows while the computer plays or on the placement page */
        if (m_game.isBotTurn() || !m_showArrows) {
            return;
        }

        /* Color of the current player: transparent inside, darker outline */
        Player currentPlayer = m_game.getCurrentPlayer();
        Color color = getPlayerColor(m_game.getPlayers().indexOf(currentPlayer));
        Color fill = new Color(color.getRed(), color.getGreen(), color.getBlue(), ARROW_ALPHA);
        Color outline = color.darker();

        Position from = currentPlayer.getPosition();

        for (Position target : m_game.getValidMovesForCurrentPlayer()) {
            /* Direction from the pawn to the target cell */
            int dx = target.getX() - from.getX();
            int dy = target.getY() - from.getY();

            /* The arrow points up, so we turn it towards the target */
            double angle = Math.atan2(dy, dx) + Math.PI / 2;

            /* Center of the target cell, in pixels */
            int centerX = OFFSET + target.getX() * (CELL + GAP) + CELL / 2;
            int centerY = OFFSET + target.getY() * (CELL + GAP) + CELL / 2;

            /* Move and turn a copy of g2, then draw the arrow at (0, 0) */
            Graphics2D g = (Graphics2D) g2.create();
            g.translate(centerX, centerY);
            g.rotate(angle);

            /* The arrow under the mouse is opaque, to show that the cell can be clicked */
            if (target.equals(m_hoveredCell)) {
                g.setColor(color);
            } else {
                g.setColor(fill);
            }
            g.fillPolygon(ARROW_X, ARROW_Y, ARROW_X.length);

            /* Darker outline around the arrow */
            g.setColor(outline);
            g.setStroke(new BasicStroke(2f));
            g.drawPolygon(ARROW_X, ARROW_Y, ARROW_X.length);

            g.dispose();
        }
    }

    /* Pawns: one per player, centered in its cell */
    private void drawPawns(Graphics2D g2) {
        List<Player> players = m_game.getPlayers();

        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);

            /* A ghost eaten by Pacman is not on the board anymore */
            if (player.isEliminated()) {
                continue;
            }

            Position position = player.getPosition();

            /* Top-left corner of its cell, in pixels */
            int cellX = OFFSET + position.getX() * (CELL + GAP);
            int cellY = OFFSET + position.getY() * (CELL + GAP);

            /* Shift to center the pawn in the cell */
            int shift = (CELL - PAWN) / 2;

            /* In Pacman mode, the picture of the character, otherwise a circle of the player's color */
            Image picture = null;
            if (m_game.getMode() == GameMode.PACMAN) {
                picture = Theme.getPacmanPawnImage(i);
            }

            if (picture != null) {
                int pictureShift = (CELL - PICTURE) / 2;
                g2.drawImage(picture, cellX + pictureShift, cellY + pictureShift, PICTURE, PICTURE, null);
            } else {
                g2.setColor(getPlayerColor(i));
                g2.fillOval(cellX + shift, cellY + shift, PAWN, PAWN);
            }
        }
    }

    /* Hand cursor when the mouse is on a cell where the current player can go */
    private void updateCursor() {
        boolean canGo = m_game != null
                && m_showArrows
                && !m_game.isBotTurn()
                && m_hoveredCell != null
                && m_game.getValidMovesForCurrentPlayer().contains(m_hoveredCell);

        if (canGo) {
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        } else {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    /* Converts a click in pixels into the cell under it, or null if it is not on a cell */
    private Position getCellAt(int pixelX, int pixelY) {
        if (m_game == null) {
            return null;
        }

        /* Pixels from the top-left corner of the grid, without the margins */
        int gridX = pixelX - OFFSET;
        int gridY = pixelY - OFFSET;

        /* Click on the frame, before the grid */
        if (gridX < 0 || gridY < 0) {
            return null;
        }

        /* Number of the column and of the row, a cell with its corridor is CELL + GAP pixels */
        int column = gridX / (CELL + GAP);
        int row = gridY / (CELL + GAP);

        /* Position inside this cell + corridor block */
        int insideX = gridX % (CELL + GAP);
        int insideY = gridY % (CELL + GAP);

        /* Click in a corridor, between two cells */
        if (insideX >= CELL || insideY >= CELL) {
            return null;
        }

        /* Click after the last cell */
        int size = m_game.getBoard().getSize();
        if (column >= size || row >= size) {
            return null;
        }

        return new Position(column, row);
    }

    /* Converts a point in pixels into the wall that would be placed there, or null */
    private Wall getWallAt(int pixelX, int pixelY) {
        if (m_game == null) {
            return null;
        }

        int gridX = pixelX - OFFSET;
        int gridY = pixelY - OFFSET;

        /* Point on the frame, before the grid */
        if (gridX < 0 || gridY < 0) {
            return null;
        }

        /* Column, row and position inside the cell + corridor block */
        int column = gridX / (CELL + GAP);
        int row = gridY / (CELL + GAP);
        int insideX = gridX % (CELL + GAP);
        int insideY = gridY % (CELL + GAP);

        /* A wall needs exactly one corridor: not on a cell, not on an intersection */
        boolean isVerticalCorridor = insideX >= CELL;
        boolean isHorizontalCorridor = insideY >= CELL;
        if (isVerticalCorridor == isHorizontalCorridor) {
            return null;
        }

        int wx;
        int wy;
        boolean isHorizontal;
        int size = m_game.getBoard().getSize();

        if (isHorizontalCorridor) {
            /* Corridor after the last row, or point in the margin on the right */
            if (row >= size - 1 || column >= size) {
                return null;
            }

            /* Under the row, and towards the closest intersection */
            isHorizontal = true;
            wy = row;
            if (insideX < CELL / 2) {
                wx = column - 1;
            } else {
                wx = column;
            }
        } else {
            /* Corridor after the last column, or point in the margin at the bottom */
            if (column >= size - 1 || row >= size) {
                return null;
            }

            /* On the right of the column, and towards the closest intersection */
            isHorizontal = false;
            wx = column;
            if (insideY < CELL / 2) {
                wy = row - 1;
            } else {
                wy = row;
            }
        }

        /* Near the edge of the board, the wall is moved back inside */
        wx = Math.max(0, Math.min(wx, size - 2));
        wy = Math.max(0, Math.min(wy, size - 2));

        return new Wall(new Position(wx, wy), isHorizontal);
    }

    /* Color of the player number index: the Pacman colors are different from the classic ones */
    private Color getPlayerColor(int index) {
        if (m_game.getMode() == GameMode.PACMAN) {
            return Theme.getPacmanPawnColor(index);
        }
        return Theme.getPawnColor(index);
    }

    /* Shows or hides the move arrows and the hand cursor */
    public void setShowArrows(boolean showArrows) {
        this.m_showArrows = showArrows;
    }

    /* Shows or hides the wall preview of the manual placement */
    public void setShowPlacementPreview(boolean showPlacementPreview) {
        this.m_showPlacementPreview = showPlacementPreview;
    }

    /* Draws the parts that only change with a new wall, a new game or a new theme, once in an image */
    public void updateBackground() {
        if (m_game == null) {
            return;
        }

        int totalPixels = getTotalPixels();
        m_backgroundImage = new BufferedImage(totalPixels, totalPixels, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2 = m_backgroundImage.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawFrame(g2);
        drawBoard(g2);
        drawCells(g2);
        drawWalls(g2);

        g2.dispose();
        repaint();
    }



    /* Total size of the square panel, including grid, margins and goal area */
    private int getTotalPixels() {
        return getGridPixels() + OFFSET * 2;
    }

}