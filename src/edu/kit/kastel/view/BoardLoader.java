package edu.kit.kastel.view;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import edu.kit.kastel.model.*;

/**
 * Responsible for loading and parsing game boards from text input files, converting them into a structured
 * representation usable by the game. Provides methods to read a board from a file or from a list of strings,
 * validate its format, and extract board dimensions, cell layout, and ladybug spawn positions.
 *
 * @author uhqxi
 * @version 1.0
 */
public final class BoardLoader {
    /**
     * Allowed static map symbols (no ladybugs).
     */
    private static final char SYMBOL_EMPTY = '.';
    private static final char SYMBOL_TREE = '#';
    private static final char SYMBOL_LEAF = '*';
    private static final char SYMBOL_MUSHROOM = 'o';
    private static final char SYMBOL_LADYBUG_UP = '^';
    private static final char SYMBOL_LADYBUG_RIGHT = '>';
    private static final char SYMBOL_LADYBUG_DOWN = 'v';
    private static final char SYMBOL_LADYBUG_LEFT = '<';

    private static final char CHAR_NEWLINE = '\n';
    private static final char CHAR_CARRIAGE_RETURN = '\r';
    private static final char CHAR_TAB = '\t';

    private static final String ERROR_MSG_ERROR = "ERROR";
    private static final String ERROR_MSG_ERR = "Err";
    private static final String ERROR_MSG_ERRR = "Errr";
    private static final String ERROR_MSG_ERROR_LOWER = "Error";

    private static final String PRINTABLE_NEWLINE = "\\n";
    private static final String PRINTABLE_CARRIAGE_RETURN = "\\r";
    private static final String PRINTABLE_TAB = "\\t";

    /**
     * Constructs a new {@code BoardLoader} instance for loading game boards.
     */
    public BoardLoader() {
    }


    /**
     * Load a board from a file path using UTF-8 and gives values to boardparsereult to make a board it.
     * @param path file path
     * @return parsed board result
     * @throws InvalidArgumentException if the file cannot be read or the content is invalid
     */
    public BoardParseResult load(Path path) throws InvalidArgumentException {
        final List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new InvalidArgumentException(ERROR_MSG_ERROR);
        }
        return parse(lines);
    }

    /**
     * Parse a board from given lines (already read), validating the format.
     *
     * @param lines lines of the board file (verbatim)
     * @return parsed board result
     * @throws InvalidArgumentException if validation fails
     *                                  makes a baord
     */
    public BoardParseResult parse(List<String> lines) throws InvalidArgumentException {
        if (lines == null || lines.isEmpty()) {
            throw new InvalidArgumentException(ERROR_MSG_ERR);
        }
        final int height = lines.size();
        final int width = lines.get(0).length();
        if (width == 0) {
            throw new InvalidArgumentException(ERROR_MSG_ERRR);
        }
        // Ensure rectangular shape and collect content
        final char[][] cells = new char[height][width];
        final List<LadyBug> spawns = new ArrayList<>();


        for (int y = 0; y < height; y++) {
            final String row = lines.get(y);
            if (row.length() != width) {
                throw new InvalidArgumentException(ERROR_MSG_ERR);
            }
            for (int x = 0; x < width; x++) {
                final char characterAtRow = row.charAt(x);
                switch (characterAtRow) {
                    case SYMBOL_EMPTY -> cells[y][x] = GamePawns.EMPTY.getSymbol();
                    case SYMBOL_TREE -> cells[y][x] = GamePawns.TREE.getSymbol();
                    case SYMBOL_LEAF -> cells[y][x] = GamePawns.LEAF.getSymbol();
                    case SYMBOL_MUSHROOM -> cells[y][x] = GamePawns.MUSHROOM.getSymbol();
                    case SYMBOL_LADYBUG_UP -> {
                        cells[y][x] = GamePawns.EMPTY.getSymbol();
                        spawns.add(new LadyBug(x + 1, y + 1, Direction.UP));
                    }
                    case SYMBOL_LADYBUG_RIGHT -> {
                        cells[y][x] = GamePawns.EMPTY.getSymbol();
                        spawns.add(new LadyBug(x + 1, y + 1, Direction.RIGHT));
                    }
                    case SYMBOL_LADYBUG_DOWN -> {
                        cells[y][x] = GamePawns.EMPTY.getSymbol();
                        spawns.add(new LadyBug(x + 1, y + 1, Direction.DOWN));
                    }
                    case SYMBOL_LADYBUG_LEFT -> {
                        cells[y][x] = GamePawns.EMPTY.getSymbol();
                        spawns.add(new LadyBug(x + 1, y + 1, Direction.LEFT));
                    }
                    default -> throw new InvalidArgumentException(ERROR_MSG_ERROR_LOWER);
                }
            }
        }

        // Sort ladybugs row-major; caller can assign IDs 1..n using this order.
        Collections.sort(spawns, new Comparator<LadyBug>() {
            @Override
            public int compare(LadyBug bugA, LadyBug bugB) {
                if (bugA.getYCoordinate() != bugB.getYCoordinate()) {
                    return Integer.compare(bugA.getYCoordinate(), bugB.getYCoordinate());
                }
                return Integer.compare(bugA.getXCoordinate(), bugB.getXCoordinate());
            }
        });

        return new BoardParseResult(width, height, cells, Collections.unmodifiableList(spawns));
    }

    /**
     * Make control characters visible in error messages.
     */
    private static String printable(char character) {
        if (character == CHAR_NEWLINE) {
            return PRINTABLE_NEWLINE;
        }
        if (character == CHAR_CARRIAGE_RETURN) {
            return PRINTABLE_CARRIAGE_RETURN;
        }
        if (character == CHAR_TAB) {
            return PRINTABLE_TAB;
        }
        return Character.toString(character);
    }
    /**
     * stores the parsed board dimensions, cell layout, and ladybug spawn positions.
     * Provides getter methods to access these properties.
     */
    public static final class BoardParseResult {
        private final int width;
        private final int height;
        private final char[][] cells; // without ladybugs; uses '.', '#', '*', 'o'
        private final List<LadyBug> spawns; // sorted row-major; 1-based coordinates

        /**
         * returns the valus of the game board  from the given text file.
         *
         * @param width  gives width of game board
         * @param height gives  height of game board
         * @param cells  returns no of game cells in game board
         * @param spawns returns ladybugs found in game boad from text file
         */
        public BoardParseResult(int width, int height, char[][] cells, List<LadyBug> spawns) {
            this.width = width;
            this.height = height;
            this.cells = cells;
            this.spawns = spawns;
        }

        /**
         * Returns the width of the board in characters.
         *
         * @return board width
         */
        public int getwidth() {
            return width;
        }

        /**
         * Returns the height of the board in characters.
         *
         * @return board height
         */
        public int getheight() {
            return height;
        }

        /**
         * Returns the 2D array of board cells without ladybugs. Cells use symbols '.', '#', '*', 'o'.
         *
         * @return board cell layout
         */
        public char[][] getcells() {
            return cells;
        }

        /**
         * Returns the list of LadyBug spawn positions sorted in row-major order. Coordinates are 1-based.
         *
         * @return unmodifiable list of ladybug spawns
         */
        public List<LadyBug> getspawns() {
            return spawns;
        }
    }


}
