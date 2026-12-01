package quoridor.view.components;

import quoridor.controller.GameController;
import quoridor.model.Game;
import quoridor.model.board.Position;
import quoridor.model.board.Wall;
import quoridor.model.players.Player;
import quoridor.view.Theme;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Objects;
import javax.swing.*;
import java.awt.*;

public class BoardPanel extends JPanel {

    /* Size of a cell and space between cells, in pixels */
    private static final int CELL = 50;
    private static final int GAP = 8;

    /* Diameter of a pawn, smaller than a cell */
    private static final int PAWN = 30;

    /* Thickness of the outer frame and space between the board edge and the cells */
    private static final int FRAME_MARGIN = 20;
    private static final int BOARD_MARGIN = 10;

    /* Position of the first cell : the grid is shifted by both margins */
    private static final int OFFSET = FRAME_MARGIN + BOARD_MARGIN;

    /* Roundness of the corners */
    private static final int FRAME_ARC = 30;
    private static final int BOARD_ARC = 20;
    private static final int CELL_ARC = 10;
    private static final int WALL_ARC = 6;

    /* Color palette of the board */
    private static final Color FRAME = new Color(0x8A, 0x5A, 0x33);
    private static final Color BOARD = new Color(0xA9, 0x71, 0x3F);
    private static final Color CELL_COLOR = new Color(0xD9, 0xB2, 0x87);

    /* Color of a wall without owner */
    private static final Color WALL_COLOR = new Color(0x8B, 0x3A, 0x2B);

    /* Transparency of the wall preview: 0 is invisible, 255 is opaque */
    private static final int PREVIEW_ALPHA = 110;

    /* The current game to draw, given when the player starts a game */
    private Game m_game;

    /* The controller, to send the clicked cell or wall */
    private GameController m_controller;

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
                    return;
                }

                /* A click in a corridor places a wall */
                Wall wall = getWallAt(e.getX(), e.getY());
                if (wall != null) {
                    m_controller.onWallClicked(wall);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                /* We redraw only when the wall under the mouse changes */
                Wall wall = getWallAt(e.getX(), e.getY());
                if (!Objects.equals(wall, m_hoveredWall)) {
                    m_hoveredWall = wall;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                /* The mouse left the board: no more preview */
                m_hoveredWall = null;
                repaint();
            }
        };

        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /* To give the game to the board, then draw it */
    public void setGame(Game game) {
        this.m_game = game;
        this.m_hoveredWall = null;

        /* The panel size depends on the grid size (9 or 11), plus the margins on both sides */
        int totalPixels = getGridPixels() + OFFSET * 2;
        setPreferredSize(new Dimension(totalPixels, totalPixels));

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

        drawFrame(g2);
        drawBoard(g2);
        drawCells(g2);
        drawWalls(g2);
        drawWallPreview(g2);
        drawPawns(g2);
    }

    /* Outer wooden frame: fills the whole panel */
    private void drawFrame(Graphics2D g2) {
        g2.setColor(FRAME);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), FRAME_ARC, FRAME_ARC);
    }

    /* Inner board: inside the frame, around the cells */
    private void drawBoard(Graphics2D g2) {
        int boardSize = getGridPixels() + BOARD_MARGIN * 2;
        g2.setColor(BOARD);
        g2.fillRoundRect(FRAME_MARGIN, FRAME_MARGIN, boardSize, boardSize, BOARD_ARC, BOARD_ARC);
    }

    /* Cells: one loop for the columns, one for the rows, shifted by the margins */
    private void drawCells(Graphics2D g2) {
        int size = m_game.getBoard().getSize();

        g2.setColor(CELL_COLOR);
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
            /* Same color as the pawn of the player who placed the wall */
            int ownerIndex = players.indexOf(wall.getOwner());
            if (ownerIndex == -1) {
                g2.setColor(WALL_COLOR);
            }
            else {
                g2.setColor(Theme.getPawnColor(ownerIndex));
            }

            fillWall(g2, wall);
        }
    }

    /* Preview of the wall under the mouse, in the transparent color of the current player */
    private void drawWallPreview(Graphics2D g2) {
        if (m_hoveredWall == null) {
            return;
        }

        /* No preview if the current player has no wall left or if the place is taken */
        Player currentPlayer = m_game.getCurrentPlayer();
        if (currentPlayer.getRemainingWalls() <= 0 || !m_game.getBoard().canPlaceWall(m_hoveredWall)) {
            return;
        }

        /* Color of the current player, with transparency */
        int playerIndex = m_game.getPlayers().indexOf(currentPlayer);
        Color color = Theme.getPawnColor(playerIndex);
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
        }
        else {
            /* In the corridor on the right of the anchor cell */
            x = cellX + CELL;
            y = cellY;
            width = GAP;
            height = CELL * 2 + GAP;
        }

        g2.fillRoundRect(x, y, width, height, WALL_ARC, WALL_ARC);
    }

    /* Pawns: one circle per player, centered in its cell */
    private void drawPawns(Graphics2D g2) {
        List<Player> players = m_game.getPlayers();

        for (int i = 0; i < players.size(); i++) {
            /* The player number i and its position on the grid */
            Player player = players.get(i);
            Position position = player.getPosition();

            /* Top-left corner of its cell, in pixels */
            int cellX = OFFSET + position.getX() * (CELL + GAP);
            int cellY = OFFSET + position.getY() * (CELL + GAP);

            /* Shift to center the pawn in the cell */
            int shift = (CELL - PAWN) / 2;

            /* Each player has its own color */
            g2.setColor(Theme.getPawnColor(i));
            g2.fillOval(cellX + shift, cellY + shift, PAWN, PAWN);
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

        /* Number of the column and the row (one cell + one corridor = CELL + GAP pixels) */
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

        /* Pixels from the top-left corner of the grid, without the margins */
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
            wx = (insideX < CELL / 2) ? column - 1 : column;
        }
        else {
            /* Corridor after the last column, or point in the margin at the bottom */
            if (column >= size - 1 || row >= size) {
                return null;
            }

            /* On the right of the column, and towards the closest intersection */
            isHorizontal = false;
            wx = column;
            wy = (insideY < CELL / 2) ? row - 1 : row;
        }

        /* Near the edge of the board, the wall is moved back inside */
        wx = Math.max(0, Math.min(wx, size - 2));
        wy = Math.max(0, Math.min(wy, size - 2));

        return new Wall(new Position(wx, wy), isHorizontal);
    }
}