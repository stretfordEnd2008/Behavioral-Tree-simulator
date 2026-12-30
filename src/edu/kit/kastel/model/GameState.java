package edu.kit.kastel.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Immutable snapshot of the initial board as loaded from a file.
 * Holds:
 * - width/height
 * - cells without ladybugs (symbols '.', '#', '*', 'o')
 * - initial ladybug spawns with 1-based coordinates and direction
 * <p>
 * GameState is the one-time handoff object from the loader into the model.
 * The runtime model (Game) should copy this into mutable structures.
 *
 * @author uhqxi
 * @version GameState.VERSION
 */
public final class GameState {

    private static final String VERSION = "1.0";
    private static final char CELL_EMPTY = '.';
    private static final char CELL_TREE = '#';
    private static final char CELL_LEAF = '*';
    private static final char CELL_MUSHROOM = 'o';
    private static final String ERROR_HEIGHT_OUT_OF_BOUNDS = "Error heights out of bounds";
    private static final String ERROR_BOARD_EMPTY = "Error board empty or ";
    private static final String ERROR_NOT_RECTANGLE = "Error not a rectangle";
    private static final String ERROR_INVALID_SYMBOL = "ERROR";
    private static final String ERROR_OUT_OF_BOUNDS = "Error Out of bounds: ";

    private static final char CHAR_NEWLINE = '\n';
    private static final char CHAR_CARRIAGE_RETURN = '\r';
    private static final char CHAR_TAB = '\t';
    private static final String PRINTABLE_NEWLINE = "\\n";
    private static final String PRINTABLE_CARRIAGE_RETURN = "\\r";
    private static final String PRINTABLE_TAB = "\\t";

    private final int width;
    private final int height;
    private final char[][] cells;
    private final List<LadyBug> bugs;

    private GameState(int width, int height, char[][] cells, List<LadyBug> bugs) {
        this.width = width;
        this.height = height;
        this.cells = deepCopy(cells);
        this.bugs = Collections.unmodifiableList(bugs);
    }

    /**
     * Factory to build a GameState from already-parsed data.
     * This method performs basic shape/bounds validation and sorts bugs row-major.
     *
     * @param boardHeight number of rows (>0)
     * @param boardWidth  number of columns (>0)
     * @param boardCells  char grid of size [boardHeight][boardWidth] containing only '.', '#', '*', 'o'
     * @param boardBugs   initial ladybugs with 1-based coordinates
     * @return immutable GameState snapshot
     * @throws InvalidArgumentException if validation fails
     */
    public static GameState fromRaw(int boardHeight,
                                    int boardWidth,
                                    char[][] boardCells,
                                    List<LadyBug> boardBugs) throws InvalidArgumentException {

        if (boardWidth <= 0 || boardHeight <= 0) {
            throw new InvalidArgumentException(ERROR_HEIGHT_OUT_OF_BOUNDS);
        }
        if (boardCells == null || boardCells.length != boardHeight) {
            throw new InvalidArgumentException(ERROR_BOARD_EMPTY);
        }
        for (char[] row : boardCells) {
            if (row == null || row.length != boardWidth) {
                throw new InvalidArgumentException(ERROR_NOT_RECTANGLE);
            }
        }
        for (int y = 0; y < boardHeight; y++) {
            for (int x = 0; x < boardWidth; x++) {
                char cellCharacter = boardCells[y][x];
                if (cellCharacter != CELL_EMPTY && cellCharacter != CELL_TREE && cellCharacter != CELL_LEAF
                        && cellCharacter != CELL_MUSHROOM) {
                    throw new InvalidArgumentException(ERROR_INVALID_SYMBOL);
                }
            }
        }

        List<LadyBug> spawns = new ArrayList<>(boardBugs == null ? List.of() : boardBugs);
        Collections.sort(spawns, new Comparator<LadyBug>() {
            @Override
            public int compare(LadyBug bugA, LadyBug bugB) {
                if (bugA.getYCoordinate() != bugB.getYCoordinate()) {
                    return Integer.compare(bugA.getYCoordinate(), bugB.getYCoordinate());
                }
                return Integer.compare(bugA.getXCoordinate(), bugB.getXCoordinate());
            }
        });
        return new GameState(boardWidth, boardHeight, boardCells, spawns);
    }


    /**
     * returns width of game Board.
     *
     * @return width of game board
     */
    public int width() {
        return width;
    }

    /**
     * returns height of game Board.
     *
     * @return height of game board
     */
    public int height() {
        return height;
    }

    /**
     * 1-based access; throws IllegalArgumentException if out of bounds.
     *
     * @param xCoordinate xCoordinate coordinate value
     * @param yCoordinate yCoordinate coordinate value
     * @return reutrns content at particular cell
     */
    public char cellAt(int xCoordinate, int yCoordinate) {
        requireInBounds(xCoordinate, yCoordinate);
        return cells[yCoordinate - 1][xCoordinate - 1];
    }

    /**
     * Immutable view of initial ladybugs.
     *
     * @return returns iniatial list of ladybusg from board
     */
    public List<LadyBug> bugs() {
        return bugs;
    }

    /**
     * checks if coordinates are in bound.
     * @param xCoordinate x coordinaes
     * @param yCoordinate y coordinates
     * @return true if coordinates in bouds of game board ,false if coordinates in bouds of game board
     */

    public boolean inBounds(int xCoordinate, int yCoordinate) {
        return xCoordinate >= 1 && yCoordinate >= 1 && xCoordinate <= width && yCoordinate <= height;
    }



    private void requireInBounds(int xCoordinate, int yCoordinate) {
        if (!inBounds(xCoordinate, yCoordinate)) {
            throw new IllegalArgumentException(ERROR_OUT_OF_BOUNDS + "(" + xCoordinate + "," + yCoordinate + "), board="
                    + width
                    + "x"
                    + height);
        }
    }

    private static char[][] deepCopy(char[][] original) {
        char[][] copy = new char[original.length][];
        for (int i = 0; i < original.length; i++) {
            copy[i] = original[i].clone();
        }
        return copy;
    }

    private static String printable(char character) {
        return switch (character) {
            case CHAR_NEWLINE -> PRINTABLE_NEWLINE;
            case CHAR_CARRIAGE_RETURN -> PRINTABLE_CARRIAGE_RETURN;
            case CHAR_TAB -> PRINTABLE_TAB;
            default -> Character.toString(character);
        };
    }

}
