package edu.kit.kastel.view;

import edu.kit.kastel.model.*;

/**
 * Command to print the current head ID of a LadyBug.
 * @author uhqxi
 * @version 1.0
 */
public final class CommandHead implements Command {
    private static final String ERROR_LADYBUG = "Error, LadyBug ";
    private static final String NOT_FOUND = " not found";
    private static final String ERROR_NO_BEHAVIOR = "Error, No behavior loaded for LadyBug ";
    private final Game game;
    private final int ladybugId;
    /**
     * Constructs a CommandHead with the specified game and LadyBug ID.
     * @param game the game instance
     * @param id   the LadyBug ID
     */
    public CommandHead(Game game, int id) {
        this.game = game;
        this.ladybugId = id;
    }

    /**
     * Executes the command to print the LadyBug's current head ID.
     */
    @Override
    public void run() {

        LadyBug bug = game.getLadyBugById(ladybugId);
        if (bug == null) {
            System.out.println(ERROR_LADYBUG + ladybugId + NOT_FOUND);
            return;
        }

        Node root = game.behaviorOf(bug);
        String head = bug.getCurrentHeadId();

        if (head == null) {
            if (root == null) {
                System.out.println(ERROR_NO_BEHAVIOR + ladybugId);
                return;
            }
            head = root.getNodeID();
            bug.setCurrentHeadId(head);
        }

        System.out.println(head);
    }
}


