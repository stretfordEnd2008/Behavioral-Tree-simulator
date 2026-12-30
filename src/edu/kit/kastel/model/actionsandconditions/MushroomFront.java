package edu.kit.kastel.model.actionsandconditions;

import edu.kit.kastel.model.ConditionNode;
import edu.kit.kastel.model.Game;
import edu.kit.kastel.model.GamePawns;

/**
 * Condition node that checks if a mushroom is directly in front of the ladybug.
 * Evaluates to SUCCESS if the next field in the ladybug's facing direction contains a mushroom.
 * @version 1.0
 * @author uhqxi
 */
public class MushroomFront extends ConditionNode {
    /** Reference to the game model. */
    Game game;
    /** Reference to the ladybug whose state is evaluated. */
    LadyBug bug;

    /**
     * Creates a MushroomFront condition node.
     * @param game the game model
     * @param bug the ladybug to evaluate
     */
    public MushroomFront(Game game, LadyBug bug) {
        super(game, bug);
        this.game = game;
        this.bug = bug;
    }

    /**
     * Checks whether a mushroom is directly in front of the ladybug.
     * @return SUCCESS if a mushroom is in front, otherwise FAILURE
     */
    @Override
    public Result tick() {
        int bugX = game.getNextDirectionX(bug);
        int bugY = game.getNextDirectionY(bug);
        return conditionResult(game.inBounds(bugX, bugY) && game.getpawnAt(bugX, bugY) == GamePawns.MUSHROOM);

    }
}
