package edu.kit.kastel.model;
import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.Deque;
import java.util.ArrayDeque;
/**
 * Represents the core game model, managing the board, ladybugs, and their behaviors.
 * @author uhqxi
 */
public class Game {
    private static final String ERR_OUT_OF_BOARD = "Error Out of board";
    private static final String ERR_UNKNOWN_CELL = "Error Unknown cell";
    private static final String ERR_BUG_OR_ROOT_NULL = "Error bug/root null";
    private static final String ERR_OUT_OF_BOARD_MSG = "Out of board";
    private static final String ERR_OUT_OF_BOARD_FULL_MSG = "Error Out of board";
    private static final char BUG_UP_CELL = '^';
    private static final char BUG_RIGHT_CELL = '>';
    private static final char BUG_DOWN_CELL = 'v';
    private static final char BUG_LEFT_CELL = '<';
    private static final char CELL_EMPTY = '.';
    private static final char CELL_TREE = '#';
    private static final char CELL_LEAF = '*';
    private static final char CELL_MUSHROOM = 'o';
    private static final char CELL_BUG_UP = '^';
    private static final char CELL_BUG_RIGHT = '>';
    private static final char CELL_BUG_DOWN = 'v';
    private static final char CELL_BUG_LEFT = '<';
    private static final String BRACKET_OPEN = "(";
    private static final String BRACKET_CLOSE = ")";
    private static final String COMMA = ",";
    private static final String COLON = ":";
    private static final String SPACE = " ";
    int height;
    int width;
    private char[][] playBoard;
    private List<LadyBug> ladyBugsList;
    private final Map<LadyBug, Node> behaviorByBug = new LinkedHashMap<>();
    private int nextBugIndex = 0;
    /**
     * Loads the game state into the model.
     * @param gameState the state of the game to load
     * @throws InvalidArgumentException if the game state is invalid
     */
    public void loadGame(GameState gameState) throws InvalidArgumentException {
        int idCounter = 1;
        this.height = gameState.height();
        this.width = gameState.width();
        this.playBoard = new char[this.height][this.width];
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                this.playBoard[y][x] = gameState.cellAt(x + 1, y + 1);
            }
        }
        this.ladyBugsList = new ArrayList<LadyBug>();
        for (LadyBug bug : gameState.bugs()) {

            this.ladyBugsList.add(new LadyBug(idCounter, bug.getXCoordinate(),
                    bug.getYCoordinate(), bug.getDirection())); // Bug ist mutable
            idCounter++;

        }
    }
    /**
     * Attaches a behavior tree to the specified ladybug.
     * @param ladyBug the ladybug to attach the behavior to
     * @param root    the root node of the behavior tree
     * @throws IllegalArgumentException if ladyBug or root is null
     */
    public void attachBehaviour(LadyBug ladyBug, Node root) {
        if (ladyBug == null || root == null) {
            throw new IllegalArgumentException(ERR_BUG_OR_ROOT_NULL);
        }
        behaviorByBug.put(ladyBug, root);
    }
    /**
     * Returns the behavior tree associated with the given ladybug.
     * @param ladyBug the ladybug whose behavior is requested
     * @return the root node of the behavior tree, or null if none is attached
     */
    public Node behaviorOf(LadyBug ladyBug) {
        return behaviorByBug.get(ladyBug);
    }
    /**
     * Returns the ladybug with the specified ID.
     * @param id the ID of the ladybug
     * @return the ladybug with the given ID, or null if not found
     */
    public LadyBug getLadyBugById(int id) {
        if (ladyBugsList == null) {   // <- guard
            return null;
        }
        for (LadyBug bug : ladyBugsList) {
            if (bug.getBugId() == id) {   // assumes LadyBug has getBugId()
                return bug;
            }

        }
        return null;
    }
    /**
     * Returns an unmodifiable list of all ladybugs in the game.
     * @return the list of ladybugs
     */
    public List<LadyBug> getLadyBugsList() {
        return (ladyBugsList == null)
                ? java.util.Collections.emptyList()
                : java.util.Collections.unmodifiableList(ladyBugsList);
    }
    /**
     * Returns the height of the game board.
     * @return the board height
     */
    public int getHeight() {
        return height;
    }
    /**
     * Returns the width of the game board.
     * @return the board width
     */
    public int getWidth() {
        return width;
    }
    /**
     * Checks if the specified coordinates are within the bounds of the board.
     * @param xCoordinate the xCoordinate-coordinate (1-based)
     * @param yCoordinate the yCoordinate-coordinate (1-based)
     * @return true if (xCoordinate,yCoordinate) is within the board, false otherwise
     */
    public boolean inBounds(int xCoordinate, int yCoordinate) {
        return xCoordinate >= 1 && xCoordinate <= this.width && yCoordinate >= 1 && yCoordinate <= this.height;
    }

    private static int getCurrentDirectionX(Direction direction) {
        return switch (direction) {
            case RIGHT -> 1;
            case LEFT -> -1;
            default -> 0;
        };
    }

    private static int getCurrentDirectionY(Direction direction) {
        return switch (direction) {
            case UP -> -1;
            case DOWN -> 1;
            default -> 0;
        };
    }

    /**
     * Returns the x-coordinate of the position the ladybug will move to next.
     * @param bug the ladybug
     * @return the next x-coordinate (1-based)
     */
    public int getNextDirectionX(LadyBug bug) {
        return bug.getXCoordinate() + getCurrentDirectionX(bug.getDirection());
    }
    /**
     * Returns the y-coordinate of the position the ladybug will move to next.
     *
     * @param bug the ladybug
     * @return the next y-coordinate (1-based)
     */
    public int getNextDirectionY(LadyBug bug) {
        return bug.getYCoordinate() + getCurrentDirectionY(bug.getDirection());
    }
    /**
     * Returns the pawn at the specified position.
     *
     * @param xCoordinate the xCoordinate-coordinate (1-based)
     * @param yCoordinate the yCoordinate-coordinate (1-based)
     * @return the pawn at the given position
     * @throws IndexOutOfBoundsException if the position is out of bounds
     * @throws IllegalStateException     if the cell contains an unknown symbol
     */
    public GamePawns getpawnAt(int xCoordinate, int yCoordinate) {
        if (!inBounds(xCoordinate, yCoordinate)) {
            throw new IndexOutOfBoundsException(ERR_OUT_OF_BOARD + COLON + SPACE + BRACKET_OPEN
                    + xCoordinate + COMMA + yCoordinate + BRACKET_CLOSE);
        }
        char cells = playBoard[yCoordinate - 1][xCoordinate - 1];
        return switch (cells) {
            case CELL_EMPTY -> GamePawns.EMPTY;
            case CELL_TREE -> GamePawns.TREE;
            case CELL_LEAF -> GamePawns.LEAF;
            case CELL_MUSHROOM -> GamePawns.MUSHROOM;
            case CELL_BUG_UP -> GamePawns.BUG_UP;
            case CELL_BUG_RIGHT -> GamePawns.BUG_RIGHT;
            case CELL_BUG_DOWN -> GamePawns.BUG_DOWN;
            case CELL_BUG_LEFT -> GamePawns.BUG_LEFT;
            default -> throw new IllegalStateException(ERR_UNKNOWN_CELL + cells + SPACE
                    + BRACKET_OPEN + xCoordinate + COMMA + yCoordinate + BRACKET_CLOSE);
        };
    }

    /**
     * Sets the pawn at the specified position if it is currently empty.
     *
     * @param xCoordinate    the xCoordinate-coordinate (1-based)
     * @param yCoordinate    the yCoordinate-coordinate (1-based)
     * @param pawn the pawn to set
     * @throws IndexOutOfBoundsException if the position is out of bounds
     */
    public void setPawnAt(int xCoordinate, int yCoordinate, GamePawns pawn) {
        if (!inBounds(xCoordinate, yCoordinate)) {
            throw new IndexOutOfBoundsException(ERR_OUT_OF_BOARD + COLON
                    + SPACE + BRACKET_OPEN + xCoordinate + COMMA + yCoordinate + BRACKET_CLOSE);
        }
        if (playBoard[yCoordinate - 1][xCoordinate - 1] == GamePawns.EMPTY.getSymbol()) {
            playBoard[yCoordinate - 1][xCoordinate - 1] = pawn.getSymbol();
        }

    }

    /**
     * Determines if there is a path between two points on the board consisting only of empty cells.
     *
     * @param firstElementX  the x-coordinate of the start point (1-based)
     * @param firstElementY  the y-coordinate of the start point (1-based)
     * @param secondElementX the x-coordinate of the end point (1-based)
     * @param secondElementY the y-coordinate of the end point (1-based)
     * @return a Result indicating SUCCESS if a path exists, FAILURE otherwise
     */
    public Result existsPath(int firstElementX, int firstElementY, int secondElementX, int secondElementY) {
        if (!inBounds(firstElementX, firstElementY) || !inBounds(secondElementX, secondElementY)) {
            return new Result(ResultTypes.FAILURE);
        }
        GamePawns startPawn = getpawnAt(firstElementX, firstElementY);
        GamePawns endPawn = getpawnAt(secondElementX, secondElementY);

        if (endPawn != GamePawns.EMPTY) {
            return new Result(ResultTypes.FAILURE);
        }

        boolean startPassable =
                startPawn == GamePawns.EMPTY
                        ||
                        startPawn == GamePawns.BUG_UP
                        ||
                        startPawn == GamePawns.BUG_RIGHT
                        ||
                        startPawn == GamePawns.BUG_DOWN
                        ||
                        startPawn == GamePawns.BUG_LEFT;

        if (!startPassable) {
            return new Result(ResultTypes.FAILURE);
        }

        boolean[][] visited = new boolean[height][width];
        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{firstElementX - 1, firstElementY - 1});
        visited[firstElementY - 1][firstElementX - 1] = true;

        while (!queue.isEmpty()) {
            int[] pos = queue.poll();
            int cx = pos[0];
            int cy = pos[1];
            if (cx == secondElementX - 1 && cy == secondElementY - 1) {
                return new Result(ResultTypes.SUCCESS);
            }

            for (int[] direction : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int nx = cx + direction[0];
                int ny = cy + direction[1];
                if (nx >= 0 && nx < width && ny >= 0 && ny < height
                        &&
                        !visited[ny][nx] && getpawnAt(nx + 1, ny + 1) == GamePawns.EMPTY) {
                    visited[ny][nx] = true;
                    queue.add(new int[]{nx, ny});
                }
            }
        }
        return new Result(ResultTypes.FAILURE);
    }

    /**
     * Clears the pawn at the specified position, setting it to empty.
     *
     * @param xCoordinate the xCoordinate-coordinate (1-based)
     * @param yCoordinate the yCoordinate-coordinate (1-based)
     * @throws IndexOutOfBoundsException if the position is out of bounds
     */
    public void clearPawnAt(int xCoordinate, int yCoordinate) {
        if (!inBounds(xCoordinate, yCoordinate)) {
            throw new IndexOutOfBoundsException(ERR_OUT_OF_BOARD_MSG + COLON
                    + SPACE + BRACKET_OPEN + xCoordinate + COMMA + yCoordinate + BRACKET_CLOSE);
        }
        playBoard[yCoordinate - 1][xCoordinate - 1] = GamePawns.EMPTY.getSymbol();
    }

    /**
     * Returns the next ladybug that has an attached behavior, cycling through the list.
     *
     * @return the next ladybug with behavior, or null if none have behavior
     */
    public LadyBug nextBugWithBehavior() {
        if (ladyBugsList == null || ladyBugsList.isEmpty()) {
            return null;
        }

        int ladyBugLength = ladyBugsList.size();
        int start = nextBugIndex;

        do {
            LadyBug candidate = ladyBugsList.get(nextBugIndex);
            nextBugIndex = (nextBugIndex + 1) % ladyBugLength;
            if (behaviorByBug.get(candidate) != null) {
                return candidate;
            }
        } while (nextBugIndex != start);

        return null;
    }

    /**
     * Checks whether the specified ladybug has an attached behavior.
     *
     * @param bug the ladybug to check
     * @return true if the ladybug has a behavior, false otherwise
     */
    public boolean hasBehavior(LadyBug bug) {
        return behaviorByBug.get(bug) != null;
    }

    /**
     * Returns a list of ladybugs without attached behaviors.
     *
     * @return the list of ladybugs without behavior
     */
    public List<LadyBug> ladyBugsWithoutBehavior() {
        List<LadyBug> result = new ArrayList<>();
        for (LadyBug bug : ladyBugsList) {
            if (!hasBehavior(bug)) {
                result.add(bug);
            }
        }
        return result;
    }

    /**
     * stores all ladybugs which have a behaviour tree attached to them.
     *
     * @return list of ladybugs which have behavioural trees attached to them
     */
    public List<LadyBug> ladyBugsWithBehavior() {
        return new ArrayList<>(behaviorByBug.keySet());
    }


    /**
     * Clears all behaviors from all ladybugs.
     */
    public void clearAllBehaviours() {
        behaviorByBug.clear();
    }

    /**
     * removes the character of ladybug {@param b}from the board.
     *
     * @param bug ladybug whose character has to be removed fromthe board
     */
    public void removeBugFromBoard(LadyBug bug) {
        // defensive: only clear if coordinates are in-bounds
        if (inBounds(bug.getXCoordinate(), bug.getYCoordinate())) {
            clearPawnAt(bug.getXCoordinate(), bug.getYCoordinate());
        }

    }

    /**
     * Overwrite the cell with the bug’s facing glyph, regardless of what is there.
     *
     * @param xCoordinate x coordinates,
     * @param yCoordinate y coordinate
     * @param direction   direction
     * @throws IndexOutOfBoundsException throws error when coordinates out f bounds
     */
    public void setBugGlyphAt(int xCoordinate, int yCoordinate, Direction direction) {
        if (!inBounds(xCoordinate, yCoordinate)) {
            throw new IndexOutOfBoundsException(ERR_OUT_OF_BOARD_FULL_MSG + COLON
                    + SPACE + BRACKET_OPEN + xCoordinate + COMMA + yCoordinate + BRACKET_CLOSE);
        }
        playBoard[yCoordinate - 1][xCoordinate - 1] = switch (direction) {
            case UP -> BUG_UP_CELL;
            case RIGHT -> BUG_RIGHT_CELL;
            case DOWN -> BUG_DOWN_CELL;
            case LEFT -> BUG_LEFT_CELL;
        };
    }
}
