package edu.kit.kastel.view;


import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.LadyBug;
import edu.kit.kastel.model.Node;

/**
 * Command to reset the behavior tree of a ladybug in the game.
 * This class implements the {@link Command} interface and provides
 * functionality to reset the root node of a ladybug's behavior tree.
 * @author uhqxi
 * @version 1.0
 */
public final class CommandResetTree implements Command {
    private static final String ERROR_NO_LADYBUG = "Error, the expected step cannot be fulfilled";
    private static final String ERROR_NO_ROOT = "Error,  no root to reset";
    private final Game game;
    private final int ladybugId;

    /**
     * Constructs a new CommandResetTree instance.
     *
     * @param game      the game instance containing the ladybug
     * @param ladybugId the ID of the ladybug whose tree is to be reset
     */
    public CommandResetTree(Game game, int ladybugId) {
        this.game = game;
        this.ladybugId = ladybugId;
    }


    /**
     * Executes the command to reset the behavior tree of the specified ladybug.
     * If the ladybug or its behavior tree root node is not found, appropriate
     * messages are printed.
     */
    @Override
    public void run() {
        LadyBug bug = game.getLadyBugById(ladybugId);
        if (bug == null) {
            System.out.println(ERROR_NO_LADYBUG);
            return;
        }

        Node root = game.behaviorOf(bug);
        if (root == null) {
            System.out.println(ERROR_NO_ROOT);
            return;
        }

        root.reset();
    }
}

