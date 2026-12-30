package edu.kit.kastel.view; // or wherever your commands live

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.LadyBug;
import edu.kit.kastel.model.Node;

/**
 * Command to load behavior trees from Mermaid files and assign them to ladybugs in the game.
 * @author uhqxi
 * @version 1.0
 */
public final class CommandLoadTrees implements Command {
    private static final String ERROR_NO_BOARD_LOADED = "Error, no board loaded";
    private static final String ERROR_NO_TREES_GIVEN = "Error, no trees given";
    private static final String ERROR_MORE_TREES_THAN_LADYBUGS = "Error, more trees than ladybugs";
    private static final String ERROR_CANNOT_READ_FILE = "Error, cannot read the file";
    /**
     * The game instance containing ladybugs and their behaviors.
     */
    public Game game;
    private final List<Path> mermaidFiles;

    /**
     * Constructs a command to load behavior trees from the given Mermaid files and associate them with ladybugs in the game.
     *
     * @param game         the game instance containing ladybugs
     * @param mermaidFiles the list of paths to Mermaid files representing behavior trees
     */
    public CommandLoadTrees(Game game, List<Path> mermaidFiles) {
        this.mermaidFiles = mermaidFiles;
        this.game = game;
    }

    /**
     * Executes the command: loads behavior trees from Mermaid files, assigns them to ladybugs without trees,
     * attaches the behaviors to the game, and prints the assignments.
     */
    @Override
    public void run() {
        try {
            if (game.getLadyBugsList() == null || game.getLadyBugsList().isEmpty()) {
                System.out.println(ERROR_NO_BOARD_LOADED);
                return;
            }
            if (mermaidFiles.isEmpty()) {
                System.out.println(ERROR_NO_TREES_GIVEN);
                return;
            }
            for (LadyBug ladyBug : game.getLadyBugsList()) {
                FlushQueue bugQueue = ladyBug.getFlushQueue();
                while (!bugQueue.isEmpty()) {
                    bugQueue.poll();

                    game.removeBugFromBoard(ladyBug);
                    ladyBug.resetBug();
                    game.setBugGlyphAt(ladyBug.getXCoordinate(), ladyBug.getYCoordinate(), ladyBug.getDirection());

                }
            }
            game.clearAllBehaviours();
            List<LadyBug> all = game.getLadyBugsList();
            if (mermaidFiles.size() > all.size()) {
                System.out.println(ERROR_MORE_TREES_THAN_LADYBUGS);
                return;
            }

            int bugsTillN = mermaidFiles.size();
            List<LadyBug> targets = all.subList(0, bugsTillN);

            Map<LadyBug, Node> roots = TreeLoader.loadTrees(mermaidFiles, game, targets);

            for (Map.Entry<LadyBug, Node> e : roots.entrySet()) {
                game.attachBehaviour(e.getKey(), e.getValue());
            }

        } catch (InvalidArgumentException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            System.out.println(ERROR_CANNOT_READ_FILE);
        }
    }
}
