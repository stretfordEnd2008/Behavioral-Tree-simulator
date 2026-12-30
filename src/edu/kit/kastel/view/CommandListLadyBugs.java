package edu.kit.kastel.view;

import java.util.ArrayList;

import edu.kit.kastel.model.*;

import java.util.List;

/**
 * Command to list playable Lady Bugs.
 *
 * @author uhqxi
 * @version 1.0
 */
public class CommandListLadyBugs implements Command {
    private static final String ERROR_NO_LADYBUGS_WITH_TREES = "Error, No Lady Bugs with trees were found.";
    private static final char SPACE = ' ';
    private final Game game;


    /**
     * Constructs the command with the given game instance.
     *
     * @param game the game instance
     */
    public CommandListLadyBugs(Game game) {
        this.game = game;
    }

    /**
     * Runs the command to print IDs of playable Lady Bugs.
     */
    @Override
    public void run() {
        List<LadyBug> playable = new ArrayList<>();
        for (LadyBug ladyBug : game.getLadyBugsList()) {
            if (game.behaviorOf(ladyBug) != null) {
                playable.add(ladyBug);
            }
        }

        if (playable.isEmpty()) {
            System.out.println(ERROR_NO_LADYBUGS_WITH_TREES);
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < playable.size(); i++) {
            if (i > 0) {
                sb.append(SPACE);
            }
            sb.append(playable.get(i).getBugId());
        }
        System.out.println(sb.toString());

    }

}
