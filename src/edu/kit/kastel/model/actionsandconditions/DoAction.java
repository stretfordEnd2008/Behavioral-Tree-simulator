package edu.kit.kastel.model.actionsandconditions;

import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.LadyBug;

import edu.kit.kastel.model.Direction;
import edu.kit.kastel.model.GamePawns;


/**
 * Static action helpers that mutate a {@link LadyBug} and the {@link Game} board.
 * Contains basic moves (turn, move, push), leaf placement/taking, and flying.
 *
 * @author uhqxi
 * @version 1.0
 */
public class DoAction {

    /**
     *  actions operate on the {@code LadyBug} passed to each method.
     */
    LadyBug ladyBug;

    /**
     * Creates a helper; the instance itself is not required since methods are static.
     *
     * @param game the game model (unused here)
     */
    public DoAction(Game game) {

    }

    /**
     * Rotates the ladybug 90° to the left.
     *
     * @param bug  target ladybug
     * @param game game
     */
    public static void turnLeft(Game game, LadyBug bug) {
        bug.setDirection(switch (bug.getDirection()) {
            case UP -> Direction.LEFT;
            case LEFT -> Direction.DOWN;
            case DOWN -> Direction.RIGHT;
            case RIGHT -> Direction.UP;
        });
        game.setBugGlyphAt(bug.getXCoordinate(), bug.getYCoordinate(), bug.getDirection());
    }

    /**
     * Rotates the ladybug 90° to the right.
     *
     * @param bug target ladybug
     * @param game game
     */
    public static void turnRight(Game game, LadyBug bug) {
        bug.setDirection(switch (bug.getDirection()) {
            case UP -> Direction.RIGHT;
            case RIGHT -> Direction.DOWN;
            case DOWN -> Direction.LEFT;
            case LEFT -> Direction.UP;
        });
        game.setBugGlyphAt(bug.getXCoordinate(), bug.getYCoordinate(), bug.getDirection());
    }

    /**
     * Places a leaf on the cell directly in front of the ladybug if it is empty.
     *
     * @param game game model (for bounds and board updates)
     * @param bug  target ladybug
     * @return {@code true} if a leaf was placed; {@code false} otherwise
     */
    public static boolean placeLeafAt(Game game, LadyBug bug) {
        int bugFront = game.getNextDirectionX(bug);
        int bugBack = game.getNextDirectionY(bug);
        if (!game.inBounds(bugFront, bugBack)) {
            return false;
        }
        if (game.getpawnAt(bugFront, bugBack) != GamePawns.EMPTY) {
            return false;
        }
        game.setPawnAt(bugFront, bugBack, GamePawns.LEAF);
        return true;
    }

    /**
     * Removes a leaf from the cell directly in front of the ladybug.
     *
     * @param game    game model
     * @param ladyBug target ladybug
     * @return {@code true} if a leaf was taken; {@code false} otherwise
     */
    public static boolean takeLeafAt(Game game, LadyBug ladyBug) {
        int bugFront = game.getNextDirectionX(ladyBug);
        int bugBack = game.getNextDirectionY(ladyBug);
        if (!game.inBounds(bugFront, bugBack)) {
            return false;
        }
        if (game.getpawnAt(bugFront, bugBack) != GamePawns.LEAF) {
            return false;
        }
        game.clearPawnAt(bugFront, bugBack);
        return true;


    }

    /**
     * Moves the ladybug forward by one cell if empty; pushes a mushroom one cell if possible.
     *
     * @param game    game model
     * @param ladyBug target ladybug
     * @return {@code true} if a move or push happened; {@code false} otherwise
     */
    public static boolean moveForwardOrPush(Game game, LadyBug ladyBug) {
        int bugFront = game.getNextDirectionX(ladyBug);
        int bugBack = game.getNextDirectionY(ladyBug);
        if (!game.inBounds(bugFront, bugBack)) {
            return false;
        }
        GamePawns frontPawn = game.getpawnAt(bugFront, bugBack);
        if (frontPawn == GamePawns.EMPTY) {
            game.clearPawnAt(ladyBug.getXCoordinate(), ladyBug.getYCoordinate());
            ladyBug.setXCoordinate(bugFront);
            ladyBug.setYCoordinate(bugBack);
            game.setPawnAt(bugFront, bugBack, pawnForBug(ladyBug.getDirection())); // Darstellung als ^ > v <
            return true;

        }
        if (frontPawn == GamePawns.MUSHROOM) {
            int differenceX = bugFront - ladyBug.getXCoordinate();
            int differenceY = bugBack - ladyBug.getYCoordinate();
            int bx = bugFront + differenceX;
            int by = bugBack + differenceY;

            if (!game.inBounds(bx, by)) {
                return false;
            }
            if (game.getpawnAt(bx, by) != GamePawns.EMPTY) {
                return false;
            }

            game.clearPawnAt(bx, by);
            game.setPawnAt(bx, by, GamePawns.MUSHROOM);

            game.clearPawnAt(ladyBug.getXCoordinate(), ladyBug.getYCoordinate());
            ladyBug.setXCoordinate(bugFront);
            ladyBug.setYCoordinate(bugBack);
            game.setPawnAt(bugFront, bugBack, pawnForBug(ladyBug.getDirection()));
            return true;
        }

        return false;
    }

    /**
     * Maps a direction to its board pawn symbol.
     *
     * @param dir the ladybug direction
     * @return the matching {@link GamePawns} symbol
     */
    private static GamePawns pawnForBug(Direction dir) {
        return switch (dir) {
            case UP -> GamePawns.BUG_UP;
            case RIGHT -> GamePawns.BUG_RIGHT;
            case DOWN -> GamePawns.BUG_DOWN;
            case LEFT -> GamePawns.BUG_LEFT;
        };
    }

    /**
     * Teleports (flies) the ladybug to the target cell if it is empty; adjusts its facing direction.
     *
     * @param game    game model
     * @param ladyBug target ladybug
     * @param targetX destination x (1-based)
     * @param targetY destination yCoordinate (1-based)
     * @return {@code true} if the ladybug was moved; {@code false} otherwise
     */
    public static boolean flyToIfEmpty(Game game, LadyBug ladyBug, int targetX, int targetY) {
        if (!game.inBounds(targetX, targetY)) {
            return false;
        }
        if (game.getpawnAt(targetX, targetY) != GamePawns.EMPTY) {
            return false;
        }

        int directionX = targetX - ladyBug.getXCoordinate();
        int directionY = targetY - ladyBug.getYCoordinate();

        Direction newDirection;
        if (Math.abs(directionX) >= Math.abs(directionY)) {
            newDirection = directionX > 0 ? Direction.RIGHT : (directionX < 0 ? Direction.LEFT : ladyBug.getDirection());
        } else {
            newDirection = directionY > 0 ? Direction.DOWN : Direction.UP;
        }

        game.clearPawnAt(ladyBug.getXCoordinate(), ladyBug.getYCoordinate());
        ladyBug.setXCoordinate(targetX);
        ladyBug.setYCoordinate(targetY);
        ladyBug.setDirection(newDirection);
        game.setPawnAt(targetX, targetY, pawnForBug(newDirection));
        return true;
    }
}
