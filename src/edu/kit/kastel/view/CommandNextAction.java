package edu.kit.kastel.view;

import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.LadyBug;
import edu.kit.kastel.model.Node;
import edu.kit.kastel.model.NodeTypes;
import java.util.HashSet;
import java.util.Set;


/**
 * Executes exactly one tick on every ladybug that has a behavior tree attached.
 * @author uhqxi
 * @version 1.0
 */
public final class CommandNextAction implements Command {
    private static final String ERROR_NO_BEHAVIORS_LOADED = "Error, no behaviors loaded";
    private final Game game;

    /**
     * Constructs a new CommandNextAction with the specified game instance.
     *
     * @param game the game instance containing ladybugs and their behavior trees
     */
    public CommandNextAction(Game game) {
        this.game = game;
    }

    /**
     * Runs the command to execute one tick of behavior for the next ladybug with a behavior tree.
     * It processes the flush queue of behavior events, prints relevant information, and ticks the root node.
     * If certain conditions are met, it resets and re-enters the behavior tree.
     * Finally, it triggers the rendering of the current game state.
     */
    @Override
    public void run() throws InvalidArgumentException {
        if (game.getLadyBugsList().isEmpty()) {
            System.out.println(ERROR_NO_BEHAVIORS_LOADED);
            return;
        }
        int withBehavior = 0;
        for (LadyBug bug : game.getLadyBugsList()) {
            if (game.behaviorOf(bug) != null) {
                withBehavior++;
            }
        }
        if (withBehavior == 0) {
            System.out.println(ERROR_NO_BEHAVIORS_LOADED);
            return;
        }

        Set<LadyBug> visited = new HashSet<>();
        int guard = game.getLadyBugsList().size() * 2;

        while (visited.size() < withBehavior && guard-- > 0) {
            LadyBug bug = game.nextBugWithBehavior();   // advances internal index
            if (bug == null) {
                break;
            }
            if (!visited.add(bug)) {
                continue;
            }


            tickOnceFor(bug);
            BoardRenderer.printActive(game, new OutputPrinter());
        }
    }

    private void tickOnceFor(LadyBug bug) throws InvalidArgumentException {
        FlushQueue flushQueue = bug.getFlushQueue();

        while (!flushQueue.isEmpty()) {
            FlushEvent ev = flushQueue.poll();
            System.out.println(ev.bug.getBugId() + " " + ev.node.getNodeID() + " " + ev.node.getNodeType() + " " + ev.result);
            if (ev.node.getNodeType() == NodeTypes.fallback && !ev.node.hasParent()) {
                ev.node.reset();
            }
        }

        Node root = game.behaviorOf(bug);
        Result rootResult = root.tick();
        if (root.getNodeType() == NodeTypes.parallel) {
            while (rootResult.getResult() == ResultTypes.RUNNING && !root.getActionThisTick()) {
                rootResult = root.tick();
                if (root.getActionThisTick()) {
                    break;
                }
            }
        }
        boolean shouldReenter = (root.getNodeType() != NodeTypes.fallback && (rootResult.getResult() != ResultTypes.RUNNING));
        if (shouldReenter) {
            root.reset();
        }
        if ((root.getNodeType() == NodeTypes.fallback && !root.getActionThisTick()) && ((rootResult.getResult() == ResultTypes.SUCCESS)
                || rootResult.getResult() == ResultTypes.FAILURE)) {
            root.reset();
            root.tick();
        }


    }

}





