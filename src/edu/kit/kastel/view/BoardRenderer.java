// src/edu/kit/kastel/view/BoardRenderer.java
package edu.kit.kastel.view;

import edu.kit.kastel.model.*;

/**
 * Utility class for rendering the game board as text.
 *
 * @author uhqxi
 * @version 1.0
 */
public final class BoardRenderer {
    private static final char CHAR_UP = '^';
    private static final char CHAR_RIGHT = '>';
    private static final char CHAR_DOWN = 'v';
    private static final char CHAR_LEFT = '<';
    private static final char CHAR_NEWLINE = '\n';
    private static final char CHAR_BORDER_CORNER = '+';
    private static final char CHAR_BORDER_HORIZONTAL = '-';
    private static final char CHAR_BORDER_VERTICAL = '|';

    private BoardRenderer() {
    }

    /**
     * Returns a text representation of the current game board including ladybugs.
     * @param game             the game whose board is to be rendered
     * @param onlyWithBehavior if true, only ladybugs with behavior are shown
     * @return a String representation of the game board
     */
    public static String render(Game game, boolean onlyWithBehavior) {
        StringBuilder sb = new StringBuilder();
        for (int yRender = 1; yRender <= game.getHeight(); yRender++) {
            for (int xRender = 1; xRender <= game.getWidth(); xRender++) {
                LadyBug bugHere = null;
                for (LadyBug bug : game.getLadyBugsList()) {
                    if (bug.getXCoordinate() == xRender && bug.getYCoordinate() == yRender) {
                        if (onlyWithBehavior && game.behaviorOf(bug) == null) {
                            continue;
                        }
                        bugHere = bug;
                        break;
                    }
                }
                if (bugHere != null) {
                    char ch = switch (bugHere.getDirection()) {
                        case UP -> CHAR_UP;
                        case RIGHT -> CHAR_RIGHT;
                        case DOWN -> CHAR_DOWN;
                        case LEFT -> CHAR_LEFT;
                    };
                    sb.append(ch);
                } else {
                    sb.append(game.getpawnAt(xRender, yRender).getSymbol());
                }
            }
            sb.append(CHAR_NEWLINE);
        }
        return sb.toString();
    }

    /**
     * prints out board with borders.
     *
     * @param game             receives information from game board
     * @param onlyWithBehavior is next turn a next action or iniatialisiation of board is going on
     * @return printed game board iwhth borders
     */
    public static String renderFramed(Game game, boolean onlyWithBehavior) {
        String inner = render(game, onlyWithBehavior);
        String[] rows = inner.split("\n");
        StringBuilder sb = new StringBuilder();
        sb.append(CHAR_BORDER_CORNER);
        for (int i = 0; i < game.getWidth(); i++) {
            sb.append(CHAR_BORDER_HORIZONTAL);
        }
        sb.append(CHAR_BORDER_CORNER).append(CHAR_NEWLINE);
        for (String row : rows) {
            if (row.isEmpty()) {
                continue;
            }
            sb.append(CHAR_BORDER_VERTICAL).append(row).append(CHAR_BORDER_VERTICAL).append(CHAR_NEWLINE);
        }
        sb.append(CHAR_BORDER_CORNER);
        for (int i = 0; i < game.getWidth(); i++) {
            sb.append(CHAR_BORDER_HORIZONTAL);
        }
        sb.append(CHAR_BORDER_CORNER);
        return sb.toString();
    }


    /**
     * Prints the entire game board to the given output printer.
     *
     * @param game    the game whose board will be printed
     * @param printer the output printer to print the board to
     */
    public static void print(Game game, OutputPrinter printer) {
        /// Prints the entire game board to the output printer
        printer.print(render(game, false));
    }

    /**
     * Prints only the active bugs on the game board to the output printer.
     *
     * @param game    the game whose active bugs will be printed
     * @param printer the output printer to print the active bugs to
     */
    public static void printActive(Game game, OutputPrinter printer) {
        printer.print(renderFramed(game, true));
    }
}