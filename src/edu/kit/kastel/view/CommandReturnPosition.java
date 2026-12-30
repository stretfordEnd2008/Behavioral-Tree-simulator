package edu.kit.kastel.view;

import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.LadyBug;

/**
 * Command to return the position of a LadyBug in the game.
 * @author uhqxi
 * @version 1.0
 */
public class CommandReturnPosition implements Command {

    private static final String ERROR_LADYBUG_NOT_FOUND = "Error, LadyBug %d not found";
    private static final String ERROR_NO_BEHAVIORS_LOADED = "Error, no behaviors loaded";
    private static final String OPEN_BRACKET = "(";
    private static final String CLOSE_BRACKET = ")";
    private static final String COMMA_SEPARATOR = ", ";


    private final Game game;
    private int ladyBugId;


    /**
     * Constructs a command to return the position of the specified LadyBug in the given game.
     *
     * @param game      the game instance containing the LadyBug
     * @param ladyBugId the LadyBug whose position is to be returned
     */
    public CommandReturnPosition(Game game, int ladyBugId) {
        this.game = game;
        this.ladyBugId = ladyBugId;
    }


    /**
     * Executes the command to print the current position of the LadyBug.
     */
    @Override
    public void run() {
        LadyBug bug = game.getLadyBugById(ladyBugId);
        if (game.getLadyBugsList() == null || game.getLadyBugsList().isEmpty()) {
            System.out.println(String.format(ERROR_LADYBUG_NOT_FOUND, ladyBugId));
            return;
        }
        if (bug == null) {
            System.out.println(String.format(ERROR_LADYBUG_NOT_FOUND, ladyBugId));
            return;
        }
        if (!game.hasBehavior(bug)) {
            System.out.println(ERROR_NO_BEHAVIORS_LOADED);
            return;
        }

        System.out.println(OPEN_BRACKET + bug.getXCoordinate() + COMMA_SEPARATOR + bug.getYCoordinate() + CLOSE_BRACKET);

    }


}

