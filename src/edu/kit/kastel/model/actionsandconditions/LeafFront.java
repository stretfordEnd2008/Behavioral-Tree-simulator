package edu.kit.kastel.model.actionsandconditions;

import edu.kit.kastel.model.ConditionNode;
import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.GamePawns;

/**
 * Condition node that checks if a leaf is directly in front of the ladybug.
 * Evaluates to SUCCESS if the next field in the ladybug's facing direction contains a leaf.
 * @version 1.0
 * @author uhqxi
 */
public class LeafFront extends ConditionNode {
    /** Reference to the game model. */
    Game game;
    /** Reference to the ladybug whose state is evaluated. */
    LadyBug bug;

    /**
     * Creates a LeafFront condition node.
     * @param game the game model
     * @param bug the ladybug to evaluate
     */
    public LeafFront(Game game, LadyBug bug) {
        super(game, bug);
        this.game = game;
        this.bug = bug;
    }

    /**
     * Checks whether a leaf is directly in front of the ladybug.
     * @return SUCCESS if a leaf is in front, otherwise FAILURE
     */
    @Override
    public Result tick() {
        int bugX = game.getNextDirectionX(bug);
        int bugY = game.getNextDirectionY(bug);
        return conditionResult(game.inBounds(bugX, bugY) && game.getpawnAt(bugX, bugY) == GamePawns.LEAF);

    }
}
